package com.miapp.vista;

import com.miapp.datos.User;
import com.miapp.operaciones.EditProfileView;
import com.miapp.operaciones.UsuarioDAO;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class MainView {

    // --- Atributos de la clase ---
    private UsuarioDAO usuarioDAO;
    private double xOffset = 0;
    private double yOffset = 0;
    private boolean isMaximized = false;

    /**
     * Método principal que construye toda la vista "Home".
     * Ahora incluye una barra de título funcional en la parte superior.
     */
    public VBox crearHome(String usuario, Stage primaryStage) {
        this.usuarioDAO = new UsuarioDAO();
        User usuarioActual = usuarioDAO.obtenerUsuarioPorEmail(usuario);

        // Datos por defecto si el usuario no se encuentra
        String nombreDisplay = "Usuario no encontrado";
        String emailDisplay = "error@example.com";
        String tipoDisplay = "N/A";

        if (usuarioActual != null) {
            nombreDisplay = usuarioActual.getFirstName() + " " + usuarioActual.getLastName();
            emailDisplay = usuarioActual.getEmail();
            tipoDisplay = usuarioActual.getUserType();
        }

        // 1. Barra de Título Personalizada
        HBox titleBar = createCustomTitleBar(primaryStage, "CeluCenter - Home");

        // 2. Contenido Principal de la Aplicación
        VBox sidebar = crearSidebar(primaryStage, usuario);
        VBox profileLayout = createProfileLayout(primaryStage, usuario, nombreDisplay, emailDisplay, tipoDisplay);
        
        HBox mainContent = new HBox(sidebar, profileLayout);
        HBox.setHgrow(profileLayout, Priority.ALWAYS); // El perfil ocupa el espacio restante

        // 3. Layout Final
        // Un VBox que contiene la barra de título y debajo el contenido principal
        VBox finalLayout = new VBox(titleBar, mainContent);
        VBox.setVgrow(mainContent, Priority.ALWAYS); // El contenido se estira verticalmente
        finalLayout.setStyle("-fx-background-color: #e9f4f8;");

        return finalLayout;
    }

    /**
     * Crea el panel de perfil del usuario.
     */
    private VBox createProfileLayout(Stage primaryStage, String usuario, String nombreDisplay, String emailDisplay, String tipoDisplay) {
        Label profileTitle = new Label("Profile");
        profileTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        profileTitle.setTextFill(Color.web("#3f4a59"));

        Circle profileImageClip = new Circle(50);
        profileImageClip.setFill(Color.web("#d2d6d1"));

        Label mainTypeLabel = new Label(nombreDisplay);
        mainTypeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        mainTypeLabel.setTextFill(Color.web("#3f4a59"));

        Label emailLabel = new Label(emailDisplay);
        emailLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
        emailLabel.setTextFill(Color.web("#3f4a59"));

        Label typeLabel = new Label(tipoDisplay);
        typeLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
        typeLabel.setTextFill(Color.web("#3f4a59"));

        Button editButton = new Button("Edit");
        editButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #73d16b; -fx-font-weight: bold; -fx-border-color: #73d16b; -fx-border-width: 2px; -fx-padding: 2px 6px;");
        editButton.setCursor(Cursor.HAND);
        
        editButton.setOnAction(event -> {
            User userToEdit = usuarioDAO.obtenerUsuarioPorEmail(usuario);
            if (userToEdit != null) {
                EditProfileView editProfileView = new EditProfileView();
                editProfileView.mostrarVista(primaryStage, usuario, userToEdit, () -> {
                    // Callback para refrescar la vista
                    VBox updatedHomePane = crearHome(usuario, primaryStage);
                    Scene currentScene = primaryStage.getScene();
                    primaryStage.setScene(new Scene(updatedHomePane, currentScene.getWidth(), currentScene.getHeight()));
                });
            } else {
                new Alert(AlertType.ERROR, "No se pudieron cargar los datos del usuario para editar.").showAndWait();
            }
        });

        HBox emailAndEditBox = new HBox(50, emailLabel, editButton);
        emailAndEditBox.setAlignment(Pos.CENTER_LEFT);

        VBox userInfoBox = new VBox(5, mainTypeLabel, emailAndEditBox, typeLabel);
        HBox profileInfo = new HBox(15, profileImageClip, userInfoBox);
        profileInfo.setAlignment(Pos.CENTER_LEFT);

        VBox profileLayout = new VBox(20, profileTitle, profileInfo);
        profileLayout.setAlignment(Pos.TOP_LEFT);
        profileLayout.setPadding(new Insets(30, 20, 20, 20));

        return profileLayout;
    }

    /**
     * Crea la barra de menú lateral con botones de navegación.
     */
    private VBox crearSidebar(Stage primaryStage, String usuario) {
        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(10, 0, 10, 0));
        sidebar.setStyle("-fx-background-color: white;");
        sidebar.setMinWidth(160);
        sidebar.setMaxWidth(160);
        VBox.setVgrow(sidebar, Priority.ALWAYS); // Para que ocupe toda la altura

        // Creación de botones
        Button homeButton = createSidebarButton("Home", "/images/logo1.png");
        Button inventoryButton = createSidebarButton("Inventory", "/images/logo2.png");
        Button usersButton = createSidebarButton("Users", "/images/logo3.png");
        Button transactionsButton = createSidebarButton("Transactions", "/images/logo4.png");

        // --- Acciones de navegación ---
        homeButton.setOnAction(event -> {
            VBox homePane = crearHome(usuario, primaryStage);
            primaryStage.getScene().setRoot(homePane);
        });

        inventoryButton.setOnAction(event -> {
            new InventoryView().mostrarVista(primaryStage, usuario);
        });

        usersButton.setOnAction(event -> {
            new UsersView().mostrarVista(primaryStage, usuario);
        });

        transactionsButton.setOnAction(event -> {
            new TransactionsView().mostrarVista(primaryStage, usuario);
        });

        sidebar.getChildren().addAll(homeButton, inventoryButton, usersButton, transactionsButton);
        return sidebar;
    }
    
    /**
     * Helper para crear un botón del sidebar.
     */
    private Button createSidebarButton(String text, String imagePath) {
        ImageView icon = new ImageView();
        try {
            icon.setImage(new Image(getClass().getResourceAsStream(imagePath)));
        } catch (Exception e) {
            System.err.println("Error cargando ícono: " + imagePath);
        }
        icon.setFitWidth(20);
        icon.setFitHeight(20);

        Button button = new Button(text, icon);
        button.setPrefWidth(160);
        button.setStyle("-fx-background-color: transparent; -fx-text-fill: black; -fx-alignment: center-left; -fx-padding: 5 10;");
        button.setCursor(Cursor.HAND);
        
        button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: #f0f0f0; -fx-text-fill: black; -fx-alignment: center-left; -fx-padding: 5 10;"));
        button.setOnMouseExited(e -> button.setStyle("-fx-background-color: transparent; -fx-text-fill: black; -fx-alignment: center-left; -fx-padding: 5 10;"));

        return button;
    }

    /**
     * Crea la barra de título personalizada con botones de minimizar, maximizar y cerrar.
     */
    private HBox createCustomTitleBar(Stage stage, String title) {
        HBox titleBar = new HBox();
        titleBar.setPrefHeight(40);
        titleBar.setAlignment(Pos.CENTER_LEFT);
        titleBar.setPadding(new Insets(0, 10, 0, 15));
        titleBar.setStyle("-fx-background-color: linear-gradient(to right, #10b981, #059669);");

        // Funcionalidad para arrastrar la ventana
        titleBar.setOnMousePressed(event -> {
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        });
        titleBar.setOnMouseDragged(event -> {
            if (!isMaximized) {
                stage.setX(event.getScreenX() - xOffset);
                stage.setY(event.getScreenY() - yOffset);
            }
        });

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));
        titleLabel.setTextFill(Color.WHITE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button minimizeBtn = createTitleButton("─");
        minimizeBtn.setOnAction(e -> stage.setIconified(true));

        Button maximizeBtn = createTitleButton("□");
        maximizeBtn.setOnAction(e -> {
            isMaximized = !isMaximized;
            stage.setMaximized(isMaximized);
        });

        Button closeBtn = createTitleButton("✕");
        closeBtn.setOnAction(e -> System.exit(0));

        titleBar.getChildren().addAll(titleLabel, spacer, minimizeBtn, maximizeBtn, closeBtn);
        return titleBar;
    }

    /**
     * Helper para crear y estilizar los botones de la barra de título.
     */
    private Button createTitleButton(String text) {
        Button btn = new Button(text);
        btn.setPrefSize(40, 30);
        btn.setFont(Font.font("System", FontWeight.NORMAL, 16));
        btn.setCursor(Cursor.HAND);
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-background-radius: 5;");
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: rgba(255,255,255,0.2); -fx-text-fill: white; -fx-background-radius: 5;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-background-radius: 5;"));
        return btn;
    }
}
