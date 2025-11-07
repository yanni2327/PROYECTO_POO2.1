package com.miapp.operaciones;

import com.miapp.datos.Item;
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

public class AddProductView {

    private ItemDAO itemDAO;
    private Runnable onProductAddedCallback;
    private Item itemParaEditar; // NUEVO: null si es nuevo producto, con datos si es edición

    private TextField productNameField;
    private TextField itemsField;
    private TextField distPriceField;
    private TextField distributorField;
    private TextField priceField;
    private ToggleGroup typePaymentGroup;
    private ToggleGroup stateGroup;

    private Stage currentStage;
    private String currentUser;

    // Método original - para añadir nuevos productos
    public void mostrarVista(Stage primaryStage, String usuario, Runnable callback) {
        mostrarVista(primaryStage, usuario, null, callback); // Llamar versión con Item
    }

    // NUEVO MÉTODO SOBRECARGADO - para añadir O editar
    public void mostrarVista(Stage primaryStage, String usuario, Item itemToEdit, Runnable callback) {
        System.out.println("----> [AddProductView] Mostrando vista.");
        this.itemDAO = new ItemDAO();
        this.onProductAddedCallback = callback;
        this.currentStage = primaryStage;
        this.currentUser = usuario;
        this.itemParaEditar = itemToEdit; // Guardar el item a editar (puede ser null)

        VBox addProductLayout = new VBox();
        addProductLayout.setStyle("-fx-background-color: #e9f4f8;");
        addProductLayout.setAlignment(Pos.TOP_LEFT);

        Rectangle topBar = new Rectangle(0, 50);
        topBar.setFill(Color.web("#73d16b"));
        topBar.widthProperty().bind(addProductLayout.widthProperty());

        VBox sidebar = crearSidebar(this.currentStage, this.currentUser);
        sidebar.setMinWidth(160);
        sidebar.setMaxWidth(160);

        VBox formContentContainer = new VBox(20);
        formContentContainer.setPadding(new Insets(20, 30, 20, 30));
        formContentContainer.setAlignment(Pos.TOP_CENTER);
        HBox.setHgrow(formContentContainer, Priority.ALWAYS);

        VBox whiteFormBox = new VBox(20);
        whiteFormBox.setStyle("-fx-background-color: white; -fx-border-color: lightgray; -fx-border-radius: 10; -fx-border-width: 1;");
        whiteFormBox.setPadding(new Insets(25));
        whiteFormBox.setMaxWidth(600);

        // TÍTULO DINÁMICO según modo
        Label formTitle = new Label(itemParaEditar == null ? "Add Product Stock" : "Update Product Stock");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        formTitle.setTextFill(Color.web("#333f4a"));

        Separator separator = new Separator();

        productNameField = createStyledTextField("Product/Service Name");
        // CAMBIO DE TEXTO según modo
        itemsField = createStyledTextField(itemParaEditar == null ? "Number of Items to Add" : "Total Stock Quantity");
        distPriceField = createStyledTextField("Distributor Price (e.g., 15.50)");
        distributorField = createStyledTextField("Distributor Name");
        priceField = createStyledTextField("Selling Price (e.g., 25.99)");

        Label typeLabel = new Label("Type:");
        typeLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        RadioButton productRadio = new RadioButton("Product"); productRadio.setUserData("Product");
        RadioButton serviceRadio = new RadioButton("Service"); serviceRadio.setUserData("Service");
        typePaymentGroup = new ToggleGroup();
        productRadio.setToggleGroup(typePaymentGroup); serviceRadio.setToggleGroup(typePaymentGroup);
        productRadio.setSelected(true);
        HBox typeRadiosHBox = new HBox(15, productRadio, serviceRadio);

        Label stateLabelText = new Label("State:");
        stateLabelText.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        RadioButton availableRadio = new RadioButton("Available"); availableRadio.setUserData("available");
        RadioButton missingRadio = new RadioButton("Missing/Out of Stock"); missingRadio.setUserData("missing");
        stateGroup = new ToggleGroup();
        availableRadio.setToggleGroup(stateGroup); missingRadio.setToggleGroup(stateGroup);
        availableRadio.setSelected(true);
        HBox stateRadiosHBox = new HBox(15, availableRadio, missingRadio);

        // LLENAR CAMPOS si estamos editando
        if (itemParaEditar != null) {
            populateFormFields();
        }

        // TEXTO DEL BOTÓN dinámico
        Button saveButton = new Button(itemParaEditar == null ? "Save Stock / Add New" : "Update Product");
        saveButton.setStyle("-fx-background-color: #73d16b; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 25; -fx-border-radius: 5; -fx-background-radius: 5;");
        saveButton.setOnAction(event -> handleSaveOrUpdateProduct());

        GridPane formGrid = new GridPane();
        formGrid.setHgap(10); formGrid.setVgap(15); formGrid.setAlignment(Pos.CENTER);
        formGrid.add(new Label("Name:"), 0, 0); formGrid.add(productNameField, 1, 0);
        formGrid.add(new Label(itemParaEditar == null ? "Items to Add:" : "Total Stock:"), 0, 1); formGrid.add(itemsField, 1, 1);
        formGrid.add(new Label("Dist. Price:"), 0, 2); formGrid.add(distPriceField, 1, 2);
        formGrid.add(new Label("Distributor:"), 0, 3); formGrid.add(distributorField, 1, 3);
        formGrid.add(new Label("Sell Price:"), 0, 4); formGrid.add(priceField, 1, 4);
        formGrid.add(typeLabel, 0, 5); formGrid.add(typeRadiosHBox, 1, 5);
        formGrid.add(stateLabelText, 0, 6); formGrid.add(stateRadiosHBox, 1, 6);

        VBox buttonContainer = new VBox(saveButton);
        buttonContainer.setAlignment(Pos.CENTER);
        buttonContainer.setPadding(new Insets(20, 0, 0, 0));

        whiteFormBox.getChildren().addAll(formTitle, separator, formGrid, buttonContainer);
        formContentContainer.getChildren().add(whiteFormBox);

        HBox contentBox = new HBox(sidebar, formContentContainer);
        HBox.setHgrow(formContentContainer, Priority.ALWAYS);

        VBox mainContainer = new VBox(topBar, contentBox);
        VBox.setVgrow(contentBox, Priority.ALWAYS);

        addProductLayout.getChildren().add(mainContainer);

        double sceneWidth = (this.currentStage.getScene() != null && this.currentStage.getScene().getWidth() > 0) ? this.currentStage.getScene().getWidth() : 800;
        double sceneHeight = (this.currentStage.getScene() != null && this.currentStage.getScene().getHeight() > 0) ? this.currentStage.getScene().getHeight() : 600;
        Scene addProductScene = new Scene(addProductLayout, sceneWidth, sceneHeight);

        this.currentStage.setScene(addProductScene);
        this.currentStage.setTitle(itemParaEditar == null ? "Add Product Stock" : "Update Product Stock");
        this.currentStage.show();
    }

