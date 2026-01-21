package com.minimarket.app.controlador;

import com.minimarket.app.dao.ClienteDAO;
import com.minimarket.app.modelo.Cliente;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

public class ClienteController {

    private final ClienteDAO clienteDAO = new ClienteDAO();

    public List<Cliente> obtenerTodos() {
        try {
            return clienteDAO.obtenerTodos();
        } catch (SQLException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public boolean guardar(Cliente cliente) {
        try {
            return clienteDAO.guardar(cliente);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean actualizar(Cliente cliente) {
        try {
            return clienteDAO.actualizar(cliente);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminar(int id) {
        try {
            return clienteDAO.eliminar(id);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Cliente> buscarPorIdentificacionONombre(String texto) {
        try {
            return clienteDAO.buscarPorIdentificacionONombre(texto);
        } catch (SQLException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public Cliente buscarPorId(int id) {
        try {
            return clienteDAO.obtenerPorId(id);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Cliente buscarPorIdentificacion(String identificacion) {
        try {
            return clienteDAO.buscarPorIdentificacion(identificacion);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Cliente obtenerClienteGenerico() {
        try {
            return clienteDAO.obtenerClienteGenerico();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

}
