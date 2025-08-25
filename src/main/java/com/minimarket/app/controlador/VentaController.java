package com.minimarket.app.controlador;

import com.minimarket.app.dao.*;
import com.minimarket.app.modelo.*;
import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.List;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

public class VentaController {

    private final VentaDAO ventaDAO = new VentaDAO();
    private final DetalleVentaDAO detalleDAO = new DetalleVentaDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final CuentaDAO cuentaDAO = new CuentaDAO();
    private final MovimientoCuentaDAO movimientoCuentaDAO = new MovimientoCuentaDAO();

    public List<Producto> obtenerProductosDisponibles() {
        return productoDAO.obtenerTodos();
    }

    public boolean hayStockDisponible(int idProducto, int cantidadSolicitada) {
        Producto producto = productoDAO.obtenerPorId(idProducto);
        return producto != null && producto.getStock() >= cantidadSolicitada;
    }

    public BigDecimal calcularSubtotal(int cantidad, BigDecimal precioUnitario) {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }

    public boolean registrarVenta(Venta venta) {
        Connection conn = null;
        try {
            conn = ventaDAO.getConnection(); // Obtener conexión de la DAO
            conn.setAutoCommit(false); // Iniciamos transacción

            venta.setFecha(LocalDateTime.now());

            // Verificar stock
            for (DetalleVenta detalle : venta.getDetalles()) {
                if (!hayStockDisponible(detalle.getIdProducto(), detalle.getCantidad())) {
                    System.err.println("❌ Stock insuficiente para producto ID: " + detalle.getIdProducto());
                    return false;
                }
            }

            // Calcular total
            BigDecimal total = BigDecimal.ZERO;
            for (DetalleVenta detalle : venta.getDetalles()) {
                detalle.calcularSubtotal();
                total = total.add(detalle.getSubtotal());
            }
            venta.setTotal(total);

            // Insertar venta
            int idVenta = ventaDAO.insertarVenta(venta, conn);
            if (idVenta <= 0) {
                conn.rollback();
                return false;
            }

            // Insertar detalles y descontar stock
            for (DetalleVenta detalle : venta.getDetalles()) {
                detalle.setIdVenta(idVenta);
                if (!detalleDAO.insertarDetalleVenta(detalle, conn)) {
                    conn.rollback();
                    return false;
                }
                if (!productoDAO.descontarStock(detalle.getIdProducto(), detalle.getCantidad(), conn)) {
                    conn.rollback();
                    return false;
                }
            }

            // Manejo de crédito
            if (venta.getFormaPago() == FormaPago.CREDITO && venta.getClienteId() != null) {
                Cuenta cuenta = cuentaDAO.obtenerCuentaPorClienteId(venta.getClienteId(), conn);
                if (cuenta == null) {
                    cuenta = new Cuenta();
                    cuenta.setClienteId(venta.getClienteId());
                    cuenta.setSaldo(total);
                    cuenta.setPermitidoCredito(true);
                    cuenta.setFechaActualizacion(LocalDateTime.now());
                    if (!cuentaDAO.crearCuenta(cuenta, conn)) {
                        conn.rollback();
                        return false;
                    }

                    cuenta = cuentaDAO.obtenerCuentaPorClienteId(venta.getClienteId(), conn);
                    if (cuenta == null) {
                        conn.rollback();
                        return false;
                    }
                } else {
                    BigDecimal nuevoSaldo = cuenta.getSaldo().add(total);
                    if (!cuentaDAO.actualizarSaldo(cuenta.getIdCuenta(), nuevoSaldo, conn)) {
                        conn.rollback();
                        return false;
                    }
                }

                MovimientoCuenta movimiento = new MovimientoCuenta();
                movimiento.setCuentaId(cuenta.getIdCuenta());
                movimiento.setTipo(TipoMovimiento.COMPRA);
                movimiento.setMonto(total);
                movimiento.setFecha(LocalDateTime.now());
                movimiento.setObservacion("Venta ID " + idVenta);

                if (!movimientoCuentaDAO.registrarMovimiento(movimiento, conn)) {
                    conn.rollback();
                    return false;
                }
            }

            conn.commit(); // Todo bien, confirmamos transacción
            procesarFacturaDespacho(venta);

            return true;

        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (Exception ex) {}
            System.err.println("❌ Error al registrar venta: " + e.getMessage());
            return false;
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (Exception ex) {}
        }
    }