    // NUEVO MÉTODO: Llenar campos cuando se está editando
    private void populateFormFields() {
        if (itemParaEditar == null) return;

        productNameField.setText(itemParaEditar.getProduct());
        productNameField.setEditable(false); // No permitir cambiar nombre al editar
        productNameField.setStyle("-fx-control-inner-background: #e9ecef; -fx-background-radius: 5; -fx-border-radius: 5; -fx-border-color: #ced4da; -fx-font-size: 14px;");
        
        itemsField.setText(String.valueOf(itemParaEditar.getItems()));
        distPriceField.setText(itemParaEditar.getDistributorPrice());
        distributorField.setText(itemParaEditar.getDistributor());
        priceField.setText(itemParaEditar.getPrice());

        // Seleccionar el tipo correcto
        for (javafx.scene.control.Toggle toggle : typePaymentGroup.getToggles()) {
            if (toggle.getUserData() != null && toggle.getUserData().toString().equalsIgnoreCase(itemParaEditar.getType())) {
                toggle.setSelected(true);
                break;
            }
        }

        // Seleccionar el estado correcto
        for (javafx.scene.control.Toggle toggle : stateGroup.getToggles()) {
            if (toggle.getUserData() != null && toggle.getUserData().toString().equalsIgnoreCase(itemParaEditar.getState())) {
                toggle.setSelected(true);
                break;
            }
        }
    }

    private TextField createStyledTextField(String promptText) {
        TextField textField = new TextField();
        textField.setPromptText(promptText);
        textField.setStyle("-fx-control-inner-background: #f8f9fa; -fx-background-radius: 5; -fx-border-radius: 5; -fx-border-color: #ced4da; -fx-font-size: 14px;");
        textField.setPrefHeight(35);
        return textField;
    }

