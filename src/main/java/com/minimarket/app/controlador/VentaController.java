package com.minimarket.app.controlador;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.dao.*;
import com.minimarket.app.modelo.*;

import java.awt.Desktop;
import java.io.File;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.List;
import java.text.NumberFormat;
import java.util.Locale;

// Librerías PDF (OpenPDF)
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;

/**
 * Controlador principal que orquesta el proceso completo de registrar una venta:
 *
 * 1. Valida stock
 * 2. Calcula totales
 * 3. Inserta la venta
 * 4. Inserta detalles
 * 5. Actualiza inventario
 * 6. Si es CRÉDITO → actualiza/crea cuenta y genera movimiento
 * 7. Genera factura PDF
 * 8. Actualiza ruta_ticket en BD
 * 9. Permite enviar por WhatsApp
 *
 * Todo se maneja en una única transacción para evitar inconsistencias.
 */
public class VentaController {

    private final VentaDAO ventaDAO = new VentaDAO();
    private final DetalleVentaDAO detalleDAO = new DetalleVentaDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final CuentaDAO cuentaDAO = new CuentaDAO();
    private final MovimientoCuentaDAO movimientoCuentaDAO = new MovimientoCuentaDAO();
    private final InventarioDAO inventarioDAO = new InventarioDAO();

    /**
     * Verifica si hay stock suficiente antes de procesar la venta.
     */
    public boolean hayStockDisponible(int idProducto, int cantidadSolicitada) {
        int stockActual = inventarioDAO.obtenerCantidadDisponible(idProducto);
        return stockActual >= cantidadSolicitada;
    }

    /**
     * REGISTRAR VENTA COMPLETA (TRANSACCIONAL)
     */
    public boolean registrarVenta(Venta venta) {
        try (Connection conn = ConexionDB.obtenerConexion()) {

            conn.setAutoCommit(false); // 🔒 Inicio transacción segura
            venta.setFecha(LocalDateTime.now());

            // ---------------------------------------------
            // 1) Verificación previa de stock
            // ---------------------------------------------
            for (DetalleVenta d : venta.getDetalles()) {
                if (!hayStockDisponible(d.getProductoId(), d.getCantidad())) {
                    System.err.println("❌ Stock insuficiente (pre-check) en producto ID: " + d.getProductoId());
                    conn.rollback();
                    return false;
                }
            }

            // ---------------------------------------------
            // 2) Calcular total de la venta
            // ---------------------------------------------
            BigDecimal total = BigDecimal.ZERO;

            for (DetalleVenta d : venta.getDetalles()) {
                d.calcularSubtotal();
                total = total.add(d.getSubtotal());
            }
            venta.setTotal(total);

            // ---------------------------------------------
            // 3) Insertar venta
            // ---------------------------------------------
            int idVenta = ventaDAO.insertarVenta(venta, conn);
            if (idVenta <= 0) {
                System.err.println("❌ No se pudo insertar la venta.");
                conn.rollback();
                return false;
            }
            venta.setIdVenta(idVenta);

            // ---------------------------------------------
            // 4) Insertar detalles y reducir inventario
            // ---------------------------------------------
            for (DetalleVenta d : venta.getDetalles()) {

                d.setVentaId(idVenta);

                if (!detalleDAO.insertarDetalleVenta(d, conn)) {
                    System.err.println("❌ Error al insertar detalle (productoId=" + d.getProductoId() + ")");
                    conn.rollback();
                    return false;
                }

                if (!inventarioDAO.reducirStock(d.getProductoId(), d.getCantidad(), conn)) {
                    System.err.println("❌ Error al descontar stock (productoId=" + d.getProductoId() + ")");
                    conn.rollback();
                    return false;
                }
            }

            // ---------------------------------------------
            // 5) Manejo de venta a CRÉDITO
            // ---------------------------------------------
            if (venta.getFormaPago() == FormaPago.CREDITO && venta.getClienteId() != null) {

                // 5.1 Obtener o crear cuenta del cliente
                Cuenta cuenta = cuentaDAO.obtenerCuentaPorClienteId(venta.getClienteId(), conn);

                if (cuenta == null) {
                    // Crear nueva cuenta con saldo igual al crédito actual
                    cuenta = new Cuenta();
                    cuenta.setClienteId(venta.getClienteId());
                    cuenta.setSaldo(total);
                    cuenta.setPermitidoCredito(true);
                    cuenta.setFechaActualizacion(LocalDateTime.now());

                    if (!cuentaDAO.crearCuenta(cuenta, conn)) {
                        System.err.println("❌ Error creando cuenta para cliente ID " + venta.getClienteId());
                        conn.rollback();
                        return false;
                    }

                } else {
                    // La cuenta existe → actualizar saldo
                    BigDecimal nuevoSaldo = cuenta.getSaldo().add(total);

                    if (!cuentaDAO.actualizarSaldo(cuenta.getIdCuenta(), nuevoSaldo, conn)) {
                        System.err.println("❌ Error actualizando saldo en cuenta ID " + cuenta.getIdCuenta());
                        conn.rollback();
                        return false;
                    }
                }

                // 5.2 Registrar movimiento de CREDITO
                MovimientoCuenta mov = new MovimientoCuenta();
                mov.setCuentaId(cuenta.getIdCuenta());
                mov.setTipo(TipoMovimiento.CREDITO); // ✔ CAMBIO SOLICITADO
                mov.setOrigen("VENTA");
                mov.setMonto(total);
                mov.setFecha(LocalDateTime.now());
                mov.setObservacion("Crédito generado por venta ID " + idVenta);

                if (!movimientoCuentaDAO.registrarMovimiento(mov, conn)) {
                    System.err.println("❌ Error registrando movimiento de crédito.");
                    conn.rollback();
                    return false;
                }
            }

            // ---------------------------------------------
            // 6) Generar factura PDF
            // ---------------------------------------------
            String rutaPDF;

            try {
                rutaPDF = generarFacturaPDF(venta);
                venta.setRutaTicket(rutaPDF);
            } catch (Exception e) {
                System.err.println("❌ Error generando PDF: " + e.getMessage());
                conn.rollback();
                return false;
            }

            // ---------------------------------------------
            // 7) Actualizar ruta_ticket en BD
            // ---------------------------------------------
            if (!ventaDAO.actualizarRutaTicket(idVenta, venta.getRutaTicket(), conn)) {
                System.err.println("❌ Error actualizando ruta_ticket.");
                conn.rollback();
                return false;
            }

            // ---------------------------------------------
            // 8) Finalizar transacción
            // ---------------------------------------------
            conn.commit();
            return true;

        } catch (Exception e) {
            System.err.println("❌ Error en registrarVenta: " + e.getMessage());
            return false;
        }
    }