    public Venta obtenerVentaPorId(int idVenta) {
        Venta venta = ventaDAO.obtenerVentaPorId(idVenta);
        if (venta != null) {
            venta.setDetalles(detalleDAO.obtenerDetallesPorVenta(idVenta));
        }
        return venta;
    }

    public void procesarFacturaDespacho(Venta venta) {
        try {
            Cliente cliente = null;
            if (venta.getClienteId() != null) {
                ClienteDAO clienteDAO = new ClienteDAO();
                cliente = clienteDAO.obtenerPorId(venta.getClienteId());
            }

            String rutaPDF = generarFacturaPDF(venta);

            if (cliente == null || cliente.getTelefono() == null || cliente.getTelefono().isBlank()) {
                Desktop.getDesktop().open(new File(rutaPDF));
                System.out.println("✅ Factura descargada localmente.");
            } else {
                String numeroWhatsApp = cliente.getTelefono().replaceAll("\\D+", "");
                StringBuilder mensaje = new StringBuilder();
                mensaje.append("¡Hola ").append(cliente.getNombre()).append("! 👋\n");
                mensaje.append("Gracias por su compra en Minimarket.\n");
                mensaje.append("🧾 *Factura ID:* ").append(venta.getIdVenta()).append("\n");
                mensaje.append("💰 *Total:* $").append(venta.getTotal()).append("\n");
                mensaje.append("🛒 *Productos:*\n");
                for (DetalleVenta detalle : venta.getDetalles()) {
                    Producto producto = productoDAO.obtenerPorId(detalle.getIdProducto());
                    mensaje.append("- ").append(producto.getNombre())
                            .append(" | Cant: ").append(detalle.getCantidad())
                            .append(" | Subtotal: $").append(detalle.getSubtotal()).append("\n");
                }
                mensaje.append("\n📄 Puede ver su factura en el archivo generado: ").append(rutaPDF);

                String url = "https://wa.me/" + numeroWhatsApp +
                        "?text=" + URLEncoder.encode(mensaje.toString(), StandardCharsets.UTF_8.toString());

                Desktop.getDesktop().browse(new URI(url));
                System.out.println("✅ Factura enviada por WhatsApp.");
            }
        } catch (Exception e) {
            System.err.println("❌ Error procesando factura: " + e.getMessage());
        }
    }