    // MÉTODO ACTUALIZADO para manejar tanto añadir como editar
    private void handleSaveOrUpdateProduct() {
        String productName = productNameField.getText().trim();
        String itemsStr = itemsField.getText().trim();
        String distPriceStr = distPriceField.getText().trim();
        String distributor = distributorField.getText().trim();
        String priceStr = priceField.getText().trim();

        RadioButton selectedTypeRadio = (RadioButton) typePaymentGroup.getSelectedToggle();
        String type = selectedTypeRadio != null ? selectedTypeRadio.getUserData().toString() : "Product";

        RadioButton selectedStateRadio = (RadioButton) stateGroup.getSelectedToggle();
        String state = selectedStateRadio != null ? selectedStateRadio.getUserData().toString() : "available";

        if (productName.isEmpty()) {
            mostrarAlerta("Error de Validación", "El nombre del producto/servicio no puede estar vacío.", AlertType.ERROR);
            return;
        }

        // --- MODO EDICIÓN ---
        if (itemParaEditar != null) {
            int newTotalItems;
            try {
                newTotalItems = Integer.parseInt(itemsStr);
                if (newTotalItems < 0) {
                    mostrarAlerta("Error de Validación", "La cantidad no puede ser negativa.", AlertType.ERROR);
                    return;
                }
            } catch (NumberFormatException e) {
                mostrarAlerta("Error de Validación", "La cantidad debe ser un número válido.", AlertType.ERROR);
                return;
            }

            // Actualizar todos los campos del item
            itemParaEditar.setItems(newTotalItems);
            itemParaEditar.setDistributorPrice(distPriceStr.isEmpty() ? itemParaEditar.getDistributorPrice() : distPriceStr);
            itemParaEditar.setDistributor(distributor.isEmpty() ? itemParaEditar.getDistributor() : distributor);
            itemParaEditar.setPrice(priceStr.isEmpty() ? itemParaEditar.getPrice() : priceStr);
            itemParaEditar.setType(type);
            itemParaEditar.setState(newTotalItems > 0 ? "available" : "missing");

            boolean success = itemDAO.updateItem(itemParaEditar);

            if (success) {
                mostrarAlerta("Éxito", "Producto '" + itemParaEditar.getProduct() + "' actualizado correctamente.\nNuevo stock: " + newTotalItems, AlertType.INFORMATION);
                if (onProductAddedCallback != null) {
                    onProductAddedCallback.run();
                }
                // Volver a InventoryView
                InventoryView inventoryView = new InventoryView();
                inventoryView.mostrarVista(this.currentStage, this.currentUser);
            } else {
                mostrarAlerta("Error", "No se pudo actualizar el producto en la base de datos.", AlertType.ERROR);
            }
            return; // Salir del método
        }

        // --- MODO AÑADIR NUEVO ---
        int itemsToAdd = 0;
        if (!itemsStr.isEmpty()) {
            try {
                itemsToAdd = Integer.parseInt(itemsStr);
                if (itemsToAdd < 0) {
                    mostrarAlerta("Error de Validación", "La cantidad de ítems a añadir no puede ser negativa.", AlertType.ERROR);
                    return;
                }
            } catch (NumberFormatException e) {
                mostrarAlerta("Error de Validación", "La cantidad de ítems a añadir debe ser un número válido.", AlertType.ERROR);
                return;
            }
        } else {
            mostrarAlerta("Información", "No se especificó cantidad de ítems a añadir.", AlertType.INFORMATION);
            return;
        }

        // Verificar si el producto ya existe (búsqueda por nombre)
        Item existingItem = itemDAO.getItemByName(productName);
        boolean success;
        String successMessage;

        if (existingItem != null) {
            // Producto existe: actualizar stock
            System.out.println("[AddProductView] Producto existente encontrado: " + existingItem.getProduct() + ", Stock actual: " + existingItem.getItems());
            
            existingItem.setItems(existingItem.getItems() + itemsToAdd);
            
            if (!distPriceStr.isEmpty()) existingItem.setDistributorPrice(distPriceStr);
            if (!distributor.isEmpty()) existingItem.setDistributor(distributor);
            if (!priceStr.isEmpty()) existingItem.setPrice(priceStr);
            if (selectedTypeRadio != null) existingItem.setType(type);

            if (existingItem.getItems() > 0) {
                existingItem.setState("available");
            } else {
                existingItem.setState("missing");
            }
            
            success = itemDAO.updateItem(existingItem);
            successMessage = "Stock del producto '" + existingItem.getProduct() + "' actualizado correctamente.\nNuevo stock: " + existingItem.getItems();

        } else {
            // Producto nuevo
            System.out.println("[AddProductView] Producto no existente. Creando nuevo: " + productName);
            if (itemsToAdd <= 0 && "Product".equalsIgnoreCase(type)) {
                mostrarAlerta("Advertencia", "Está añadiendo un producto nuevo con 0 ítems. Se marcará como 'missing'.", AlertType.WARNING);
            }

            String finalState = (itemsToAdd > 0) ? "available" : "missing";
            if ("Service".equalsIgnoreCase(type)) {
                finalState = "available";
                if (itemsToAdd == 0) itemsToAdd = 1;
            }

            Item newItem = new Item(productName, itemsToAdd, Double.parseDouble(distPriceStr), Double.parseDouble(priceStr));
newItem.setDistributor(distributor);
newItem.setType(type);
newItem.setState(finalState);
            success = itemDAO.addItem(newItem);
            successMessage = "Producto/Servicio '" + newItem.getProduct() + "' añadido correctamente con ID: " + newItem.getId() + " y Stock: " + newItem.getItems();
        }

        if (success) {
            mostrarAlerta("Éxito", successMessage, AlertType.INFORMATION);
            clearFormFields();
            if (onProductAddedCallback != null) {
                onProductAddedCallback.run();
            }
        } else {
            mostrarAlerta("Error", "No se pudo guardar o actualizar el producto/servicio en la base de datos.", AlertType.ERROR);
        }
    }
    