    /**
     * Genera un PDF tipo ticket para la venta.
     */
    private String generarFacturaPDF(Venta venta) throws Exception {

        String nombreArchivo = "factura_" + venta.getIdVenta() + ".pdf";
        String rutaBase = "C:/Minimarket/Facturas/";

        File carpeta = new File(rutaBase);
        if (!carpeta.exists()) carpeta.mkdirs();

        String rutaCompleta = rutaBase + nombreArchivo;

        // Tamaño tipo ticket
        Rectangle pageSize = new Rectangle(250, 600);
        Document document = new Document(pageSize, 10, 10, 10, 10);
        PdfWriter.getInstance(document, new java.io.FileOutputStream(rutaCompleta));
        document.open();

        // Fuentes
        Font titulo = new Font(Font.HELVETICA, 12, Font.BOLD);
        Font texto = new Font(Font.COURIER, 9);

        // Encabezado
        document.add(new Paragraph("MINIMARKET MALU", titulo));
        document.add(new Paragraph("NIT: 38700303", texto));
        document.add(new Paragraph("----------------------------------------", texto));

        // Info general
        document.add(new Paragraph("FACTURA #: " + venta.getIdVenta(), texto));
        document.add(new Paragraph("FECHA: " + venta.getFecha(), texto));
        document.add(new Paragraph("FORMA DE PAGO: " + venta.getFormaPago(), texto));
        document.add(new Paragraph("----------------------------------------", texto));

        // Detalles
        document.add(new Paragraph("PRODUCTOS", titulo));

        for (DetalleVenta det : venta.getDetalles()) {
            Producto producto = productoDAO.obtenerPorId(det.getProductoId());
            String nombre = (producto != null ? producto.getNombre() : "Producto " + det.getProductoId());

            document.add(new Paragraph(
                    nombre + " x" + det.getCantidad() + "  $" + det.getSubtotal(),
                    texto
            ));
        }

        document.add(new Paragraph("----------------------------------------", texto));
        document.add(new Paragraph("TOTAL: $" + venta.getTotal(), titulo));
        document.add(new Paragraph("----------------------------------------", texto));
        document.add(new Paragraph("¡GRACIAS POR SU COMPRA!", texto));

        document.close();
        return rutaCompleta;
    }