    private String generarFacturaPDF(Venta venta) throws Exception {
        String nombreArchivo = "factura_" + venta.getIdVenta() + ".pdf";
        String ruta = "C:/Minimarket/Facturas/" + nombreArchivo;

        File carpeta = new File("C:/Minimarket/Facturas/");
        if (!carpeta.exists()) carpeta.mkdirs();

        try (FileOutputStream fos = new FileOutputStream(ruta)) {
            Document documento = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(documento, fos);
            documento.open();

            Paragraph nombreEmpresa = new Paragraph("MINIMARKET", new Font(Font.HELVETICA, 20, Font.BOLD));
            nombreEmpresa.setAlignment(Element.ALIGN_CENTER);
            documento.add(nombreEmpresa);

            Paragraph direccionEmpresa = new Paragraph("Dirección: Calle Ficticia 123 - Ciudad", new Font(Font.HELVETICA, 10));
            direccionEmpresa.setAlignment(Element.ALIGN_CENTER);
            documento.add(direccionEmpresa);

            Paragraph telefonoEmpresa = new Paragraph("Teléfono: 300 000 0000", new Font(Font.HELVETICA, 10));
            telefonoEmpresa.setAlignment(Element.ALIGN_CENTER);
            documento.add(telefonoEmpresa);

            documento.add(Chunk.NEWLINE);

            PdfPTable tablaDatos = new PdfPTable(2);
            tablaDatos.setWidthPercentage(100);
            tablaDatos.setSpacingBefore(10);
            tablaDatos.addCell(celdaSinBorde("Factura Nº: " + venta.getIdVenta()));
            tablaDatos.addCell(celdaSinBorde("Fecha: " + venta.getFecha()));
            tablaDatos.addCell(celdaSinBorde("Forma de Pago: " + venta.getFormaPago()));

            Cliente cliente = null;
            if (venta.getClienteId() != null) {
                ClienteDAO clienteDAO = new ClienteDAO();
                cliente = clienteDAO.obtenerPorId(venta.getClienteId());
            }
            if (cliente != null) {
                tablaDatos.addCell(celdaSinBorde("Cliente: " + cliente.getNombre() + " " + cliente.getApellido()));
                tablaDatos.addCell(celdaSinBorde("Cedula: " + cliente.getIdentificacion()));
                tablaDatos.addCell(celdaSinBorde("Telefono: " + cliente.getTelefono()));
            } else {
                tablaDatos.addCell(celdaSinBorde("Cliente: Venta mostrador"));
            }

            documento.add(tablaDatos);
            documento.add(Chunk.NEWLINE);

            PdfPTable tablaProductos = new PdfPTable(new float[]{1, 4, 2});
            tablaProductos.setWidthPercentage(100);
            tablaProductos.addCell(celdaHeader("Cant."));
            tablaProductos.addCell(celdaHeader("Descripción"));
            tablaProductos.addCell(celdaHeader("Subtotal"));

            for (DetalleVenta detalle : venta.getDetalles()) {
                Producto producto = productoDAO.obtenerPorId(detalle.getIdProducto());
                tablaProductos.addCell(celdaNormal(String.valueOf(detalle.getCantidad())));
                tablaProductos.addCell(celdaNormal(producto.getNombre()));
                tablaProductos.addCell(celdaNormal("$" + detalle.getSubtotal()));
            }

            documento.add(tablaProductos);
            documento.add(Chunk.NEWLINE);

            Paragraph total = new Paragraph("TOTAL: $" + venta.getTotal(), new Font(Font.HELVETICA, 12, Font.BOLD));
            total.setAlignment(Element.ALIGN_RIGHT);
            documento.add(total);

            if (venta.getFormaPago() == FormaPago.EFECTIVO && venta.getPagoRecibido() != null) {
                BigDecimal cambio = venta.getPagoRecibido().subtract(venta.getTotal());
                Paragraph efectivoRecibido = new Paragraph("Efectivo recibido: $" + venta.getPagoRecibido(), new Font(Font.HELVETICA, 10));
                efectivoRecibido.setAlignment(Element.ALIGN_RIGHT);
                documento.add(efectivoRecibido);

                Paragraph cambioTxt = new Paragraph("Cambio: $" + cambio, new Font(Font.HELVETICA, 10, Font.BOLD));
                cambioTxt.setAlignment(Element.ALIGN_RIGHT);
                documento.add(cambioTxt);
            }

            documento.add(Chunk.NEWLINE);
            Paragraph gracias = new Paragraph("¡Gracias por su compra!", new Font(Font.HELVETICA, 12, Font.BOLD));
            gracias.setAlignment(Element.ALIGN_CENTER);
            documento.add(gracias);

            documento.close();
        }

        return ruta;
    }

    private PdfPCell celdaSinBorde(String texto) {
        PdfPCell celda = new PdfPCell(new Phrase(texto, new Font(Font.HELVETICA, 10)));
        celda.setBorder(Rectangle.NO_BORDER);
        return celda;
    }

    private PdfPCell celdaHeader(String texto) {
        PdfPCell celda = new PdfPCell(new Phrase(texto, new Font(Font.HELVETICA, 10, Font.BOLD)));
        celda.setHorizontalAlignment(Element.ALIGN_CENTER);
        return celda;
    }

    private PdfPCell celdaNormal(String texto) {
        PdfPCell celda = new PdfPCell(new Phrase(texto, new Font(Font.HELVETICA, 10)));
        celda.setHorizontalAlignment(Element.ALIGN_CENTER);
        return celda;
    }
}
