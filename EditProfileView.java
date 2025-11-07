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

// Asegúrate de que estas clases existan y sean accesibles si las usas en crearSidebar
// import com.miapp.MainView;
// import com.miapp.InventoryView;
// import com.miapp.UsersView;
// import com.miapp.TransactionsView;


public class EditProfileView {

    private UsuarioDAO usuarioDAO;
    private Runnable onProfileUpdatedCallback;
    private User usuarioAEditar; // El usuario cuyos datos se están editando

    // Campos del formulario
    private TextField firstNameField;
    private TextField lastNameField;
    private TextField idField; // Identificación
    private TextField emailField;
    private PasswordField newPasswordField; // Para la nueva contraseña
    private PasswordField confirmNewPasswordField; // Para confirmar la nueva contraseña
    private TextField phoneField;
    private ToggleGroup typeGroup; // Si el tipo de usuario se puede editar

    private Stage currentStage;
    private String currentUserLoggedInEmail; // Email del usuario logueado (para referencia)

    public void mostrarVista(Stage primaryStage, String loggedInUserEmail, User userToEdit, Runnable callback) {
        System.out.println("----> [EditProfileView] Mostrando vista para editar perfil de: " + userToEdit.getEmail());
        this.usuarioDAO = new UsuarioDAO();
        this.onProfileUpdatedCallback = callback;
        this.usuarioAEditar = userToEdit; // Guardar el usuario original
        this.currentStage = primaryStage;
        this.currentUserLoggedInEmail = loggedInUserEmail;

        VBox editProfileLayout = new VBox();
        editProfileLayout.setStyle("-fx-background-color: #e9f4f8;");
        editProfileLayout.setAlignment(Pos.TOP_LEFT);

        Rectangle topBar = new Rectangle(0, 50);
        topBar.setFill(Color.web("#73d16b"));
        topBar.widthProperty().bind(editProfileLayout.widthProperty());

        VBox sidebar = crearSidebar(this.currentStage, this.currentUserLoggedInEmail); 
        sidebar.setMinWidth(160);
        sidebar.setMaxWidth(160);

        VBox formContentContainer = new VBox(20);
        formContentContainer.setPadding(new Insets(20, 30, 20, 30));
        formContentContainer.setAlignment(Pos.CENTER);
        HBox.setHgrow(formContentContainer, Priority.ALWAYS);

        VBox whiteFormBox = new VBox(20);
        whiteFormBox.setStyle("-fx-background-color: white; -fx-border-color: lightgray; -fx-border-radius: 10; -fx-border-width: 1;");
        whiteFormBox.setPadding(new Insets(25));
        whiteFormBox.setMaxWidth(600);

        Label formTitle = new Label("Edit Profile");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        formTitle.setTextFill(Color.web("#333f4a"));

        Separator separator = new Separator();

        firstNameField = createStyledTextField("First Name");
        lastNameField = createStyledTextField("Last Name");
        idField = createStyledTextField("ID (e.g., Cédula)");
        emailField = createStyledTextField("Email");
        newPasswordField = new PasswordField(); newPasswordField.setPromptText("New Password (leave blank to keep current)");
        confirmNewPasswordField = new PasswordField(); confirmNewPasswordField.setPromptText("Confirm New Password");
        phoneField = createStyledTextField("Phone number");
        applyTextFieldStyles(newPasswordField, confirmNewPasswordField);

        Label typeLabel = new Label("Type:");
        typeLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        RadioButton rbManager = new RadioButton("Manager"); rbManager.setUserData("Manager");
        RadioButton rbEmployee = new RadioButton("Employee"); rbEmployee.setUserData("Employee");
        typeGroup = new ToggleGroup();
        rbManager.setToggleGroup(typeGroup); rbEmployee.setToggleGroup(typeGroup);
        
        populateFormFields();

        Button updateProfileButton = new Button("Update"); // Texto del botón como lo pediste
        updateProfileButton.setStyle( // Estilo del botón como lo pediste
            "-fx-background-color: #73d16b; " + 
            "-fx-text-fill: white; " +
            "-fx-font-weight: bold; " +
            "-fx-font-size: 14px; " +
            "-fx-padding: 10 25; " +
            "-fx-border-radius: 5; " +
            "-fx-background-radius: 5;"
        );
        updateProfileButton.setOnAction(event -> handleUpdateProfile());

        GridPane formGrid = new GridPane();
        formGrid.setHgap(10); formGrid.setVgap(10); formGrid.setAlignment(Pos.CENTER);
        formGrid.add(new Label("First Name:"), 0, 0); formGrid.add(firstNameField, 1, 0);
        formGrid.add(new Label("Last Name:"), 0, 1); formGrid.add(lastNameField, 1, 1);
        formGrid.add(new Label("ID:"), 0, 2); formGrid.add(idField, 1, 2);
        formGrid.add(new Label("Email:"), 0, 3); formGrid.add(emailField, 1, 3);
        formGrid.add(new Label("New Password:"), 0, 4); formGrid.add(newPasswordField, 1, 4);
        formGrid.add(new Label("Confirm Pass:"), 0, 5); formGrid.add(confirmNewPasswordField, 1, 5);
        formGrid.add(new Label("Phone:"), 0, 6); formGrid.add(phoneField, 1, 6);
        HBox typeRadiosHBox = new HBox(15, rbManager, rbEmployee);
        formGrid.add(typeLabel, 0, 7); formGrid.add(typeRadiosHBox, 1, 7);

        VBox buttonContainer = new VBox(updateProfileButton);
        buttonContainer.setAlignment(Pos.CENTER);
        buttonContainer.setPadding(new Insets(15,0,0,0));
        formGrid.add(buttonContainer, 0, 8, 2, 1);

        whiteFormBox.getChildren().addAll(formTitle, separator, formGrid);
        formContentContainer.getChildren().add(whiteFormBox);

        HBox contentBox = new HBox(sidebar, formContentContainer);
        HBox.setHgrow(formContentContainer, Priority.ALWAYS);

        VBox mainContainer = new VBox(topBar, contentBox);
        VBox.setVgrow(contentBox, Priority.ALWAYS);

        editProfileLayout.getChildren().add(mainContainer);

        double sceneWidth = (this.currentStage.getScene() != null && this.currentStage.getScene().getWidth() > 0) ? this.currentStage.getScene().getWidth() : 800;
        double sceneHeight = (this.currentStage.getScene() != null && this.currentStage.getScene().getHeight() > 0) ? this.currentStage.getScene().getHeight() : 600;
        Scene editProfileScene = new Scene(editProfileLayout, sceneWidth, sceneHeight);

        this.currentStage.setScene(editProfileScene);
        this.currentStage.setTitle("Update Profile"); // Título de ventana como lo pediste
        this.currentStage.show();
    }
    
