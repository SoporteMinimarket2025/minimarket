package com.minimarket.app.modelo;

import java.time.LocalDateTime;

public class TokenRecuperacion {

    private int usuarioId;
    private String token;
    private LocalDateTime expiracion;

    // Constructor vacío (requerido por algunos frameworks)
    public TokenRecuperacion() {
    }

    // Constructor completo
    public TokenRecuperacion(int usuarioId, String token, LocalDateTime expiracion) {
        this.usuarioId = usuarioId;
        this.token = token;
        this.expiracion = expiracion;
    }

    // Getters y Setters
    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public LocalDateTime getExpiracion() {
        return expiracion;
    }

    public void setExpiracion(LocalDateTime expiracion) {
        this.expiracion = expiracion;
    }

    @Override
    public String toString() {
        return "TokenRecuperacion{" +
                "usuarioId=" + usuarioId +
                ", token='" + token + '\'' +
                ", expiracion=" + expiracion +
                '}';
    }
}
