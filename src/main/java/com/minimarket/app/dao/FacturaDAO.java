package com.minimarket.app.dao;

import com.minimarket.app.config.ConexionDB;
import com.minimarket.app.modelo.Cliente;
import com.minimarket.app.modelo.Factura;
import com.minimarket.app.modelo.TipoFactura;
import com.minimarket.app.modelo.TipoIdentificacion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FacturaDAO {

    public List<Factura> obtenerTodas() throws SQLException {
        List<Factura> lista = new ArrayList<>();

        String sql = "SELECT f.*, c.id AS cliente_id, c.nombre, c.apellido, c.tipo_identificacion, " +
                "c.identificacion, c.telefono, c.email, c.fecha_registro, c.activo " +
                "FROM factura f " +
                "JOIN clientes c ON f.id_cliente = c.id";

        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Factura f = construirFacturaDesdeResultSet(rs);
                lista.add(f);
            }
        }

        return lista;
    }

    public boolean guardar(Factura f) throws SQLException {
        String sql = "INSERT INTO factura (fecha, total, tipo, id_cliente) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, f.getFecha());
            stmt.setDouble(2, f.getTotal());
            stmt.setString(3, f.getTipo().name());
            stmt.setInt(4, f.getIdCliente());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int idFactura) throws SQLException {
        String sql = "DELETE FROM factura WHERE id_factura = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idFactura);
            return stmt.executeUpdate() > 0;
        }
    }

    public Factura buscarPorId(int idFactura) throws SQLException {
        String sql = "SELECT f.*, c.id AS cliente_id, c.nombre, c.apellido, c.tipo_identificacion, " +
                "c.identificacion, c.telefono, c.email, c.fecha_registro, c.activo " +
                "FROM factura f " +
                "JOIN clientes c ON f.id_cliente = c.id " +
                "WHERE f.id_factura = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idFactura);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return construirFacturaDesdeResultSet(rs);
            }
        }

        return null;
    }

    private Factura construirFacturaDesdeResultSet(ResultSet rs) throws SQLException {
        Factura f = new Factura();
        f.setIdFactura(rs.getInt("id_factura"));
        f.setFecha(rs.getDate("fecha"));
        f.setTotal(rs.getDouble("total"));
        f.setTipo(TipoFactura.valueOf(rs.getString("tipo")));
        f.setIdCliente(rs.getInt("id_cliente"));

        Cliente cliente = new Cliente();
        cliente.setId(rs.getInt("cliente_id"));
        cliente.setNombre(rs.getString("nombre"));
        cliente.setApellido(rs.getString("apellido"));
        cliente.setTipoIdentificacion(TipoIdentificacion.valueOf(rs.getString("tipo_identificacion"))); // ✅ Enum
        cliente.setIdentificacion(rs.getString("identificacion"));
        cliente.setTelefono(rs.getString("telefono"));
        cliente.setEmail(rs.getString("email"));
        cliente.setFechaRegistro(rs.getDate("fecha_registro").toLocalDate());
        cliente.setActivo(rs.getBoolean("activo"));

        f.setCliente(cliente);
        return f;
    }
}
