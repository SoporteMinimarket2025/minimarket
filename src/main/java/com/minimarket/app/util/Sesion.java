package com.minimarket.app.util;

import com.minimarket.app.modelo.Usuario;
import com.minimarket.app.modelo.Rol;

public class Sesion {
    private static Usuario usuarioActual;

    public static void setUsuarioActual(Usuario usuario) {
        usuarioActual = usuario;
    }

    public static Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public static boolean esAdmin() {
        return usuarioActual != null && usuarioActual.getRol() == Rol.ADMIN;
    }

    public static void cerrarSesion() {
        usuarioActual = null;
    }
}
