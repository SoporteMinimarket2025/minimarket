package com.minimarket.app.ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        Parent root = FXMLLoader.load(getClass().getResource(
                "/com/minimarket/app/vista/loginview.fxml"));

        Scene escena = new Scene(root);

        primaryStage.setTitle("Iniciar Sesión - Minimarket");
        primaryStage.setScene(escena);

        primaryStage.setResizable(false); // 🔒 Evita agrandar
        primaryStage.centerOnScreen();    // 🔥 Se centra como app Android
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
