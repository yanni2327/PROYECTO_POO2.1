package com.miapp.vista;


import com.miapp.vista.LoginForm;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

     @Override
    public void start(Stage primaryStage) {
        // Mostrar el formulario de Login (LoginForm)
        LoginForm loginForm = new LoginForm();
        loginForm.start(primaryStage);
        System.out.println("JavaFX ha iniciado correctamente!");
    }


  // Llamar al método start() de LoginForm para que se muestre en la ventana principal
    

    public static void main(String[] args) {
        launch(args);  // Inicia la aplicación JavaFX
    }
}