    private void applyTextFieldStyles(TextField... fields) {
        for (TextField field : fields) {
            field.setStyle("-fx-control-inner-background: #f2f2f2; -fx-background-radius: 5; -fx-border-radius: 5; -fx-font-size: 14px; -fx-border-color: #ced4da;");
            field.setPrefHeight(35);
        }
    }

    private void populateFormFields() {
        if (usuarioAEditar == null) return;
        firstNameField.setText(usuarioAEditar.getFirstName());
        lastNameField.setText(usuarioAEditar.getLastName());
        idField.setText(usuarioAEditar.getIdentificacion());
        emailField.setText(usuarioAEditar.getEmail());
        phoneField.setText(usuarioAEditar.getPhoneNumber());

        for (javafx.scene.control.Toggle toggle : typeGroup.getToggles()) {
            if (toggle.getUserData() != null && toggle.getUserData().toString().equalsIgnoreCase(usuarioAEditar.getUserType())) {
                toggle.setSelected(true);
                break;
            }
        }
    }

    private TextField createStyledTextField(String promptText) {
        TextField textField = new TextField();
        textField.setPromptText(promptText);
        applyTextFieldStyles(textField);
        return textField;
    }

    private void handleUpdateProfile() {
        String fName = firstNameField.getText().trim();
        String lName = lastNameField.getText().trim();
        String idNum = idField.getText().trim();
        String email = emailField.getText().trim();
        String newPass = newPasswordField.getText();
        String confirmNewPass = confirmNewPasswordField.getText();
        String phone = phoneField.getText().trim();

        RadioButton selectedTypeRadio = (RadioButton) typeGroup.getSelectedToggle();
        String userType = selectedTypeRadio != null ? selectedTypeRadio.getUserData().toString() : usuarioAEditar.getUserType();

        if (fName.isEmpty() || lName.isEmpty() || idNum.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            mostrarAlerta("Campos Vacíos", "Nombre, apellido, ID, email y teléfono son obligatorios.", AlertType.WARNING);
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            mostrarAlerta("Email Inválido", "Por favor, ingrese un email válido.", AlertType.WARNING);
            return;
        }

        String passwordToUpdate = usuarioAEditar.getPassword(); // Por defecto, mantenemos la contraseña existente (que NO se debe leer así)
                                                              // Corrección: El DAO debe manejar esto. Si newPass está vacío, el DAO no actualiza la pass.
        if (!newPass.isEmpty() || !confirmNewPass.isEmpty()) {
            if (!newPass.equals(confirmNewPass)) {
                mostrarAlerta("Error de Contraseña", "Las nuevas contraseñas no coinciden.", AlertType.ERROR);
                return;
            }
            passwordToUpdate = newPass; 
        } else {
            passwordToUpdate = null; // Indicar al DAO que no se quiere cambiar la contraseña
        }

        usuarioAEditar.setFirstName(fName);
        usuarioAEditar.setLastName(lName);
        usuarioAEditar.setIdentificacion(idNum);
        usuarioAEditar.setEmail(email);
        usuarioAEditar.setPhoneNumber(phone);
        usuarioAEditar.setUserType(userType);
        if (passwordToUpdate != null) { // Solo establece la contraseña si el usuario ingresó una nueva
            usuarioAEditar.setPassword(passwordToUpdate); 
        } else {
             // Si passwordToUpdate es null, el método actualizarPerfilUsuario en el DAO
             // no debería intentar actualizar la contraseña.
             // Asegúrate que tu clase User pueda tener password = null para este propósito.
             // O que el DAO ignore la actualización de contraseña si el string es null.
             usuarioAEditar.setPassword(null); // Importante para que el DAO sepa no actualizarla
        }

        boolean success = usuarioDAO.actualizarPerfilUsuario(usuarioAEditar);

        if (success) {
            mostrarAlerta("Perfil Actualizado", "Tu información de perfil ha sido actualizada.", AlertType.INFORMATION);
            if (onProfileUpdatedCallback != null) {
                onProfileUpdatedCallback.run();
            }
            // Navegar de vuelta a MainView
            MainView mainView = new MainView();
            VBox homePane = mainView.crearHome(this.currentUserLoggedInEmail, this.currentStage);
             if (this.currentStage.getScene() != null) {
                this.currentStage.setScene(new Scene(homePane, this.currentStage.getScene().getWidth(), this.currentStage.getScene().getHeight()));
             } else {
                 this.currentStage.setScene(new Scene(homePane, 800,600));
             }
            this.currentStage.setTitle("Home - Profile");

        } else {
            mostrarAlerta("Error de Actualización", "No se pudo actualizar el perfil. El email o ID podrían ya estar en uso.", AlertType.ERROR);
        }
    }

