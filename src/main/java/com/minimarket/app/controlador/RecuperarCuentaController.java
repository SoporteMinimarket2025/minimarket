package com.minimarket.app.controlador;

import com.minimarket.app.dao.TokenRecuperacionDAO;
import com.minimarket.app.dao.UsuarioDAO;
import com.minimarket.app.modelo.TokenRecuperacion;
import com.minimarket.app.modelo.Usuario;
import com.minimarket.app.util.CorreoUtil;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RecuperarCuentaController {

    @FXML
    private TextField txtCorreo;

    @FXML
    private Label lblResultado;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final TokenRecuperacionDAO tokenDAO = new TokenRecuperacionDAO();

    @FXML
    private void recuperarCuenta() {
        String correo = txtCorreo.getText().trim();

        if (correo.isEmpty()) {
            mostrarMensaje("⚠️ Por favor ingresa un correo.", "orange");
            return;
        }

        if (!esCorreoValido(correo)) {
            mostrarMensaje("⚠️ Formato de correo inválido.", "orange");
            return;
        }

        Usuario usuario = usuarioDAO.obtenerUsuarioPorCorreo(correo);

        if (usuario == null) {
            mostrarMensaje("❌ No existe un usuario con ese correo.", "red");
            return;
        }

        // Generar token y guardar en la base de datos
        String token = UUID.randomUUID().toString();
        LocalDateTime expiracion = LocalDateTime.now().plusMinutes(30);
        TokenRecuperacion tokenRecuperacion = new TokenRecuperacion(usuario.getId(), token, expiracion);

        boolean guardado = tokenDAO.insertarToken(tokenRecuperacion);

        if (guardado) {
            String asunto = "Recuperación de Contraseña - Minimarket";
            String mensaje = "Hola " + usuario.getNombre() + ",\n\n"
                    + "Hemos recibido una solicitud para restablecer tu contraseña.\n\n"
                    + "🔐 Tu código de recuperación es:\n\n"
                    + token + "\n\n"
                    + "Este código será válido por 30 minutos.\n\n"
                    + "Si no solicitaste este cambio, puedes ignorar este mensaje.\n\n"
                    + "— Minimarket App";

            try {
                CorreoUtil.enviarCorreo(correo, asunto, mensaje);
                mostrarMensaje("✅ Código enviado. Abriendo formulario...", "green");

                // Cargar ventana para restablecer la contraseña
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/minimarket/app/vista/resetear_contrasena.fxml"));
                Parent root = loader.load();

                Stage stage = new Stage();
                stage.setTitle("Restablecer Contraseña");
                stage.setScene(new Scene(root));
                stage.setResizable(false);
                stage.show();

                // Cerrar la ventana de recuperación
                Stage ventanaActual = (Stage) txtCorreo.getScene().getWindow();
                ventanaActual.close();

            } catch (Exception e) {
                e.printStackTrace();
                mostrarMensaje("❌ Error al enviar el correo o abrir formulario.", "red");
            }
        } else {
            mostrarMensaje("❌ Error al generar el código de recuperación.", "red");
        }
    }

    private boolean esCorreoValido(String correo) {
        String regex = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,7}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(correo);
        return matcher.matches();
    }

    private void mostrarMensaje(String mensaje, String color) {
        lblResultado.setText(mensaje);
        lblResultado.setStyle("-fx-text-fill: " + color + ";");
    }
}
