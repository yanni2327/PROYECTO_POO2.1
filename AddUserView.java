package com.miapp.operaciones;

import com.miapp.datos.User;
import com.miapp.vista.InventoryView;
import com.miapp.vista.MainView;
import com.miapp.vista.TransactionsView;
import com.miapp.vista.UsersView;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image; 
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class AddUserView {

    // --- CAMPOS DE CLASE ---
    private UsuarioDAO usuarioDAO; // Para interactuar con la BD
    private Runnable onUserAddedCallback; // Para refrescar UsersView

    // Campos del formulario
    private TextField firstNameField;
    private TextField lastNameField;
    private TextField idField; // Identificación
    private TextField emailField;
    private PasswordField passwordField;
    private PasswordField confirmPasswordField;
    private TextField phoneField;
    private ToggleGroup typeGroup;

    private Stage currentStage;
    private String currentUserLoggedIn; // El usuario que está realizando la acción
    // --- FIN CAMPOS DE CLASE ---

    // Modificar mostrarVista para aceptar el callback
    public void mostrarVista(Stage primaryStage, String usuarioLogueado, Runnable callback) {
        System.out.println("----> [AddUserView] Dentro de mostrarVista.");
        this.usuarioDAO = new UsuarioDAO();
        this.onUserAddedCallback = callback;
        this.currentStage = primaryStage;
        this.currentUserLoggedIn = usuarioLogueado; // Guardar el usuario que está logueado

        VBox addUserLayout = new VBox();
        addUserLayout.setStyle("-fx-background-color: #e9f4f8;");
        addUserLayout.setAlignment(Pos.TOP_LEFT);
        // addUserLayout.setPadding(new Insets(0)); // Tu padding original

        Rectangle topBar = new Rectangle(0, 50); // Tu topBar original
        topBar.setFill(Color.web("#73d16b"));
        topBar.widthProperty().bind(addUserLayout.widthProperty());

        VBox sidebar = crearSidebar(primaryStage, usuarioLogueado); // Pasar usuarioLogueado
        sidebar.setMinWidth(160); // Consistente con otras vistas
        sidebar.setMaxWidth(160);

        VBox mainContentArea = new VBox(20);
        mainContentArea.setPadding(new Insets(20, 30, 20, 30));
        HBox.setHgrow(mainContentArea, Priority.ALWAYS);

        VBox whiteFormContainer = new VBox(20);
        whiteFormContainer.setStyle(
                "-fx-background-color: white; " +
                "-fx-border-color: lightgray; " +
                "-fx-border-radius: 10; " +
                "-fx-border-width: 1;"
        );
        whiteFormContainer.setPadding(new Insets(20));
        whiteFormContainer.setAlignment(Pos.TOP_CENTER); // Centrar el contenido del form
        // whiteFormContainer.setMaxWidth(500); // Opcional: restringir ancho

        Label formTitle = new Label("Add User");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        formTitle.setTextFill(Color.web("#333f4a"));
        // formTitle.setAlignment(Pos.CENTER); // El VBox padre lo centra

        Separator separatorUnderTitle = new Separator();
        separatorUnderTitle.setMaxWidth(250);

        // --- INICIO: Campos del formulario ---
        // Asignar a los campos de clase
        firstNameField = new TextField(); firstNameField.setPromptText("First Name");
        lastNameField = new TextField(); lastNameField.setPromptText("Last Name");
        idField = new TextField(); idField.setPromptText("ID (e.g., Cédula)");
        emailField = new TextField(); emailField.setPromptText("Email");
        passwordField = new PasswordField(); passwordField.setPromptText("Password");
        confirmPasswordField = new PasswordField(); confirmPasswordField.setPromptText("Confirm Password");
        phoneField = new TextField(); phoneField.setPromptText("Phone number");

        // Aplicar estilos a todos los campos de forma consistente
        applyTextFieldStyles(firstNameField, lastNameField, idField, emailField, passwordField, confirmPasswordField, phoneField);

        VBox typeBox = new VBox(5);
        Label typeLabel = new Label("Type"); typeLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        RadioButton rbManager = new RadioButton("Manager"); rbManager.setUserData("Manager");
        RadioButton rbEmployee = new RadioButton("Employee"); rbEmployee.setUserData("Employee");
        typeGroup = new ToggleGroup(); // Asignar a campo de clase
        rbManager.setToggleGroup(typeGroup); rbEmployee.setToggleGroup(typeGroup);
        rbManager.setSelected(true); // Opción por defecto
        HBox typeRadioButtons = new HBox(15, rbManager, rbEmployee);
        typeBox.getChildren().addAll(typeLabel, typeRadioButtons);
        // typeBox.setAlignment(Pos.TOP_LEFT); // El GridPane lo maneja

        Button registerButton = new Button("Register");
        registerButton.setStyle("-fx-background-color: #73d16b; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 8 25 8 25; -fx-border-radius: 5; -fx-background-radius: 5;");
        // registerButton.setAlignment(Pos.CENTER); // El HBox/VBox contenedor lo maneja

        // Usar un GridPane para el formulario para mejor alineación
        GridPane formGrid = new GridPane();
        formGrid.setHgap(10); formGrid.setVgap(10); formGrid.setAlignment(Pos.CENTER);
        // formGrid.setGridLinesVisible(true); // Descomentar para depurar layout

        formGrid.add(new Label("First Name:"), 0, 0); formGrid.add(firstNameField, 1, 0);
        formGrid.add(new Label("Last Name:"), 0, 1); formGrid.add(lastNameField, 1, 1);
        formGrid.add(new Label("ID:"), 0, 2); formGrid.add(idField, 1, 2);
        formGrid.add(new Label("Email:"), 0, 3); formGrid.add(emailField, 1, 3);
        formGrid.add(new Label("Password:"), 0, 4); formGrid.add(passwordField, 1, 4);
        formGrid.add(new Label("Confirm Pass:"), 0, 5); formGrid.add(confirmPasswordField, 1, 5);
        formGrid.add(new Label("Phone:"), 0, 6); formGrid.add(phoneField, 1, 6);
        formGrid.add(typeBox, 0, 7, 2, 1); // Span 2 columnas para typeBox
        GridPane.setHalignment(typeBox, javafx.geometry.HPos.LEFT); // Alinear typeBox a la izquierda

        HBox registerButtonContainer = new HBox(registerButton);
        registerButtonContainer.setAlignment(Pos.CENTER);
        registerButtonContainer.setPadding(new Insets(15,0,0,0)); // Espacio arriba del botón
        formGrid.add(registerButtonContainer, 0, 8, 2, 1); // Span 2 columnas

        // --- FIN: Campos del formulario ---

        // Conectar el botón "Register" a la lógica
        registerButton.setOnAction(event -> handleRegisterUser());


        whiteFormContainer.getChildren().addAll(formTitle, separatorUnderTitle, formGrid);
        mainContentArea.getChildren().add(whiteFormContainer);
        // mainContentArea.setAlignment(Pos.TOP_CENTER); // El VBox ya lo centra si solo tiene un hijo grande

        HBox contentBox = new HBox(sidebar, mainContentArea); // sidebar a la izquierda
        HBox.setHgrow(mainContentArea, Priority.ALWAYS);
        VBox.setVgrow(contentBox, Priority.ALWAYS);

        VBox mainContainer = new VBox(topBar, contentBox);
        VBox.setVgrow(mainContainer, Priority.ALWAYS);

        addUserLayout.getChildren().add(mainContainer);

        double sceneWidth = (this.currentStage.getScene() != null && this.currentStage.getScene().getWidth() > 0) ? this.currentStage.getScene().getWidth() : 800;
        double sceneHeight = (this.currentStage.getScene() != null && this.currentStage.getScene().getHeight() > 0) ? this.currentStage.getScene().getHeight() : 600;
        Scene scene = new Scene(addUserLayout, sceneWidth, sceneHeight);

        this.currentStage.setScene(scene);
        this.currentStage.setTitle("Add New User");
        this.currentStage.show();
        System.out.println("----> Fin de AddUserView.mostrarVista.");
    }

    private void applyTextFieldStyles(TextField... fields) {
        for (TextField field : fields) {
            field.setStyle("-fx-control-inner-background: #f2f2f2; -fx-background-radius: 5; -fx-border-radius: 5; -fx-font-size: 14px; -fx-border-color: #ced4da;");
            field.setPrefHeight(35); // Altura estándar
            // field.setMaxWidth(Double.MAX_VALUE); // Ya no es necesario si está en GridPane
        }
    }


    private void handleRegisterUser() {
        String fName = firstNameField.getText().trim();
        String lName = lastNameField.getText().trim();
        String idNum = idField.getText().trim();
        String email = emailField.getText().trim();
        String pass = passwordField.getText(); // No trim passwords
        String confirmPass = confirmPasswordField.getText();
        String phone = phoneField.getText().trim();

        RadioButton selectedTypeRadio = (RadioButton) typeGroup.getSelectedToggle();
        String userType = selectedTypeRadio != null ? selectedTypeRadio.getUserData().toString() : "Employee"; // Default

        // Validaciones
        if (fName.isEmpty() || lName.isEmpty() || idNum.isEmpty() || email.isEmpty() || pass.isEmpty() || phone.isEmpty()) {
            mostrarAlerta("Campos Vacíos", "Todos los campos son obligatorios.", AlertType.WARNING);
            return;
        }
        if (!pass.equals(confirmPass)) {
            mostrarAlerta("Error de Contraseña", "Las contraseñas no coinciden.", AlertType.ERROR);
            return;
        }
        // Validación de email simple (puedes usar regex más complejo)
        if (!email.contains("@") || !email.contains(".")) {
            mostrarAlerta("Email Inválido", "Por favor, ingrese un email válido.", AlertType.WARNING);
            return;
        }

        // Crear objeto User
        User newUser = new User(fName, lName, idNum, email, pass, phone, userType);

        // Registrar usando DAO
        boolean success = usuarioDAO.registrarUsuario(newUser);

        if (success) {
            mostrarAlerta("Registro Exitoso", "Usuario '" + fName + " " + lName + "' registrado con ID: " + newUser.getIdUsuario(), AlertType.INFORMATION);
            clearFormFields();
            if (onUserAddedCallback != null) {
                onUserAddedCallback.run(); // Refrescar la tabla en UsersView
            }
            // Opcional: Navegar de vuelta a UsersView
            // UsersView usersView = new UsersView();
            // usersView.mostrarVista(this.currentStage, this.currentUserLoggedIn);
        } else {
            mostrarAlerta("Error de Registro", "No se pudo registrar el usuario. El email o ID podrían ya existir, o hubo un error en la base de datos.", AlertType.ERROR);
        }
    }
    
    private void clearFormFields(){
        firstNameField.clear();
        lastNameField.clear();
        idField.clear();
        emailField.clear();
        passwordField.clear();
        confirmPasswordField.clear();
        phoneField.clear();
        if (!typeGroup.getToggles().isEmpty()) {
             ((RadioButton)typeGroup.getToggles().get(0)).setSelected(true);
        }
    }

    private void mostrarAlerta(String titulo, String mensaje, AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    // Métodos del Sidebar (tu código original)
    private VBox crearSidebar(Stage primaryStage, String usuario) {
        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(10, 0, 10, 0)); // Usando tu padding original
        sidebar.setStyle("-fx-background-color: white;");
        sidebar.setMinWidth(130); // Tu minWidth original
        sidebar.setMaxHeight(Double.MAX_VALUE);

        ImageView homeIcon = new ImageView(loadImageSafe("/images/logo1.png"));
        ImageView inventoryIcon = new ImageView(loadImageSafe("/images/logo2.png"));
        ImageView usersIcon = new ImageView(loadImageSafe("/images/logo3.png"));
        ImageView transactionsIcon = new ImageView(loadImageSafe("/images/logo4.png"));

        // Asegurar que los iconos se carguen bien antes de usarlos
        if (homeIcon != null) homeIcon.setFitWidth(20); if (homeIcon != null) homeIcon.setFitHeight(20);
        if (inventoryIcon != null) inventoryIcon.setFitWidth(20); if (inventoryIcon != null) inventoryIcon.setFitHeight(20);
        if (usersIcon != null) usersIcon.setFitWidth(20); if (usersIcon != null) usersIcon.setFitHeight(20);
        if (transactionsIcon != null) transactionsIcon.setFitWidth(20); if (transactionsIcon != null) transactionsIcon.setFitHeight(20);


        Button homeButton = new Button("Home", homeIcon);
        Button inventoryButton = new Button("Inventory", inventoryIcon);
        Button usersButton = new Button("Users", usersIcon);
        Button transactionsButton = new Button("Transactions", transactionsIcon);

        // ... (estilos y acciones de botones del sidebar como los tenías)
        Button[] sidebarButtons = {homeButton, inventoryButton, usersButton, transactionsButton};
        for (Button btn : sidebarButtons) {
            btn.setPrefWidth(130);
            btn.setStyle("-fx-background-color: transparent; -fx-text-fill: black; -fx-alignment: top-left;");
            // Podrías añadir efectos hover si lo deseas, similar a createSidebarButton
        }
        
        homeButton.setOnAction(event -> {
            MainView mainView = new MainView(); mainView.crearHome(this.currentUserLoggedIn, this.currentStage); // Usar campos de clase
            // ... (lógica de cambio de escena)
        });
        inventoryButton.setOnAction(event -> {
            InventoryView inventoryView = new InventoryView(); inventoryView.mostrarVista(this.currentStage, this.currentUserLoggedIn);
        });
        usersButton.setOnAction(event -> { // Ir a UsersView, no AddUserView
            UsersView usersViewInstance = new UsersView(); usersViewInstance.mostrarVista(this.currentStage, this.currentUserLoggedIn);
        });
        transactionsButton.setOnAction(event -> {
            TransactionsView transactionsView = new TransactionsView(); transactionsView.mostrarVista(this.currentStage, this.currentUserLoggedIn);
        });

        sidebar.getChildren().addAll(homeButton, inventoryButton, usersButton, transactionsButton);
        return sidebar;
    }

     private Image loadImageSafe(String path) {
        try {
            Image img = new Image(getClass().getResourceAsStream(path));
            if (img != null && img.isError()) { // Verificar si img no es null antes de isError()
                System.err.println("Error al cargar imagen (isError=true): " + path + " - " + (img.getException() != null ? img.getException().getMessage() : "Unknown image error"));
                return null;
            }
            return img; // Puede ser null si getResourceAsStream devuelve null
        } catch (Exception e) {
            System.err.println("Excepción al cargar imagen desde AddUserView: " + path + " - " + e.getMessage());
            return null;
        }
    }
    // createSidebarButton no estaba en tu código, así que lo he omitido.
    // Si lo usabas, asegúrate de tenerlo. El crearSidebar actual usa la creación directa de botones.
}