    private void mostrarAlerta(String titulo, String mensaje, AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private VBox crearSidebar(Stage primaryStage, String usuario) {
        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(20, 0, 20, 0));
        sidebar.setStyle("-fx-background-color: white; -fx-border-color: #d0d0d0; -fx-border-width: 0 1 0 0;");
        sidebar.setMinWidth(160); sidebar.setMaxWidth(160); sidebar.setAlignment(Pos.TOP_CENTER);

        Image homeImg = loadImageSafe("/images/logo1.png");
        ImageView homeIcon = (homeImg != null) ? new ImageView(homeImg) : null;
        Image inventoryImg = loadImageSafe("/images/logo2.png");
        ImageView inventoryIcon = (inventoryImg != null) ? new ImageView(inventoryImg) : null;
        Image usersImg = loadImageSafe("/images/logo3.png");
        ImageView usersIcon = (usersImg != null) ? new ImageView(usersImg) : null;
        Image transactionsImg = loadImageSafe("/images/logo4.png");
        ImageView transactionsIcon = (transactionsImg != null) ? new ImageView(transactionsImg) : null;

        if (homeIcon != null) { homeIcon.setFitWidth(20); homeIcon.setFitHeight(20); }
        if (inventoryIcon != null) { inventoryIcon.setFitWidth(20); inventoryIcon.setFitHeight(20); }
        if (usersIcon != null) { usersIcon.setFitWidth(20); usersIcon.setFitHeight(20); }
        if (transactionsIcon != null) { transactionsIcon.setFitWidth(20); transactionsIcon.setFitHeight(20); }

        Button homeButton = createSidebarButton("Home", homeImg, () -> {
            MainView mainView = new MainView();
            VBox homePane = mainView.crearHome(this.currentUserLoggedInEmail, this.currentStage);
             if (this.currentStage.getScene() != null) {
                this.currentStage.setScene(new Scene(homePane, this.currentStage.getScene().getWidth(), this.currentStage.getScene().getHeight()));
             } else {
                 this.currentStage.setScene(new Scene(homePane, 800,600));
             }
            this.currentStage.setTitle("Home - Profile");
        });
        Button inventoryButton = createSidebarButton("Inventory", inventoryImg, () -> {
            InventoryView inventoryView = new InventoryView(); 
            inventoryView.mostrarVista(this.currentStage, this.currentUserLoggedInEmail);
        });
        Button usersButton = createSidebarButton("Users", usersImg, () -> {
            UsersView usersView = new UsersView(); 
            usersView.mostrarVista(this.currentStage, this.currentUserLoggedInEmail);
        });
        Button transactionsButton = createSidebarButton("Transactions", transactionsImg, () -> {
            TransactionsView transactionsView = new TransactionsView();
            // --- CORRECCIÓN AQUÍ ---
            // Asumiendo que tu TransactionsView.mostrarVista(Stage, String) es la correcta
            transactionsView.mostrarVista(this.currentStage, this.currentUserLoggedInEmail); 
            // Si TransactionsView espera 3 argumentos y el último es un callback no necesario aquí, usa:
            // transactionsView.mostrarVista(this.currentStage, this.currentUserLoggedInEmail, null);
            this.currentStage.setTitle("Transactions");
        });
        sidebar.getChildren().addAll(homeButton, inventoryButton, usersButton, transactionsButton);
        return sidebar;
    }

