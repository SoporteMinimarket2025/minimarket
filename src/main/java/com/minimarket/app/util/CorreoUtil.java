package com.minimarket.app.util;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

public class CorreoUtil {

    // ✅ Cambia solo la clave por la contraseña de aplicación de Gmail
    private static final String REMITENTE = "soporte.minimarket2025@gmail.com";
    private static final String CLAVE = "jlku xzdl hles zlnm";

    public static boolean enviarCorreo(String destinatario, String asunto, String cuerpo) {
        // Configuración del servidor SMTP de Gmail
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true"); // TLS
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        // Sesión de correo con autenticación
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(REMITENTE, CLAVE);
            }
        });

        try {
            // Crear el mensaje
            Message mensaje = new MimeMessage(session);
            mensaje.setFrom(new InternetAddress(REMITENTE));
            mensaje.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));
            mensaje.setSubject(asunto);
            mensaje.setText(cuerpo);

            // Enviar el mensaje
            Transport.send(mensaje);
            System.out.println("✅ Correo enviado a " + destinatario);
            return true;

        } catch (MessagingException e) {
            System.err.println("❌ Error al enviar correo:");
            e.printStackTrace();
            return false;
        }
    }
}
