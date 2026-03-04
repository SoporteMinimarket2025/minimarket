package com.minimarket.app.servicio;



public class LoginService {

    public boolean validarLogin(String usuario, String clave) {
        return usuario.equals("admin") && clave.equals("1234");
    }
}