     private Image loadImageSafe(String path) {
        try {
            Image img = new Image(getClass().getResourceAsStream(path));
            if (img != null && img.isError()) {
                System.err.println("Error al cargar imagen (isError=true): " + path + " - " + (img.getException() != null ? img.getException().getMessage() : "Unknown image error"));
                return null;
            }
            return img; // Puede ser null si getResourceAsStream devuelve null
        } catch (Exception e) {
            System.err.println("Excepción al cargar imagen desde EditProfileView: " + path + " - " + e.getMessage());
            return null;
        }
    }

    private Button createSidebarButton(String text, Image image, Runnable action) {
        Button button = new Button(text);
        if (image != null) { ImageView icon = new ImageView(image); icon.setFitWidth(20); icon.setFitHeight(20); button.setGraphic(icon); }
        button.setPrefWidth(140); button.setPrefHeight(40);
        String normalStyle = "-fx-background-color: transparent; -fx-text-fill: #333; -fx-alignment: center-left; -fx-padding: 0 0 0 20; -fx-font-size: 14px;";
        button.setStyle(normalStyle);
        button.setOnMouseEntered(e -> button.setStyle(normalStyle + "-fx-background-color: #f0f0f0;"));
        button.setOnMouseExited(e -> button.setStyle(normalStyle));
        button.setOnAction(event -> action.run());
        return button;
    }
}