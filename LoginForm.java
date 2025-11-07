package com.miapp.vista;

import com.miapp.operaciones.UsuarioDAO;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.stage.StageStyle;



public class LoginForm extends Application {
    
    private double xOffset = 0;
    private double yOffset = 0;

    @Override
    public void start(Stage primaryStage) {
        // Ventana sin decoración nativa para personalizar completamente
        primaryStage.initStyle(StageStyle.UNDECORATED);

        // ===== BARRA DE TÍTULO PERSONALIZADA (VERDE) =====
        HBox titleBar = createCustomTitleBar(primaryStage);

        // ===== CONTENEDOR PRINCIPAL =====
        VBox mainContainer = new VBox();
        mainContainer.setStyle("-fx-background-color: #f8fafc;");

        // ===== CARD CENTRAL =====
        VBox loginCard = new VBox(25);
        loginCard.setAlignment(Pos.CENTER);
        loginCard.setMaxWidth(420);
        loginCard.setMaxHeight(580);
        loginCard.setPadding(new Insets(40, 45, 40, 45));
        loginCard.setStyle(
            "-fx-background-color: white; " +
            "-fx-background-radius: 20; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 20, 0, 0, 4);"
        );

        // ===== LOGO CIRCULAR =====
        Circle logoCircle = new Circle(70);
        logoCircle.setFill(Color.web("#10b981"));
        logoCircle.setStroke(Color.web("#059669"));
        logoCircle.setStrokeWidth(4);
        
        try {
            Image logoImg = new Image(getClass().getResourceAsStream("/images/usuario_logo.png"));
            ImageView logoView = new ImageView(logoImg);
            logoView.setFitWidth(140);
            logoView.setFitHeight(140);
            logoView.setClip(new Circle(70, 70, 70));
            
            StackPane logoContainer = new StackPane(logoView);
            logoContainer.setEffect(new DropShadow(15, Color.rgb(16, 185, 129, 0.3)));
            loginCard.getChildren().add(logoContainer);
        } catch (Exception e) {
            // Si falla la imagen, usar círculo verde
            StackPane logoContainer = new StackPane(logoCircle);
            logoContainer.setEffect(new DropShadow(15, Color.rgb(16, 185, 129, 0.3)));
            loginCard.getChildren().add(logoContainer);
        }

        // ===== TÍTULO =====
        Label titleLabel = new Label("Welcome Back");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web("#111827"));
        
        Label subtitleLabel = new Label("Sign in to your account");
        subtitleLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        subtitleLabel.setTextFill(Color.web("#6b7280"));
        
        VBox titleBox = new VBox(5, titleLabel, subtitleLabel);
        titleBox.setAlignment(Pos.CENTER);

