package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.Cliente;
import com.minimarket.app.modelo.Factura;
import com.minimarket.app.modelo.TipoFactura;
import com.minimarket.app.modelo.TipoIdentificacion;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FacturaDAO {

    /**
     * Obtiene todas las facturas de la base de datos,
     * incluyendo los datos del cliente si existen (LEFT JOIN).
     * @return lista de facturas con cliente asociado si aplica.
     * @throws SQLException en caso de error en la consulta.
     */
    public List<Factura> obtenerTodas() throws SQLException {
        List<Factura> lista = new ArrayList<>();

        String sql = "SELECT f.*, c.id AS cliente_id, c.nombre, c.apellido, c.tipo_identificacion, " +
                "c.identificacion, c.telefono, c.email, c.fecha_registro, c.activo " +
                "FROM factura f " +
                "LEFT JOIN clientes c ON f.id_cliente = c.id";  // LEFT JOIN para incluir facturas sin cliente

        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            // Por cada fila obtenida, construye un objeto Factura y lo agrega a la lista
            while (rs.next()) {
                Factura f = construirFacturaDesdeResultSet(rs);
                lista.add(f);
            }
        }

        return lista;
    }

    /**
     * Inserta una factura en la base de datos usando una conexión externa
     * (útil para manejar transacciones).
     * @param f factura a guardar
     * @param conn conexión SQL con autoCommit = false
     * @return true si se guardó exitosamente y se asignó el id generado
     * @throws SQLException en caso de error.
     */
    public boolean guardar(Factura f, Connection conn) throws SQLException {
        String sql = "INSERT INTO factura (fecha, total, tipo, id_cliente, codigo) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // Fecha: convertir LocalDate a java.sql.Date
            if (f.getFecha() != null) {
                stmt.setDate(1, Date.valueOf(f.getFecha()));
            } else {
                stmt.setNull(1, Types.DATE);
            }

            // Total: BigDecimal directo
            stmt.setBigDecimal(2, f.getTotal());

            // Tipo: enum a String
            if (f.getTipo() != null) {
                stmt.setString(3, f.getTipo().name());
            } else {
                stmt.setNull(3, Types.VARCHAR);
            }

            // id_cliente: Integer nullable
            if (f.getIdCliente() != null) {
                stmt.setInt(4, f.getIdCliente());
            } else {
                stmt.setNull(4, Types.INTEGER);
            }

            // codigo: Integer nullable
            if (f.getCodigo() != null) {
                stmt.setInt(5, f.getCodigo());
            } else {
                stmt.setNull(5, Types.INTEGER);
            }

            int filas = stmt.executeUpdate();

            if (filas > 0) {
                // Obtener el id autogenerado por la BD y asignarlo al objeto
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        f.setIdFactura(rs.getInt(1)); // Captura ID generado
                    }
                }
                return true;
            }
        }
        return false;
    }

    /**
     * Busca una factura por su ID, incluyendo información del cliente.
     * @param idFactura id de la factura a buscar.
     * @return objeto Factura o null si no existe.
     * @throws SQLException en caso de error en la consulta.
     */
    public Factura buscarPorId(int idFactura) throws SQLException {
        String sql = "SELECT f.*, c.id AS cliente_id, c.nombre, c.apellido, c.tipo_identificacion, " +
                "c.identificacion, c.telefono, c.email, c.fecha_registro, c.activo " +
                "FROM factura f " +
                "LEFT JOIN clientes c ON f.id_cliente = c.id " +
                "WHERE f.id_factura = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idFactura);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return construirFacturaDesdeResultSet(rs);
                }
            }
        }
        return null;
    }

    /**
     * Construye un objeto Factura a partir del ResultSet obtenido en la consulta SQL.
     * Se mapea cada columna del ResultSet a un atributo de Factura,
     * incluyendo el cliente asociado si existe.
     *
     * @param rs ResultSet con los datos de factura y cliente
     * @return objeto Factura con cliente asociado si aplica
     * @throws SQLException en caso de error al obtener datos del ResultSet.
     */
    private Factura construirFacturaDesdeResultSet(ResultSet rs) throws SQLException {
        Factura f = new Factura();

        // ID factura
        f.setIdFactura(rs.getInt("id_factura"));

        // Fecha: convertir java.sql.Date a LocalDate
        Date fechaSql = rs.getDate("fecha");
        if (fechaSql != null) {
            f.setFecha(fechaSql.toLocalDate());
        } else {
            f.setFecha(null);
        }

        // Total: BigDecimal, si es null asigna BigDecimal.ZERO
        BigDecimal total = rs.getBigDecimal("total");
        f.setTotal(total != null ? total : BigDecimal.ZERO);

        // Tipo: enum TipoFactura, puede ser null
        String tipoStr = rs.getString("tipo");
        if (tipoStr != null) {
            f.setTipo(TipoFactura.valueOf(tipoStr));
        } else {
            f.setTipo(null);
        }

        // idCliente: puede ser null
        int idCliente = rs.getInt("id_cliente");
        if (rs.wasNull()) {
            f.setIdCliente(null);
        } else {
            f.setIdCliente(idCliente);
        }

        // codigo: puede ser null
        int codigo = rs.getInt("codigo");
        if (rs.wasNull()) {
            f.setCodigo(null);
        } else {
            f.setCodigo(codigo);
        }

        // Cliente: cargar solo si existe
        int clienteId = rs.getInt("cliente_id");
        if (!rs.wasNull()) {
            Cliente cliente = new Cliente();
            cliente.setId(clienteId);
            cliente.setNombre(rs.getString("nombre"));
            cliente.setApellido(rs.getString("apellido"));
            String tipoIdStr = rs.getString("tipo_identificacion");
            if (tipoIdStr != null) {
                cliente.setTipoIdentificacion(TipoIdentificacion.valueOf(tipoIdStr));
            }
            cliente.setIdentificacion(rs.getString("identificacion"));
            cliente.setTelefono(rs.getString("telefono"));
            cliente.setEmail(rs.getString("email"));
            Date fechaRegistroSql = rs.getDate("fecha_registro");
            if (fechaRegistroSql != null) {
                cliente.setFechaRegistro(fechaRegistroSql.toLocalDate());
            }
            cliente.setActivo(rs.getBoolean("activo"));

            f.setCliente(cliente);
        } else {
            f.setCliente(null);
        }

        return f;
    }

    public boolean eliminar(int idFactura) throws SQLException {
        String sql = "DELETE FROM factura WHERE id_factura = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idFactura);

            int filasAfectadas = stmt.executeUpdate();

            return filasAfectadas > 0; // true si eliminó alguna fila
        }
    }

}