    private void clearFormFields(){
        productNameField.clear();
        productNameField.setEditable(true); // Restaurar editable
        productNameField.setStyle("-fx-control-inner-background: #f8f9fa; -fx-background-radius: 5; -fx-border-radius: 5; -fx-border-color: #ced4da; -fx-font-size: 14px;");
        itemsField.clear();
        distPriceField.clear();
        distributorField.clear();
        priceField.clear();
        if (!typePaymentGroup.getToggles().isEmpty()) {
             ((RadioButton)typePaymentGroup.getToggles().get(0)).setSelected(true);
        }
       if (!stateGroup.getToggles().isEmpty()) {
            ((RadioButton)stateGroup.getToggles().get(0)).setSelected(true);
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
        Image inventoryImg = loadImageSafe("/images/logo2.png");
        Image usersImg = loadImageSafe("/images/logo3.png");
        Image transactionsImg = loadImageSafe("/images/logo4.png");

        Button homeButton = createSidebarButton("Home", homeImg, () -> {
            MainView mainView = new MainView();
            VBox homePane = mainView.crearHome(this.currentUser, this.currentStage);
            Scene currentScene = this.currentStage.getScene();
            this.currentStage.setScene(new Scene(homePane, currentScene.getWidth(), currentScene.getHeight()));
            this.currentStage.setTitle("Home - Profile");
        });
        Button inventoryButton = createSidebarButton("Inventory", inventoryImg, () -> {
            InventoryView inventoryView = new InventoryView();
            inventoryView.mostrarVista(this.currentStage, this.currentUser);
        });
        Button usersButton = createSidebarButton("Users", usersImg, () -> {
            UsersView usersView = new UsersView();
            usersView.mostrarVista(this.currentStage, this.currentUser);
            this.currentStage.setTitle("Users");
        });
        Button transactionsButton = createSidebarButton("Transactions", transactionsImg, () -> {
            TransactionsView transactionsView = new TransactionsView();
            transactionsView.mostrarVista(this.currentStage, this.currentUser);
            this.currentStage.setTitle("Transactions");
        });
        sidebar.getChildren().addAll(homeButton, inventoryButton, usersButton, transactionsButton);
        return sidebar;
    }

     private Image loadImageSafe(String path) {
        try {
            Image img = new Image(getClass().getResourceAsStream(path));
            if (img.isError()) {
                System.err.println("Error al cargar imagen (isError=true): " + path + " - " + (img.getException() != null ? img.getException().getMessage() : "Unknown image error"));
                return null;
            }
            return img;
        } catch (Exception e) {
            System.err.println("Excepción al cargar imagen desde AddProductView: " + path + " - " + e.getMessage());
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