        // ===== CAMPO EMAIL =====
        Label emailLabel = new Label("Email");
        emailLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 13));
        emailLabel.setTextFill(Color.web("#374151"));
        
        TextField emailField = new TextField();
        emailField.setPromptText("your.email@example.com");
        emailField.setPrefHeight(45);
        emailField.setStyle(
            "-fx-background-color: #f9fafb; " +
            "-fx-background-radius: 10; " +
            "-fx-border-color: #e5e7eb; " +
            "-fx-border-width: 1.5; " +
            "-fx-border-radius: 10; " +
            "-fx-padding: 0 15; " +
            "-fx-font-size: 14px; " +
            "-fx-text-fill: #111827;"
        );
        emailField.setOnMouseEntered(e -> 
            emailField.setStyle(
                "-fx-background-color: white; " +
                "-fx-background-radius: 10; " +
                "-fx-border-color: #d1d5db; " +
                "-fx-border-width: 1.5; " +
                "-fx-border-radius: 10; " +
                "-fx-padding: 0 15; " +
                "-fx-font-size: 14px; " +
                "-fx-text-fill: #111827;"
            )
        );
        emailField.setOnMouseExited(e -> {
            if (!emailField.isFocused()) {
                emailField.setStyle(
                    "-fx-background-color: #f9fafb; " +
                    "-fx-background-radius: 10; " +
                    "-fx-border-color: #e5e7eb; " +
                    "-fx-border-width: 1.5; " +
                    "-fx-border-radius: 10; " +
                    "-fx-padding: 0 15; " +
                    "-fx-font-size: 14px; " +
                    "-fx-text-fill: #111827;"
                );
            }
        });
        emailField.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (isNowFocused) {
                emailField.setStyle(
                    "-fx-background-color: white; " +
                    "-fx-background-radius: 10; " +
                    "-fx-border-color: #10b981; " +
                    "-fx-border-width: 2; " +
                    "-fx-border-radius: 10; " +
                    "-fx-padding: 0 15; " +
                    "-fx-font-size: 14px; " +
                    "-fx-text-fill: #111827; " +
                    "-fx-effect: dropshadow(gaussian, rgba(16, 185, 129, 0.15), 8, 0, 0, 0);"
                );
            } else {
                emailField.setStyle(
                    "-fx-background-color: #f9fafb; " +
                    "-fx-background-radius: 10; " +
                    "-fx-border-color: #e5e7eb; " +
                    "-fx-border-width: 1.5; " +
                    "-fx-border-radius: 10; " +
                    "-fx-padding: 0 15; " +
                    "-fx-font-size: 14px; " +
                    "-fx-text-fill: #111827;"
                );
            }
        });
        
        VBox emailBox = new VBox(6, emailLabel, emailField);

        // ===== CAMPO PASSWORD =====
        Label passwordLabel = new Label("Password");
        passwordLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 13));
        passwordLabel.setTextFill(Color.web("#374151"));
        
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("••••••••");
        passwordField.setPrefHeight(45);
        passwordField.setStyle(
            "-fx-background-color: #f9fafb; " +
            "-fx-background-radius: 10; " +
            "-fx-border-color: #e5e7eb; " +
            "-fx-border-width: 1.5; " +
            "-fx-border-radius: 10; " +
            "-fx-padding: 0 15; " +
            "-fx-font-size: 14px; " +
            "-fx-text-fill: #111827;"
        );
        passwordField.setOnMouseEntered(e -> 
            passwordField.setStyle(
                "-fx-background-color: white; " +
                "-fx-background-radius: 10; " +
                "-fx-border-color: #d1d5db; " +
                "-fx-border-width: 1.5; " +
                "-fx-border-radius: 10; " +
                "-fx-padding: 0 15; " +
                "-fx-font-size: 14px; " +
                "-fx-text-fill: #111827;"
            )
        );
        passwordField.setOnMouseExited(e -> {
            if (!passwordField.isFocused()) {
                passwordField.setStyle(
                    "-fx-background-color: #f9fafb; " +
                    "-fx-background-radius: 10; " +
                    "-fx-border-color: #e5e7eb; " +
                    "-fx-border-width: 1.5; " +
                    "-fx-border-radius: 10; " +
                    "-fx-padding: 0 15; " +
                    "-fx-font-size: 14px; " +
                    "-fx-text-fill: #111827;"
                );
            }
        });
        passwordField.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (isNowFocused) {
                passwordField.setStyle(
                    "-fx-background-color: white; " +
                    "-fx-background-radius: 10; " +
                    "-fx-border-color: #10b981; " +
                    "-fx-border-width: 2; " +
                    "-fx-border-radius: 10; " +
                    "-fx-padding: 0 15; " +
                    "-fx-font-size: 14px; " +
                    "-fx-text-fill: #111827; " +
                    "-fx-effect: dropshadow(gaussian, rgba(16, 185, 129, 0.15), 8, 0, 0, 0);"
                );
            } else {
                passwordField.setStyle(
                    "-fx-background-color: #f9fafb; " +
                    "-fx-background-radius: 10; " +
                    "-fx-border-color: #e5e7eb; " +
                    "-fx-border-width: 1.5; " +
                    "-fx-border-radius: 10; " +
                    "-fx-padding: 0 15; " +
                    "-fx-font-size: 14px; " +
                    "-fx-text-fill: #111827;"
                );
            }
        });
        
        VBox passwordBox = new VBox(6, passwordLabel, passwordField);

        // ===== BOTÓN LOGIN =====
        Button loginButton = new Button("Sign In");
        loginButton.setPrefHeight(45);
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setFont(Font.font("System", FontWeight.BOLD, 15));
        loginButton.setCursor(Cursor.HAND);
        loginButton.setStyle(
            "-fx-background-color: #10b981; " +
            "-fx-text-fill: white; " +
            "-fx-background-radius: 10; " +
            "-fx-effect: dropshadow(gaussian, rgba(16, 185, 129, 0.3), 10, 0, 0, 2);"
        );
        loginButton.setOnMouseEntered(e -> 
            loginButton.setStyle(
                "-fx-background-color: #059669; " +
                "-fx-text-fill: white; " +
                "-fx-background-radius: 10; " +
                "-fx-scale-x: 1.01; " +
                "-fx-scale-y: 1.01; " +
                "-fx-effect: dropshadow(gaussian, rgba(16, 185, 129, 0.4), 12, 0, 0, 3);"
            )
        );
        loginButton.setOnMouseExited(e -> 
            loginButton.setStyle(
                "-fx-background-color: #10b981; " +
                "-fx-text-fill: white; " +
                "-fx-background-radius: 10; " +
                "-fx-effect: dropshadow(gaussian, rgba(16, 185, 129, 0.3), 10, 0, 0, 2);"
            )
        );
        loginButton.setOnMousePressed(e -> 
            loginButton.setStyle(
                "-fx-background-color: #047857; " +
                "-fx-text-fill: white; " +
                "-fx-background-radius: 10; " +
                "-fx-scale-x: 0.98; " +
                "-fx-scale-y: 0.98;"
            )
        );
        loginButton.setOnMouseReleased(e -> 
            loginButton.setStyle(
                "-fx-background-color: #10b981; " +
                "-fx-text-fill: white; " +
                "-fx-background-radius: 10; " +
                "-fx-effect: dropshadow(gaussian, rgba(16, 185, 129, 0.3), 10, 0, 0, 2);"
            )
        );

        // Acción del login
        loginButton.setOnAction(event -> handleLogin(emailField, passwordField, primaryStage));
        passwordField.setOnAction(e -> loginButton.fire());

        // ===== SEPARADOR CON "O" =====
        HBox separatorBox = new HBox(10);
        separatorBox.setAlignment(Pos.CENTER);
        Region line1 = new Region();
        Region line2 = new Region();
        HBox.setHgrow(line1, Priority.ALWAYS);
        HBox.setHgrow(line2, Priority.ALWAYS);
        line1.setStyle("-fx-background-color: #e5e7eb; -fx-pref-height: 1;");
        line2.setStyle("-fx-background-color: #e5e7eb; -fx-pref-height: 1;");
        Label orLabel = new Label("or");
        orLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        orLabel.setTextFill(Color.web("#9ca3af"));
        separatorBox.getChildren().addAll(line1, orLabel, line2);

        // ===== BOTÓN CREAR CUENTA =====
        Button createAccountButton = new Button("Create New Account");
        createAccountButton.setPrefHeight(45);
        createAccountButton.setMaxWidth(Double.MAX_VALUE);
        createAccountButton.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));
        createAccountButton.setCursor(Cursor.HAND);
        createAccountButton.setStyle(
            "-fx-background-color: white; " +
            "-fx-text-fill: #10b981; " +
            "-fx-border-color: #10b981; " +
            "-fx-border-width: 2; " +
            "-fx-border-radius: 10; " +
            "-fx-background-radius: 10;"
        );
        createAccountButton.setOnMouseEntered(e -> 
            createAccountButton.setStyle(
                "-fx-background-color: #ecfdf5; " +
                "-fx-text-fill: #059669; " +
                "-fx-border-color: #059669; " +
                "-fx-border-width: 2; " +
                "-fx-border-radius: 10; " +
                "-fx-background-radius: 10;"
            )
        );
        createAccountButton.setOnMouseExited(e -> 
            createAccountButton.setStyle(
                "-fx-background-color: white; " +
                "-fx-text-fill: #10b981; " +
                "-fx-border-color: #10b981; " +
                "-fx-border-width: 2; " +
                "-fx-border-radius: 10; " +
                "-fx-background-radius: 10;"
            )
        );
        createAccountButton.setOnAction(e -> {
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Create Account");
            info.setHeaderText(null);
            info.setContentText("Registration feature coming soon!\nPlease contact an administrator.");
            info.showAndWait();
        });

        // ===== ENSAMBLAR CARD =====
        loginCard.getChildren().addAll(
            titleBox,
            emailBox,
            passwordBox,
            loginButton,
            separatorBox,
            createAccountButton
        );

        // Centrar card
        StackPane centerContainer = new StackPane(loginCard);
        centerContainer.setStyle("-fx-background-color: #f8fafc;");
        VBox.setVgrow(centerContainer, Priority.ALWAYS);

        mainContainer.getChildren().addAll(titleBar, centerContainer);

        Scene scene = new Scene(mainContainer, 480, 680);
        primaryStage.setScene(scene);
        primaryStage.setTitle("CeluCenter - Login");
        primaryStage.show();

        emailField.requestFocus();
    }

    // ===== BARRA DE TÍTULO PERSONALIZADA =====
    private HBox createCustomTitleBar(Stage stage) {
        HBox titleBar = new HBox();
        titleBar.setPrefHeight(40);
        titleBar.setAlignment(Pos.CENTER_LEFT);
        titleBar.setPadding(new Insets(0, 10, 0, 15));
        titleBar.setStyle("-fx-background-color: linear-gradient(to right, #10b981, #059669);");

        // Hacer la barra arrastrable
        titleBar.setOnMousePressed(event -> {
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        });
        titleBar.setOnMouseDragged(event -> {
            stage.setX(event.getScreenX() - xOffset);
            stage.setY(event.getScreenY() - yOffset);
        });

        Label titleLabel = new Label("CeluCenter Login");
        titleLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 13));
        titleLabel.setTextFill(Color.WHITE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Botón minimizar
        Button minimizeBtn = createTitleButton("─");
        minimizeBtn.setOnAction(e -> stage.setIconified(true));

        // Botón cerrar
        Button closeBtn = createTitleButton("✕");
        closeBtn.setOnAction(e -> System.exit(0));

        titleBar.getChildren().addAll(titleLabel, spacer, minimizeBtn, closeBtn);
        return titleBar;
    }

    private Button createTitleButton(String text) {
        Button btn = new Button(text);
        btn.setPrefSize(35, 30);
        btn.setFont(Font.font("System", FontWeight.NORMAL, 14));
        btn.setCursor(Cursor.HAND);
        btn.setStyle(
            "-fx-background-color: transparent; " +
            "-fx-text-fill: white; " +
            "-fx-background-radius: 5;"
        );
        btn.setOnMouseEntered(e -> 
            btn.setStyle(
                "-fx-background-color: rgba(255,255,255,0.2); " +
                "-fx-text-fill: white; " +
                "-fx-background-radius: 5;"
            )
        );
        btn.setOnMouseExited(e -> 
            btn.setStyle(
                "-fx-background-color: transparent; " +
                "-fx-text-fill: white; " +
                "-fx-background-radius: 5;"
            )
        );
        return btn;
    }

    private void handleLogin(TextField emailField, PasswordField passwordField, Stage stage) {
    String usuario = emailField.getText().trim();
    String contraseña = passwordField.getText().trim();

    if (usuario.isEmpty() || contraseña.isEmpty()) {
        showError("Please enter both email and password");
        return;
    }

    // --- OPCIONAL PERO RECOMENDADO: Feedback Visual ---
    // Aquí podrías deshabilitar el botón de login y mostrar un círculo de carga
    // para que el usuario sepa que la app está trabajando.
    // loginButton.setDisable(true);

    Task<Boolean> loginTask = new Task<>() {
        @Override
        protected Boolean call() throws Exception {
            // ESTO SE EJECUTA EN UN HILO SECUNDARIO (NO BLOQUEA LA UI)
            // La llamada a la base de datos se hace aquí, de forma segura
            UsuarioDAO usuarioDAO = new UsuarioDAO();
            return usuarioDAO.validarUsuario(usuario, contraseña);
        }
    };

    loginTask.setOnSucceeded(event -> {
        // ESTO SE EJECUTA DE VUELTA EN EL HILO DE LA UI CUANDO LA TAREA TERMINA
        boolean validado = loginTask.getValue();

        if (validado) {
            // La UI se actualiza de forma segura aquí, después de la validación
            MainView mainView = new MainView();
            VBox home = mainView.crearHome(usuario, stage);
            Scene scene = new Scene(home, 1000, 650);
            stage.setScene(scene);
            stage.centerOnScreen(); // Es una buena práctica centrar la nueva ventana
            stage.setTitle("CeluCenter - Home");
        } else {
            showError("Invalid email or password");
            passwordField.clear();
            emailField.requestFocus();
        }

        // --- OPCIONAL: Reactiva el botón de login ---
        // loginButton.setDisable(false);
    });

    loginTask.setOnFailed(event -> {
        // Si ocurre un error inesperado en la base de datos (ej. sin conexión)
        showError("An unexpected error occurred. Please try again.");
        // --- OPCIONAL: Reactiva el botón de login ---
        // loginButton.setDisable(false);
    });

    // Inicia el hilo secundario para que ejecute la tarea de login
    new Thread(loginTask).start();
}

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Login Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}