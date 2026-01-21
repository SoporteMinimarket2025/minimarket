package com.minimarket.app.dao;

import com.minimarket.app.modelo.Producto;
import com.minimarket.app.config.ConexionDB;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

/**
 * DAO para manejar las operaciones CRUD de Productos en la base de datos.
 */
public class ProductoDAO {

    /**
     * Agrega un nuevo producto a la base de datos.
     * @param producto el producto a agregar.
     * @return true si se agregó correctamente, false si hubo error.
     */
    public boolean agregarProducto(Producto producto) {
        String sql = "INSERT INTO productos (codigo, nombre, descripcion, precio, categoria_id, proveedor_id, activo) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, producto.getCodigo());
            stmt.setString(2, producto.getNombre());
            stmt.setString(3, producto.getDescripcion());
            stmt.setDouble(4, producto.getPrecio());
            // setObject permite pasar null para categoriaId o proveedorId si es necesario
            stmt.setObject(5, producto.getCategoriaId(), Types.INTEGER);
            stmt.setObject(6, producto.getProveedorId(), Types.INTEGER);
            stmt.setBoolean(7, producto.isActivo());

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al agregar producto: " + e.getMessage());
            return false;
        }
    }

    /**
     * Actualiza un producto existente en la base de datos.
     * @param producto el producto con datos actualizados.
     * @return true si se actualizó correctamente, false si hubo error.
     */
    public boolean actualizarProducto(Producto producto) {
        String sql = "UPDATE productos SET codigo=?, nombre=?, descripcion=?, precio=?, categoria_id=?, proveedor_id=?, activo=? WHERE id=?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, producto.getCodigo());
            stmt.setString(2, producto.getNombre());
            stmt.setString(3, producto.getDescripcion());
            stmt.setDouble(4, producto.getPrecio());
            stmt.setObject(5, producto.getCategoriaId(), Types.INTEGER);
            stmt.setObject(6, producto.getProveedorId(), Types.INTEGER);
            stmt.setBoolean(7, producto.isActivo());
            stmt.setInt(8, producto.getId());

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al actualizar producto: " + e.getMessage());
            return false;
        }
    }

    /**
     * Elimina un producto de la base de datos dado su ID.
     * @param id el ID del producto a eliminar.
     * @return true si se eliminó correctamente, false si hubo error.
     */
    public boolean eliminarProducto(int id) {
        String sql = "DELETE FROM productos WHERE id=?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al eliminar producto: " + e.getMessage());
            return false;
        }
    }

    /**
     * Obtiene todos los productos con sus nombres de categoría y proveedor.
     * @return lista observable con todos los productos.
     */
    public ObservableList<Producto> obtenerTodos() {
        ObservableList<Producto> lista = FXCollections.observableArrayList();

        // Consulta con LEFT JOIN para traer datos completos, usando 'id' como clave primaria
        String sql = """
            SELECT p.id, p.codigo, p.nombre, p.descripcion, p.precio, 
                   p.categoria_id, p.proveedor_id,
                   c.nombre AS categoria_nombre,
                   pr.nombre AS proveedor_nombre,
                   p.activo
            FROM productos p
            LEFT JOIN categorias c ON p.categoria_id = c.id
            LEFT JOIN proveedores pr ON p.proveedor_id = pr.id
        """;

        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Producto producto = new Producto();
                producto.setId(rs.getInt("id"));
                producto.setCodigo(rs.getString("codigo"));
                producto.setNombre(rs.getString("nombre"));
                producto.setDescripcion(rs.getString("descripcion"));
                producto.setPrecio(rs.getDouble("precio"));
                producto.setCategoriaId(rs.getInt("categoria_id"));
                producto.setProveedorId(rs.getInt("proveedor_id"));
                producto.setCategoriaNombre(rs.getString("categoria_nombre"));
                producto.setProveedorNombre(rs.getString("proveedor_nombre"));
                producto.setActivo(rs.getBoolean("activo"));

                lista.add(producto);
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener productos: " + e.getMessage());
        }

        return lista;
    }

    /**
     * Busca productos por nombre usando LIKE.
     * @param nombre texto para filtrar por nombre.
     * @return lista observable con productos que coinciden.
     */
    public ObservableList<Producto> buscarPorNombre(String nombre) {
        ObservableList<Producto> lista = FXCollections.observableArrayList();

        String sql = """
            SELECT p.id, p.codigo, p.nombre, p.descripcion, p.precio, 
                   p.categoria_id, p.proveedor_id,
                   c.nombre AS categoria_nombre, 
                   pr.nombre AS proveedor_nombre,
                   p.activo
            FROM productos p
            LEFT JOIN categorias c ON p.categoria_id = c.id
            LEFT JOIN proveedores pr ON p.proveedor_id = pr.id
            WHERE p.nombre LIKE ?
        """;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + nombre + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Producto producto = new Producto();
                producto.setId(rs.getInt("id"));
                producto.setCodigo(rs.getString("codigo"));
                producto.setNombre(rs.getString("nombre"));
                producto.setDescripcion(rs.getString("descripcion"));
                producto.setPrecio(rs.getDouble("precio"));
                producto.setCategoriaId(rs.getInt("categoria_id"));
                producto.setProveedorId(rs.getInt("proveedor_id"));
                producto.setCategoriaNombre(rs.getString("categoria_nombre"));
                producto.setProveedorNombre(rs.getString("proveedor_nombre"));
                producto.setActivo(rs.getBoolean("activo"));
                lista.add(producto);
            }

        } catch (SQLException e) {
            System.err.println("Error al buscar productos: " + e.getMessage());
        }

        return lista;
    }

    /**
     * Busca productos cuyo código comience con el texto dado (autocomplete).
     * @param codigoParcial texto parcial del código.
     * @return lista observable con productos que coinciden.
     */
    public ObservableList<Producto> buscarPorCodigo(String codigoParcial) {
        ObservableList<Producto> lista = FXCollections.observableArrayList();

        String sql = """
            SELECT p.id, p.codigo, p.nombre, p.descripcion, p.precio, 
                   p.categoria_id, p.proveedor_id,
                   c.nombre AS categoria_nombre, 
                   pr.nombre AS proveedor_nombre,
                   p.activo
            FROM productos p
            LEFT JOIN categorias c ON p.categoria_id = c.id
            LEFT JOIN proveedores pr ON p.proveedor_id = pr.id
            WHERE p.codigo LIKE ?
        """;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, codigoParcial + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Producto producto = new Producto();
                producto.setId(rs.getInt("id"));
                producto.setCodigo(rs.getString("codigo"));
                producto.setNombre(rs.getString("nombre"));
                producto.setDescripcion(rs.getString("descripcion"));
                producto.setPrecio(rs.getDouble("precio"));
                producto.setCategoriaId(rs.getInt("categoria_id"));
                producto.setProveedorId(rs.getInt("proveedor_id"));
                producto.setCategoriaNombre(rs.getString("categoria_nombre"));
                producto.setProveedorNombre(rs.getString("proveedor_nombre"));
                producto.setActivo(rs.getBoolean("activo"));
                lista.add(producto);
            }

        } catch (SQLException e) {
            System.err.println("Error al buscar productos por código: " + e.getMessage());
        }

        return lista;
    }

    /**
     * Obtiene solo los productos que están activos.
     * @return lista observable con productos activos.
     */
    public ObservableList<Producto> obtenerActivos() {
        ObservableList<Producto> lista = FXCollections.observableArrayList();

        String sql = """
            SELECT p.id, p.codigo, p.nombre, p.descripcion, p.precio,
                   p.categoria_id, p.proveedor_id,
                   c.nombre AS categoria_nombre,
                   pr.nombre AS proveedor_nombre,
                   p.activo
            FROM productos p
            LEFT JOIN categorias c ON p.categoria_id = c.id
            LEFT JOIN proveedores pr ON p.proveedor_id = pr.id
            WHERE p.activo = true
        """;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Producto producto = new Producto();
                producto.setId(rs.getInt("id"));
                producto.setCodigo(rs.getString("codigo"));
                producto.setNombre(rs.getString("nombre"));
                producto.setDescripcion(rs.getString("descripcion"));
                producto.setPrecio(rs.getDouble("precio"));
                producto.setCategoriaId(rs.getInt("categoria_id"));
                producto.setProveedorId(rs.getInt("proveedor_id"));
                producto.setCategoriaNombre(rs.getString("categoria_nombre"));
                producto.setProveedorNombre(rs.getString("proveedor_nombre"));
                producto.setActivo(rs.getBoolean("activo"));
                lista.add(producto);
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener productos activos: " + e.getMessage());
        }

        return lista;
    }

    public Producto obtenerPorId(int id) {
        Producto producto = null;
        String sql = "SELECT p.id, p.codigo, p.nombre, p.descripcion, p.precio, " +
                "p.categoria_id, p.proveedor_id, " +
                "c.nombre AS categoria_nombre, pr.nombre AS proveedor_nombre, p.activo " +
                "FROM productos p " +
                "LEFT JOIN categorias c ON p.categoria_id = c.id " +
                "LEFT JOIN proveedores pr ON p.proveedor_id = pr.id " +
                "WHERE p.id = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    producto = new Producto();
                    producto.setId(rs.getInt("id"));
                    producto.setCodigo(rs.getString("codigo"));
                    producto.setNombre(rs.getString("nombre"));
                    producto.setDescripcion(rs.getString("descripcion"));
                    producto.setPrecio(rs.getDouble("precio"));
                    producto.setCategoriaId(rs.getInt("categoria_id"));
                    producto.setProveedorId(rs.getInt("proveedor_id"));
                    producto.setCategoriaNombre(rs.getString("categoria_nombre"));
                    producto.setProveedorNombre(rs.getString("proveedor_nombre"));
                    producto.setActivo(rs.getBoolean("activo"));
                }
            }

        } catch (Exception e) {
            System.err.println("Error al obtener producto por ID: " + e.getMessage());
        }

        return producto;
    }

}