    /**
     * Enviar factura por WhatsApp o abrirla si no hay teléfono.
     * Nota: este método NO participa en la transacción DB.
     */
    public void enviarFacturaWhatsApp(Venta venta) {
        try {
            Cliente cliente = null;
            if (venta.getClienteId() != null) {
                cliente = new ClienteDAO().obtenerPorId(venta.getClienteId());
            }

            // Verificar que el cliente y teléfono existan y no estén vacíos
            if (cliente == null || cliente.getTelefono() == null || cliente.getTelefono().isBlank()) {
                // Abrir PDF local si no hay teléfono
                if (venta.getRutaTicket() != null && !venta.getRutaTicket().isBlank()) {
                    Desktop.getDesktop().open(new File(venta.getRutaTicket()));
                    System.out.println("✅ Factura descargada localmente.");
                } else {
                    System.out.println("⚠️ No hay factura PDF para abrir localmente.");
                }
            } else {
                // Limpiar el teléfono, dejar solo dígitos
                String telefono = cliente.getTelefono().replaceAll("\\D+", "");
                if (telefono.isEmpty()) {
                    System.out.println("⚠️ Teléfono inválido para enviar WhatsApp.");
                    return;
                }

                // Construir mensaje
                StringBuilder mensaje = new StringBuilder();
                mensaje.append("¡Hola ").append(cliente.getNombre()).append("! 👋\n")
                        .append("Gracias por su compra en Malu Nit 38.700.303.\n")
                        .append("🧾 *Factura ID:* ").append(venta.getIdVenta()).append("\n")
                        .append("💰 *Total:* ").append(NumberFormat.getCurrencyInstance(new Locale("es","CO")).format(venta.getTotal())).append("\n")
                        .append("🛒 *Productos:*\n");

                for (DetalleVenta detalle : venta.getDetalles()) {
                    Producto producto = productoDAO.obtenerPorId(detalle.getProductoId());
                    mensaje.append("- ").append(producto != null ? producto.getNombre() : detalle.getProductoId())
                            .append(" | Cant: ").append(detalle.getCantidad())
                            .append(" | Subtotal: ").append(NumberFormat.getCurrencyInstance(new Locale("es","CO")).format(detalle.getSubtotal())).append("\n");
                }

                mensaje.append("\n📄 Para ver su factura completa, por favor solicítela en el local ");

                // URL de WhatsApp Web con mensaje codificado
                String url = "https://wa.me/" + telefono + "?text=" + URLEncoder.encode(mensaje.toString(), StandardCharsets.UTF_8.toString());

                Desktop.getDesktop().browse(new URI(url));
                System.out.println("✅ Mensaje de factura preparado para enviar por WhatsApp.");
            }
        } catch (Exception e) {
            System.err.println("❌ Error enviando factura WhatsApp: " + e.getMessage());
        }
    }

    /**
     * Devuelve la lista de productos que tienen stock disponible.
     */
    public List<Producto> obtenerProductosDisponibles() {

        List<Producto> lista = new java.util.ArrayList<>();

        String sql = """
                SELECT p.id, p.codigo, p.nombre, p.precio
                FROM productos p
                JOIN inventario i ON i.producto_id = p.id
                WHERE i.cantidad > 0
                ORDER BY p.nombre ASC
                """;

        try (Connection conn = ConexionDB.obtenerConexion();
             java.sql.PreparedStatement stmt = conn.prepareStatement(sql);
             java.sql.ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Producto prod = new Producto();
                prod.setId(rs.getInt("id"));
                prod.setCodigo(rs.getString("codigo"));
                prod.setNombre(rs.getString("nombre"));
                prod.setPrecio(rs.getBigDecimal("precio").doubleValue());
                lista.add(prod);
            }

        } catch (Exception e) {
            System.err.println("❌ Error al obtener productos disponibles: " + e.getMessage());
        }

        return lista;
    }
}
