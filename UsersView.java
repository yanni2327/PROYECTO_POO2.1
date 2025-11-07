package com.miapp.vista;

import java.util.Optional;

import com.miapp.datos.User;
import com.miapp.operaciones.AddUserView;
import com.miapp.operaciones.UsuarioDAO;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class UsersView {

    private TableView<User> usersTable;
    private UsuarioDAO usuarioDAO;
    private ObservableList<User> masterUserList;
    private Stage currentStage;
    private String currentUserLoggedIn;
    
    // Atributos para la barra de título personalizada
    private double xOffset = 0;
    private double yOffset = 0;
    private boolean isMaximized = false;

    public void mostrarVista(Stage primaryStage, String usuario) {
        this.currentStage = primaryStage;
        this.currentUserLoggedIn = usuario;
        this.usuarioDAO = new UsuarioDAO();

        // 1. Barra de Título Personalizada
        HBox titleBar = createCustomTitleBar(primaryStage, "CeluCenter - Users");

        // 2. Contenido Principal
        VBox sidebar = crearSidebar(primaryStage, usuario);
        VBox usersContent = createUsersContent();
        
        HBox mainContent = new HBox(sidebar, usersContent);
        HBox.setHgrow(usersContent, Priority.ALWAYS);

        // 3. Layout Final
        VBox finalLayout = new VBox(titleBar, mainContent);
        VBox.setVgrow(mainContent, Priority.ALWAYS);

        // Configuración y muestra de la escena
        double sceneWidth = (primaryStage.getScene() != null) ? primaryStage.getScene().getWidth() : 1000;
        double sceneHeight = (primaryStage.getScene() != null) ? primaryStage.getScene().getHeight() : 650;
        
        Scene scene = new Scene(finalLayout, sceneWidth, sceneHeight);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Users"); // Título de respaldo para la barra de tareas
    }

    private VBox createUsersContent() {
        // Título de la sección
        Label usersTitle = new Label("Users");
        usersTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        usersTitle.setTextFill(Color.web("#333f4a"));

        // Configuración de la tabla
        setupUsersTable();
        refreshUsersTable(); // Cargar los datos iniciales

        // Botón "+ New User"
        Button newUserButton = new Button("+ New User");
        newUserButton.setStyle("-fx-background-color: #73d16b; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;");
        newUserButton.setCursor(Cursor.HAND);
        newUserButton.setOnAction(event -> {
            AddUserView addUserView = new AddUserView();
            addUserView.mostrarVista(this.currentStage, this.currentUserLoggedIn, this::refreshUsersTable);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox buttonBox = new HBox(spacer, newUserButton);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));

        // Contenedor principal de la tabla y el botón
        VBox usersContainer = new VBox(10, usersTable, buttonBox);
        usersContainer.setStyle("-fx-background-color: white; -fx-border-color: #d0d0d0; -fx-border-width: 1; -fx-border-radius: 8; -fx-padding: 20;");
        VBox.setVgrow(usersContainer, Priority.ALWAYS);

        // Layout final del área de contenido
        VBox mainContentArea = new VBox(15, usersTitle, usersContainer);
        mainContentArea.setPadding(new Insets(20, 30, 20, 30));
        mainContentArea.setStyle("-fx-background-color: #e9f4f8;");
        
        return mainContentArea;
    }

    private void setupUsersTable() {
        usersTable = new TableView<>();
        VBox.setVgrow(usersTable, Priority.ALWAYS);

        // Columnas de datos
        TableColumn<User, String> nameColumn = new TableColumn<>("Full Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        nameColumn.setPrefWidth(200);

        TableColumn<User, String> idNumberColumn = new TableColumn<>("ID Number");
        idNumberColumn.setCellValueFactory(new PropertyValueFactory<>("identificacion"));
        idNumberColumn.setPrefWidth(120);
        
        TableColumn<User, String> emailColumn = new TableColumn<>("Email");
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailColumn.setPrefWidth(250);

        TableColumn<User, String> phoneColumn = new TableColumn<>("Phone");
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
        phoneColumn.setPrefWidth(120);

        TableColumn<User, String> userTypeColumn = new TableColumn<>("Type");
        userTypeColumn.setCellValueFactory(new PropertyValueFactory<>("userType"));
        userTypeColumn.setPrefWidth(100);

        // Columna de acción para eliminar
        TableColumn<User, Void> deleteColumn = createDeleteColumn();

        usersTable.getColumns().setAll(nameColumn, idNumberColumn, emailColumn, phoneColumn, userTypeColumn, deleteColumn);
    }
    
    private TableColumn<User, Void> createDeleteColumn() {
        TableColumn<User, Void> deleteColumn = new TableColumn<>("Actions");
        deleteColumn.setPrefWidth(80);
        deleteColumn.setCellFactory(param -> new TableCell<User, Void>() {
            private final Button deleteButton = new Button();
            {
                try {
                    ImageView deleteIcon = new ImageView(new Image(getClass().getResourceAsStream("/images/logo_papelera.png")));
                    deleteIcon.setFitWidth(16);
                    deleteIcon.setFitHeight(16);
                    deleteButton.setGraphic(deleteIcon);
                    deleteButton.setStyle("-fx-background-color: transparent;");
                    deleteButton.setCursor(Cursor.HAND);
                    deleteButton.setOnAction(event -> {
                        User userToDelete = getTableView().getItems().get(getIndex());
                        handleDeleteAction(userToDelete);
                    });
                } catch (Exception e) {
                    deleteButton.setText("Del"); // Fallback
                }
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(deleteButton);
                    setAlignment(Pos.CENTER);
                }
            }
        });
        return deleteColumn;
    }

    private void handleDeleteAction(User userToDelete) {
        if (userToDelete == null) return;

        Alert confirmDialog = new Alert(AlertType.CONFIRMATION);
        confirmDialog.setTitle("Confirmar Eliminación");
        confirmDialog.setHeaderText("Eliminar Usuario: " + userToDelete.getFullName());
        confirmDialog.setContentText("¿Estás seguro de que quieres eliminar a este usuario de forma permanente?");
        
        Optional<ButtonType> result = confirmDialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean deleted = usuarioDAO.eliminarUsuario(userToDelete.getIdUsuario());
            if (deleted) {
                mostrarAlerta("Usuario Eliminado", "El usuario '" + userToDelete.getFullName() + "' ha sido eliminado.", AlertType.INFORMATION);
                refreshUsersTable();
            } else {
                mostrarAlerta("Error", "No se pudo eliminar el usuario.", AlertType.ERROR);
            }
        }
    }

    private void refreshUsersTable() {
        if (usuarioDAO != null) {
            masterUserList = usuarioDAO.obtenerTodosLosUsuarios();
            usersTable.setItems(masterUserList);
        } else {
            usersTable.setItems(FXCollections.observableArrayList());
        }
    }
    
    private void mostrarAlerta(String titulo, String mensaje, AlertType tipoAlerta) {
        Alert alert = new Alert(tipoAlerta);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    // --- MÉTODOS DE AYUDA PARA LA BARRA DE TÍTULO Y SIDEBAR (Idénticos a InventoryView) ---

    private HBox createCustomTitleBar(Stage stage, String title) {
        HBox titleBar = new HBox();
        titleBar.setPrefHeight(40);
        titleBar.setAlignment(Pos.CENTER_LEFT);
        titleBar.setPadding(new Insets(0, 10, 0, 15));
        titleBar.setStyle("-fx-background-color: linear-gradient(to right, #10b981, #059669);");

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
    
    private VBox crearSidebar(Stage primaryStage, String usuario) {
    VBox sidebar = new VBox(15);
    sidebar.setPadding(new Insets(20, 0, 20, 0));
    sidebar.setStyle("-fx-background-color: white; -fx-border-color: #d0d0d0; -fx-border-width: 0 1 0 0;");
    sidebar.setMinWidth(160); 
    sidebar.setMaxWidth(160); 
    sidebar.setAlignment(Pos.TOP_CENTER);

    // --- ACCIÓN DEL BOTÓN HOME CORREGIDA ---
    Button homeButton = createSidebarButton("Home", "/images/logo1.png", () -> {
        MainView mainView = new MainView();
        // 1. Llama al método correcto 'crearHome' para obtener el VBox.
        VBox homePane = mainView.crearHome(this.currentUserLoggedIn, primaryStage);
        // 2. Establece ese VBox como el nuevo contenido de la escena actual.
        primaryStage.getScene().setRoot(homePane);
        primaryStage.setTitle("Home - Profile"); // Actualiza el título de la ventana.
    });

    Button inventoryButton = createSidebarButton("Inventory", "/images/logo2.png", () -> {
        new InventoryView().mostrarVista(primaryStage, this.currentUserLoggedIn);
    });
    
    Button usersButton = createSidebarButton("Users", "/images/logo3.png", () -> {
        refreshUsersTable(); // Correcto: solo refresca la vista actual.
    });
    
    Button transactionsButton = createSidebarButton("Transactions", "/images/logo4.png", () -> {
        new TransactionsView().mostrarVista(primaryStage, this.currentUserLoggedIn);
    });

    sidebar.getChildren().addAll(homeButton, inventoryButton, usersButton, transactionsButton);
    return sidebar;
}


    private Button createSidebarButton(String text, String imagePath, Runnable action) {
        ImageView icon = new ImageView();
        try {
            icon.setImage(new Image(getClass().getResourceAsStream(imagePath)));
            icon.setFitWidth(20);
            icon.setFitHeight(20);
        } catch (Exception e) {
            System.err.println("Error cargando ícono del sidebar: " + imagePath);
        }

        Button button = new Button(text, icon);
        button.setPrefWidth(140);
        button.setPrefHeight(40);
        String normalStyle = "-fx-background-color: transparent; -fx-text-fill: #333; -fx-alignment: center-left; -fx-padding: 0 0 0 20; -fx-font-size: 14px;";
        button.setStyle(normalStyle);
        button.setOnMouseEntered(e -> button.setStyle(normalStyle + "-fx-background-color: #f0f0f0;"));
        button.setOnMouseExited(e -> button.setStyle(normalStyle));
        button.setOnAction(event -> action.run());
        return button;
    }
}
