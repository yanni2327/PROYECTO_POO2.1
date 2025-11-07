package com.miapp.vista;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Optional;

import com.miapp.datos.Item;
import com.miapp.datos.VentaItemTemporal;
import com.miapp.operaciones.ItemDAO;
import com.miapp.operaciones.TransactionDAO;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class TransactionsView {

    // --- CAMPOS DE CLASE EXISTENTES ---
    private Label sellLabel;
    private Label historyLabel;
    private Rectangle underline;
    private StackPane tabsStackPane;
    private HBox tabLabelsHBox;
    private VBox sellTabContentVBox;
    private VBox historyTabContentVBox;
    private StackPane contentBelowTabs;
    private ItemDAO itemDAO;
    private TransactionDAO transactionDAO;
    private TextField customerNameFieldOriginal;
    private TextField customerPhoneFieldOriginal;
    private TextField customerEmailFieldOriginal;
    private TextField productNameFieldOriginal;
    private TextField itemsFieldOriginal;
    private TextField priceFieldOriginal;
    private ToggleGroup paymentGroupOriginal;
    private Button sellButtonOriginal;
    private Stage currentStage;
    private String currentUser;
    private TableView<VentaItemTemporal> carritoTable;
    private ObservableList<VentaItemTemporal> itemsEnCarrito;
    private Label totalVentaLabel;

    // --- ATRIBUTOS PARA LA BARRA DE TÍTULO PERSONALIZADA ---
    private double xOffset = 0;
    private double yOffset = 0;
    private boolean isMaximized = false;

    public void mostrarVista(Stage primaryStage, String usuario) {
        System.out.println("----> [TransactionsView] Dentro de mostrarVista.");

        this.itemDAO = new ItemDAO();
        this.transactionDAO = new TransactionDAO();
        this.currentStage = primaryStage;
        this.currentUser = usuario;
        this.itemsEnCarrito = FXCollections.observableArrayList();

        // 1. Barra de Título Personalizada (NUEVA)
        HBox titleBar = createCustomTitleBar(primaryStage, "CeluCenter - Transactions");

        // 2. Sidebar
        VBox sidebar = crearSidebar(primaryStage, usuario);
        sidebar.setMinWidth(130);
        sidebar.setMaxHeight(Double.MAX_VALUE);

        // 3. Área de contenido principal
        VBox mainContentArea = new VBox(15);
        mainContentArea.setPadding(new Insets(20, 30, 20, 30));
        HBox.setHgrow(mainContentArea, Priority.ALWAYS);

        Label transactionsTitle = new Label("Transactions");
        transactionsTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        transactionsTitle.setTextFill(Color.web("#333f4a"));
        transactionsTitle.setAlignment(Pos.CENTER_LEFT);

        sellLabel = new Label("Sell");
        historyLabel = new Label("History");

        final String activeTabStyle = "-fx-font-family: Arial; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: black;";
        final String inactiveTabStyle = "-fx-font-family: Arial; -fx-font-weight: normal; -fx-font-size: 14px; -fx-text-fill: black;";
        sellLabel.setStyle(activeTabStyle);
        historyLabel.setStyle(inactiveTabStyle);

        tabLabelsHBox = new HBox(20, sellLabel, historyLabel);
        tabLabelsHBox.setAlignment(Pos.CENTER_LEFT);

        underline = new Rectangle(0, 2);
        underline.setFill(Color.BLACK);

        tabsStackPane = new StackPane(tabLabelsHBox, underline);
        StackPane.setAlignment(underline, Pos.BOTTOM_LEFT);

        sellLabel.setOnMouseClicked(event -> selectTab("Sell", this.currentUser));
        historyLabel.setOnMouseClicked(event -> selectTab("History", this.currentUser));

        sellTabContentVBox = createSellTabContent();
        historyTabContentVBox = createHistoryTabContent();

        contentBelowTabs = new StackPane(sellTabContentVBox);
        contentBelowTabs.setAlignment(Pos.TOP_LEFT);
        VBox.setVgrow(contentBelowTabs, Priority.ALWAYS);

        VBox whiteTransactionsContainer = new VBox(contentBelowTabs);
        whiteTransactionsContainer.setStyle(
                "-fx-background-color: white; -fx-border-color: lightgray; " +
                "-fx-border-radius: 10; -fx-border-width: 1;"
        );
        VBox.setVgrow(whiteTransactionsContainer, Priority.ALWAYS);

        ScrollPane scrollPane = new ScrollPane(whiteTransactionsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        mainContentArea.getChildren().addAll(transactionsTitle, tabsStackPane, scrollPane);

        // 4. Layout principal (titleBar + contenido)
        HBox contentBox = new HBox(10, sidebar, mainContentArea);
        contentBox.setAlignment(Pos.TOP_LEFT);
        contentBox.setPadding(new Insets(0));
        HBox.setHgrow(mainContentArea, Priority.ALWAYS);

        VBox mainContainer = new VBox(titleBar, contentBox);
        VBox.setVgrow(contentBox, Priority.ALWAYS);
        mainContainer.setStyle("-fx-background-color: #e9f4f8;");

        double sceneWidth = (this.currentStage.getScene() != null && this.currentStage.getScene().getWidth() > 0) ? this.currentStage.getScene().getWidth() : 1200;
        double sceneHeight = (this.currentStage.getScene() != null && this.currentStage.getScene().getHeight() > 0) ? this.currentStage.getScene().getHeight() : 800;
        Scene scene = new Scene(mainContainer, sceneWidth, sceneHeight);

        this.currentStage.setScene(scene);
        this.currentStage.setTitle("Transactions");
        this.currentStage.show();

        Platform.runLater(() -> {
            selectTab("Sell", this.currentUser);
            Platform.runLater(() -> selectTab("Sell", this.currentUser));
            System.out.println("----> Fin de TransactionsView.mostrarVista.");
        });
    }

    private void selectTab(String tab, String usuario) {
        final String activeTabStyle = "-fx-font-family: Arial; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: black;";
        final String inactiveTabStyle = "-fx-font-family: Arial; -fx-font-weight: normal; -fx-font-size: 14px; -fx-text-fill: black;";
        if (tab.equals("Sell")) {
            sellLabel.setStyle(activeTabStyle);
            historyLabel.setStyle(inactiveTabStyle);
            if (contentBelowTabs != null && sellTabContentVBox != null) {
                contentBelowTabs.getChildren().setAll(sellTabContentVBox);
            }
        } else {
            historyLabel.setStyle(activeTabStyle);
            sellLabel.setStyle(inactiveTabStyle);
            historyTabContentVBox = createHistoryTabContent();
            if (contentBelowTabs != null && historyTabContentVBox != null) {
                 contentBelowTabs.getChildren().setAll(historyTabContentVBox);
            }
        }
        Platform.runLater(() -> {
            Label currentUiLabel = tab.equals("Sell") ? sellLabel : historyLabel;
            if (tabsStackPane != null && underline != null && currentUiLabel.getScene() != null && currentUiLabel.getWidth() > 0 && currentUiLabel.getParent() != null && tabLabelsHBox.getBoundsInParent()!=null) {
                Point2D topLeftInScene = currentUiLabel.localToScene(0, 0);
                Point2D topLeftInTabsStackPane = tabsStackPane.sceneToLocal(topLeftInScene);
                underline.setTranslateX(topLeftInTabsStackPane.getX());
                underline.setWidth(currentUiLabel.getWidth());
                underline.setTranslateY(tabLabelsHBox.getBoundsInParent().getMaxY() - underline.getHeight() -2);
            } else if (currentUiLabel != null && currentUiLabel.isVisible()){
                 Platform.runLater(() -> {
                     if (tabsStackPane != null && underline != null && currentUiLabel.getScene() != null && currentUiLabel.getWidth() > 0 && currentUiLabel.getParent() != null && tabLabelsHBox.getBoundsInParent()!=null) {
                        Point2D topLeftInScene = currentUiLabel.localToScene(0, 0);
                        Point2D topLeftInTabsStackPane = tabsStackPane.sceneToLocal(topLeftInScene);
                        underline.setTranslateX(topLeftInTabsStackPane.getX());
                        underline.setWidth(currentUiLabel.getWidth());
                        underline.setTranslateY(tabLabelsHBox.getBoundsInParent().getMaxY() - underline.getHeight() -2);
                     }
                 });
            }
        });
    }

        private VBox createSellTabContent() {
        VBox sellTabOverallContent = new VBox(20);
        sellTabOverallContent.setPadding(new Insets(20));
        sellTabOverallContent.setAlignment(Pos.TOP_CENTER);

        // --- SECCIÓN PARA AÑADIR PRODUCTO AL CARRITO ---
        VBox productInputSection = new VBox(15);
        productInputSection.setAlignment(Pos.TOP_CENTER);

        Label addItemTitle = new Label("1. Add Product to Current Sale");
        addItemTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        GridPane productEntryGrid = new GridPane();
        productEntryGrid.setHgap(10); productEntryGrid.setVgap(10); productEntryGrid.setAlignment(Pos.CENTER);
        ColumnConstraints inputLabelCol = new ColumnConstraints(100, 100, Double.MAX_VALUE); inputLabelCol.setHalignment(HPos.RIGHT);
        ColumnConstraints inputFieldCol = new ColumnConstraints(180, 180, Double.MAX_VALUE);
        productEntryGrid.getColumnConstraints().addAll(inputLabelCol, inputFieldCol);

        productNameFieldOriginal = new TextField(); productNameFieldOriginal.setPromptText("Product Name");
        productNameFieldOriginal.setStyle("-fx-control-inner-background: #f2f2f2; -fx-background-radius: 5; -fx-border-radius: 5;");
        productNameFieldOriginal.setOnKeyReleased(event -> autoFillPriceFromInventory());

        itemsFieldOriginal = new TextField(); itemsFieldOriginal.setPromptText("Quantity");
        itemsFieldOriginal.setStyle("-fx-control-inner-background: #f2f2f2; -fx-background-radius: 5; -fx-border-radius: 5;");

        priceFieldOriginal = new TextField(); priceFieldOriginal.setPromptText("Unit Price (auto)");
        priceFieldOriginal.setStyle("-fx-control-inner-background: #e9ecef; -fx-background-radius: 5; -fx-border-radius: 5;");
        priceFieldOriginal.setEditable(false);

        productEntryGrid.add(new Label("Product:"), 0, 0); productEntryGrid.add(productNameFieldOriginal, 1, 0);
        productEntryGrid.add(new Label("Quantity:"), 0, 1); productEntryGrid.add(itemsFieldOriginal, 1, 1);
        productEntryGrid.add(new Label("Price:"), 0, 2); productEntryGrid.add(priceFieldOriginal, 1, 2);

        Button addProductToCartButton = new Button("+ Add Product");
        addProductToCartButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #73d16b; -fx-font-weight: bold; -fx-border-color: #73d16b; -fx-border-width: 1; -fx-border-radius: 5; -fx-background-radius: 5;");
        addProductToCartButton.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        addProductToCartButton.setOnAction(event -> handleAddProductToCart());
        HBox addBtnHBox = new HBox(addProductToCartButton); addBtnHBox.setAlignment(Pos.CENTER_RIGHT);
        productEntryGrid.add(addBtnHBox, 1, 3);

        productInputSection.getChildren().addAll(addItemTitle, new Separator(), productEntryGrid);

        // --- TABLA PARA MOSTRAR EL CARRITO ---
        Label carritoTitle = new Label("2. Current Sale Cart");
        carritoTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        carritoTable = new TableView<>();
        VBox.setVgrow(carritoTable, Priority.ALWAYS);
        carritoTable.setPlaceholder(new Label("Cart is empty. Add products using the form above."));

        TableColumn<VentaItemTemporal, String> nombreProdCol = new TableColumn<>("Product"); 
        nombreProdCol.setCellValueFactory(new PropertyValueFactory<>("nombreProducto")); 
        nombreProdCol.setPrefWidth(180);

        TableColumn<VentaItemTemporal, Integer> cantCol = new TableColumn<>("Qty"); 
        cantCol.setCellValueFactory(new PropertyValueFactory<>("cantidadVendida")); 
        cantCol.setPrefWidth(60);

        TableColumn<VentaItemTemporal, Double> precioUnitCol = new TableColumn<>("Unit Price"); 
        precioUnitCol.setCellValueFactory(new PropertyValueFactory<>("precioUnitarioVenta")); 
        precioUnitCol.setPrefWidth(90);
        precioUnitCol.setCellFactory(tc -> new TableCell<VentaItemTemporal, Double>() {
            @Override protected void updateItem(Double price, boolean empty) { 
                super.updateItem(price, empty); 
                setText(empty || price == null ? null : String.format(java.util.Locale.US, "%.2f", price)); 
            }
        });

        TableColumn<VentaItemTemporal, Double> subtotalCol = new TableColumn<>("Subtotal"); 
        subtotalCol.setCellValueFactory(new PropertyValueFactory<>("subtotal")); 
        subtotalCol.setPrefWidth(90);
        subtotalCol.setCellFactory(tc -> new TableCell<VentaItemTemporal, Double>() {
            @Override protected void updateItem(Double subtotal, boolean empty) { 
                super.updateItem(subtotal, empty); 
                setText(empty || subtotal == null ? null : String.format(java.util.Locale.US, "%.2f", subtotal)); 
            }
        });

        TableColumn<VentaItemTemporal, Void> removeCol = new TableColumn<>("Action"); 
        removeCol.setPrefWidth(70);
        removeCol.setCellFactory(param -> new TableCell<VentaItemTemporal, Void>() {
            private final Button btnRemove = new Button("X"); 
            {
                btnRemove.setStyle("-fx-background-color: #E06666; -fx-text-fill: white; -fx-font-size:10px; -fx-padding: 2 5;");
                btnRemove.setOnAction(event -> { 
                    VentaItemTemporal item = getTableView().getItems().get(getIndex()); 
                    itemsEnCarrito.remove(item); 
                    actualizarTotalVenta(); 
                });
            }
            @Override protected void updateItem(Void item, boolean empty) { 
                super.updateItem(item, empty); 
                setGraphic(empty ? null : btnRemove); 
                if(!empty) setAlignment(Pos.CENTER); 
            }
        });

        carritoTable.getColumns().setAll(nombreProdCol, cantCol, precioUnitCol, subtotalCol, removeCol);
        carritoTable.setItems(itemsEnCarrito);

        // --- SECCIÓN DE TOTAL, CLIENTE, PAGO Y FINALIZAR VENTA ---
        totalVentaLabel = new Label("Total: $0.00");
        totalVentaLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        HBox totalVentaBox = new HBox(totalVentaLabel); 
        totalVentaBox.setAlignment(Pos.CENTER_RIGHT); 
        totalVentaBox.setPadding(new Insets(10, 0, 0, 0));

        GridPane finalDetailsGrid = new GridPane();
        finalDetailsGrid.setHgap(10); 
        finalDetailsGrid.setVgap(10); 
        finalDetailsGrid.setAlignment(Pos.CENTER);
        finalDetailsGrid.getColumnConstraints().addAll(inputLabelCol, inputFieldCol);

        VBox customerFieldsVBox = new VBox(5);
        customerNameFieldOriginal = new TextField(); 
        customerNameFieldOriginal.setPromptText("Name");
        customerNameFieldOriginal.setStyle("-fx-control-inner-background: #f2f2f2; -fx-background-radius: 5; -fx-border-radius: 5;");
        customerNameFieldOriginal.setPrefWidth(140); 
        customerNameFieldOriginal.setMaxWidth(140);
        customerFieldsVBox.getChildren().add(customerNameFieldOriginal);
        finalDetailsGrid.add(new Label("Customer Name:"), 0,0); 
        finalDetailsGrid.add(customerFieldsVBox,1,0);

        VBox typePaymentBox = new VBox(5);
        Label typePaymentLabel = new Label("Type payment"); 
        typePaymentLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        RadioButton rbTotal = new RadioButton("Total"); 
        rbTotal.setUserData("Total");
        RadioButton rbDeposit = new RadioButton("Deposit"); 
        rbDeposit.setUserData("Deposit");
        paymentGroupOriginal = new ToggleGroup();
        rbTotal.setToggleGroup(paymentGroupOriginal); 
        rbDeposit.setToggleGroup(paymentGroupOriginal);
        rbTotal.setSelected(true);
        HBox paymentRadios = new HBox(15, rbTotal, rbDeposit);
        typePaymentBox.getChildren().addAll(typePaymentLabel, paymentRadios);
        finalDetailsGrid.add(new Label("Payment Type:"), 0,1); 
        finalDetailsGrid.add(typePaymentBox,1,1);

        sellButtonOriginal = new Button("Sell");
        sellButtonOriginal.setStyle("-fx-background-color: #73d16b; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 8 50 8 50; -fx-border-radius: 5; -fx-background-radius: 5;");
        sellButtonOriginal.setOnAction(event -> handleCompleteMultiProductSale());
        HBox completeSaleBtnContainer = new HBox(sellButtonOriginal); 
        completeSaleBtnContainer.setAlignment(Pos.CENTER);
        finalDetailsGrid.add(completeSaleBtnContainer, 0, 2, 2, 1);
        GridPane.setHalignment(completeSaleBtnContainer, HPos.CENTER);

        sellTabOverallContent.getChildren().addAll(
            productInputSection,
            new Separator(javafx.geometry.Orientation.HORIZONTAL),
            carritoTitle,
            carritoTable,
            totalVentaBox,
            new Separator(javafx.geometry.Orientation.HORIZONTAL),
            new Label("3. Finalize Sale Details"),
            finalDetailsGrid
        );
        return sellTabOverallContent;
    }

    private void autoFillPriceFromInventory() {
        String productName = productNameFieldOriginal.getText().trim();
        if (!productName.isEmpty()) {
            Item item = itemDAO.getItemByName(productName);
            if (item != null && item.getPrice() != null && !item.getPrice().isEmpty()) {
                try {
                    double precio = Double.parseDouble(item.getPrice().replace(',', '.'));
                    priceFieldOriginal.setText(String.format(java.util.Locale.US, "%.2f", precio));
                } catch (NumberFormatException e) {
                    priceFieldOriginal.clear();
                    System.err.println("Error al parsear precio autocompletado: " + item.getPrice());
                }
            } else {
                priceFieldOriginal.clear();
            }
        } else {
            priceFieldOriginal.clear();
        }
    }

    private void handleAddProductToCart() {
        System.out.println("===> [TransactionsView] handleAddProductToCart() INICIADO.");

        String productName = productNameFieldOriginal.getText().trim();
        String quantityStr = itemsFieldOriginal.getText().trim();
        String unitPriceStrFromField = priceFieldOriginal.getText().trim();

        System.out.println("       Producto ingresado: [" + productName + "]");
        System.out.println("       Cantidad ingresada: [" + quantityStr + "]");
        System.out.println("       Precio en campo: [" + unitPriceStrFromField + "]");

        if (productName.isEmpty()) {
            mostrarAlerta("Datos Incompletos", "Ingrese nombre del producto.", AlertType.WARNING); return;
        }
        if (quantityStr.isEmpty()) {
            mostrarAlerta("Datos Incompletos", "Ingrese la cantidad.", AlertType.WARNING); return;
        }
        if (unitPriceStrFromField.isEmpty()) {
            mostrarAlerta("Precio Requerido", "El precio del producto es necesario. Intente escribir el nombre del producto de nuevo para autocompletar el precio.", AlertType.WARNING); return;
        }

        int quantity;
        double unitPrice;
        try {
            quantity = Integer.parseInt(quantityStr);
            if (quantity <= 0) {
                mostrarAlerta("Cantidad Inválida", "La cantidad debe ser mayor a cero.", AlertType.WARNING); return;
            }
        } catch (NumberFormatException e) {
            mostrarAlerta("Cantidad Inválida", "La cantidad debe ser un número.", AlertType.ERROR); return;
        }
        try {
            unitPrice = Double.parseDouble(unitPriceStrFromField.replace(',', '.'));
        } catch (NumberFormatException e) {
            mostrarAlerta("Precio Inválido", "El precio unitario no es válido.", AlertType.ERROR); return;
        }

        Item itemDeInventario = itemDAO.getItemByName(productName);
        if (itemDeInventario == null) {
            mostrarAlerta("Producto No Encontrado", "Producto '" + productName + "' no encontrado en inventario.", AlertType.WARNING); return;
        }
        System.out.println("       [DEBUG] Producto encontrado: " + itemDeInventario.getProduct() + ", Stock: " + itemDeInventario.getItems());
        
        for (VentaItemTemporal itemEnCarrito : itemsEnCarrito) {
            if (itemEnCarrito.getItemId() == itemDeInventario.getId()) {
                mostrarAlerta("Producto ya en Carrito", "'" + productName + "' ya fue añadido.", AlertType.INFORMATION); return;
            }
        }
        if (itemDeInventario.getItems() < quantity) {
            mostrarAlerta("Stock Insuficiente", "Stock de '" + productName + "': " + itemDeInventario.getItems() + ". Solicitado: " + quantity, AlertType.WARNING); return;
        }

        System.out.println("       [DEBUG] Añadiendo al carrito: " + quantity + " de " + productName + " a $" + unitPrice);
        VentaItemTemporal itemParaVenta = new VentaItemTemporal(itemDeInventario.getId(), itemDeInventario.getProduct(), quantity, unitPrice);
        itemsEnCarrito.add(itemParaVenta);
        actualizarTotalVenta();

        productNameFieldOriginal.clear();
        itemsFieldOriginal.clear();
        priceFieldOriginal.clear();
        productNameFieldOriginal.requestFocus();
        System.out.println("===> [TransactionsView] handleAddProductToCart() COMPLETADO. Items en carrito: " + itemsEnCarrito.size());
    }

    private void actualizarTotalVenta() {
        double total = 0;
        for (VentaItemTemporal item : itemsEnCarrito) {
            total += item.getSubtotal();
        }
        totalVentaLabel.setText(String.format(java.util.Locale.US, "Total: $%.2f", total));
    }

    private void handleCompleteMultiProductSale() {
    if (itemsEnCarrito.isEmpty()) {
        mostrarAlerta("Carrito Vacío", "Añada productos al carrito antes de completar la venta.", AlertType.INFORMATION);
        return;
    }
    String customerName = customerNameFieldOriginal.getText().trim();
    RadioButton selectedPaymentRadio = (RadioButton) paymentGroupOriginal.getSelectedToggle();
    String paymentType = selectedPaymentRadio != null ? selectedPaymentRadio.getUserData().toString() : "Total";

    Alert confirmacion = new Alert(AlertType.CONFIRMATION);
    confirmacion.setTitle("Confirmar Venta Total");
    confirmacion.setHeaderText("Completar venta con " + itemsEnCarrito.size() + " tipo(s) de producto(s)?");
    confirmacion.setContentText(totalVentaLabel.getText() + "\nCliente: " + (customerName.isEmpty() ? "N/A" : customerName));
    Optional<ButtonType> resultado = confirmacion.showAndWait();

    if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
        boolean success = transactionDAO.guardarVentaMultiple(itemsEnCarrito, customerName, paymentType, currentUser);
        
        if (success) {
            mostrarAlerta("Venta Completada", "Venta y actualización de inventario exitosas.", AlertType.INFORMATION);
            itemsEnCarrito.clear();
            actualizarTotalVenta();
            customerNameFieldOriginal.clear();
        } else {
            mostrarAlerta("Errores en la Venta", "Ocurrió un error al procesar la venta.", AlertType.ERROR);
        }
    }
}

    private VBox createHistoryTabContent() {
    VBox historyContent = new VBox(10);
    historyContent.setPadding(new Insets(20));
    historyContent.setAlignment(Pos.TOP_CENTER);
    VBox.setVgrow(historyContent, Priority.ALWAYS);

    Label historyTitle = new Label("Sales History");
    historyTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
    historyTitle.setTextFill(Color.web("#333f4a"));

    TableView<VentaItemTemporal.Transaction> historyTable = new TableView<>();
    historyTable.setStyle(
            "-fx-border-color: lightgray; -fx-border-width: 1; -fx-border-radius: 0; " +
            "-fx-background-color: white; -fx-base: white; " +
            "-fx-control-inner-background: #f9f9f9; -fx-control-inner-background-alt: white;"
    );
    VBox.setVgrow(historyTable, Priority.ALWAYS);

    // COLUMNAS CORREGIDAS - Usando los Property methods correctos
    TableColumn<VentaItemTemporal.Transaction, Integer> idColumn = new TableColumn<>("ID");
    idColumn.setCellValueFactory(cellData -> cellData.getValue().idProperty().asObject());
    idColumn.setPrefWidth(70);

    TableColumn<VentaItemTemporal.Transaction, String> dateColumn = new TableColumn<>("Date");
    dateColumn.setCellValueFactory(cellData -> cellData.getValue().dateProperty());
    dateColumn.setPrefWidth(140);

    TableColumn<VentaItemTemporal.Transaction, String> productColumn = new TableColumn<>("Product");
    productColumn.setCellValueFactory(cellData -> cellData.getValue().productProperty());
    productColumn.setPrefWidth(150);

    TableColumn<VentaItemTemporal.Transaction, Integer> itemsColumn = new TableColumn<>("Items");
    itemsColumn.setCellValueFactory(cellData -> cellData.getValue().quantityProperty().asObject());
    itemsColumn.setPrefWidth(60);
    itemsColumn.setStyle("-fx-alignment: CENTER;");

    TableColumn<VentaItemTemporal.Transaction, String> priceColumn = new TableColumn<>("Price");
    priceColumn.setCellValueFactory(cellData -> cellData.getValue().priceProperty());
    priceColumn.setPrefWidth(80);
    priceColumn.setStyle("-fx-alignment: CENTER-RIGHT;");

    TableColumn<VentaItemTemporal.Transaction, String> customerColumn = new TableColumn<>("Customer");
    customerColumn.setCellValueFactory(cellData -> cellData.getValue().clientProperty());
    customerColumn.setPrefWidth(120);

    TableColumn<VentaItemTemporal.Transaction, String> typeColumn = new TableColumn<>("Type");
    typeColumn.setCellValueFactory(cellData -> cellData.getValue().paymentTypeProperty());
    typeColumn.setPrefWidth(80);

    TableColumn<VentaItemTemporal.Transaction, String> priceTotalColumn = new TableColumn<>("Total");
    priceTotalColumn.setCellValueFactory(cellData -> cellData.getValue().priceTotalProperty());
    priceTotalColumn.setPrefWidth(90);
    priceTotalColumn.setStyle("-fx-alignment: CENTER-RIGHT;");

    TableColumn<VentaItemTemporal.Transaction, Void> facturaCol = new TableColumn<>("Invoice");
    facturaCol.setPrefWidth(70);
    facturaCol.setSortable(false);
    facturaCol.setStyle("-fx-alignment: CENTER;");

    facturaCol.setCellFactory(param -> new TableCell<VentaItemTemporal.Transaction, Void>() {
        private final Button btnFactura = new Button("View");

        {
            btnFactura.setStyle("-fx-background-color: transparent; -fx-padding: 3;");
            btnFactura.setOnAction(event -> {
                VentaItemTemporal.Transaction selectedTransaction = getTableView().getItems().get(getIndex());
                mostrarDialogoFactura(selectedTransaction);
            });
        }
        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            setGraphic(empty ? null : btnFactura);
            setAlignment(Pos.CENTER);
        }
    });

    // Añadir todas las columnas a la tabla
    historyTable.getColumns().setAll(idColumn, dateColumn, productColumn, itemsColumn, priceColumn, customerColumn, typeColumn, priceTotalColumn, facturaCol);

    // Cargar datos de la base de datos
    ObservableList<VentaItemTemporal.Transaction> transactionsFromDB = FXCollections.observableArrayList();
    if (transactionDAO != null) {
        ObservableList<TransactionDAO.Transaction> daoTransactions = transactionDAO.getAllTransactions();
        for (TransactionDAO.Transaction daoTx : daoTransactions) {
            VentaItemTemporal.Transaction viewTx = new VentaItemTemporal.Transaction(
                daoTx.getItems(),       // items
                daoTx.getCustomer(),    // customer
                daoTx.getType(),        // type
                daoTx.getId(),          // id
                daoTx.getDate(),        // date
                daoTx.getProduct(),     // product
                daoTx.getItems(),       // quantity
                daoTx.getPrice(),       // price
                daoTx.getCustomer(),    // client
                daoTx.getType(),        // paymentType
                daoTx.getPriceTotal(),  // priceTotal
                daoTx.getId(),          // idVenta
                daoTx.getDate(),        // fechaVenta
                daoTx.getProduct(),     // productoNombre
                daoTx.getItems(),       // itemsVendidos
                daoTx.getPrice(),       // precioUnitario
                daoTx.getCustomer(),    // clienteNombre
                daoTx.getType(),        // tipoPago
                daoTx.getPriceTotal()   // precioTotalLinea
            );
            transactionsFromDB.add(viewTx);
        }
    }

    historyTable.setItems(transactionsFromDB);

    if (transactionsFromDB.isEmpty()) {
        historyTable.setPlaceholder(new Label("No sales records found."));
    }

    historyContent.getChildren().addAll(historyTitle, historyTable);
    return historyContent;
}


    private void mostrarDialogoFactura(VentaItemTemporal.Transaction transaction) {
    Dialog<ButtonType> dialog = new Dialog<>();
    dialog.initOwner(currentStage);
    dialog.setTitle("Invoice Detail - Sale ID: " + transaction.getId());

    StringBuilder facturaTexto = new StringBuilder();
    facturaTexto.append("===========================\n");
    facturaTexto.append("      SALE INVOICE\n");
    facturaTexto.append("===========================\n\n");
    facturaTexto.append("Sale ID: ").append(transaction.getId()).append("\n");
    facturaTexto.append("Date: ").append(transaction.getDate() != null ? transaction.getDate() : "N/A").append("\n");
    facturaTexto.append("Customer: ").append(transaction.getClient() != null ? transaction.getClient() : "N/A").append("\n");
    facturaTexto.append("\n---------------------------\n");
    facturaTexto.append("PRODUCT DETAILS\n");
    facturaTexto.append("---------------------------\n");
    facturaTexto.append("Product: ").append(transaction.getProduct() != null ? transaction.getProduct() : "N/A").append("\n");
    facturaTexto.append("Quantity: ").append(transaction.getQuantity()).append("\n");
    facturaTexto.append("Unit Price: $").append(transaction.getPrice() != null ? transaction.getPrice() : "0.00").append("\n");
    facturaTexto.append("\n---------------------------\n");
    facturaTexto.append("PAYMENT INFORMATION\n");
    facturaTexto.append("---------------------------\n");
    facturaTexto.append("Payment Type: ").append(transaction.getPaymentType() != null ? transaction.getPaymentType() : "N/A").append("\n");
    facturaTexto.append("Total Amount: $").append(transaction.getPriceTotal() != null ? transaction.getPriceTotal() : "0.00").append("\n");
    facturaTexto.append("\n===========================\n");
    facturaTexto.append("Thank you for your purchase!\n");
    facturaTexto.append("===========================\n");

    TextArea textAreaFactura = new TextArea(facturaTexto.toString());
    textAreaFactura.setEditable(false);
    textAreaFactura.setWrapText(true);
    textAreaFactura.setPrefHeight(400);
    textAreaFactura.setPrefWidth(500);

    ButtonType downloadButton = new ButtonType("Download Invoice", ButtonBar.ButtonData.OK_DONE);
    ButtonType closeButton = ButtonType.CANCEL;
    dialog.getDialogPane().getButtonTypes().addAll(downloadButton, closeButton);

    VBox dialogContent = new VBox(10, textAreaFactura);
    dialogContent.setPadding(new Insets(10));
    dialog.getDialogPane().setContent(dialogContent);

    Optional<ButtonType> result = dialog.showAndWait();
    if (result.isPresent() && result.get() == downloadButton) {
        descargarFacturaComoTXT(facturaTexto.toString(), "Invoice_Sale_" + transaction.getId());
    }
}
   


    private void descargarFacturaComoTXT(String contenidoFactura, String nombreArchivoSugerido) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Invoice");
        fileChooser.setInitialFileName(nombreArchivoSugerido + ".txt");
        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter("Text files (*.txt)", "*.txt");
        fileChooser.getExtensionFilters().add(extFilter);

        File file = fileChooser.showSaveDialog(currentStage);
        if (file != null) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                writer.println(contenidoFactura);
                mostrarAlerta("Descarga Exitosa", "La factura se guardó en:\n" + file.getAbsolutePath(), AlertType.INFORMATION);
            } catch (IOException e) {
                System.err.println("Error al guardar factura: " + e.getMessage());
                mostrarAlerta("Error de Descarga", "No se pudo guardar el archivo de la factura.", AlertType.ERROR);
            }
        }
    }

    private void mostrarAlerta(String titulo, String mensaje, AlertType tipoAlerta) {
        Alert alert = new Alert(tipoAlerta);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    // --- MÉTODOS PARA LA BARRA DE TÍTULO PERSONALIZADA (NUEVOS) ---
    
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

    // --- MÉTODOS PARA EL SIDEBAR ---

    private VBox crearSidebar(Stage primaryStage, String usuario) {
        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(10, 0, 10, 0));
        sidebar.setStyle("-fx-background-color: white;");
        sidebar.setMinWidth(130);
        sidebar.setMaxHeight(Double.MAX_VALUE);

        ImageView homeIcon = new ImageView(loadImageSafe("/images/logo1.png"));
        ImageView inventoryIcon = new ImageView(loadImageSafe("/images/logo2.png"));
        ImageView usersIcon = new ImageView(loadImageSafe("/images/logo3.png"));
        ImageView transactionsIcon = new ImageView(loadImageSafe("/images/logo4.png"));

        ImageView[] icons = {homeIcon, inventoryIcon, usersIcon, transactionsIcon};
        for (ImageView icon : icons) {
            if (icon.getImage() != null) {
                icon.setFitWidth(20);
                icon.setFitHeight(20);
            }
        }

        Button homeButton = new Button("Home", homeIcon);
        Button inventoryButton = new Button("Inventory", inventoryIcon);
        Button usersButton = new Button("Users", usersIcon);
        Button transactionsButton = new Button("Transactions", transactionsIcon);

        Button[] sidebarButtons = {homeButton, inventoryButton, usersButton, transactionsButton};
        for(Button btn : sidebarButtons) {
            btn.setPrefWidth(130);
            btn.setStyle("-fx-background-color: transparent; -fx-text-fill: black; -fx-alignment: top-left;");
        }

        homeButton.setOnAction(event -> {
            MainView mainView = new MainView();
            VBox homePane = mainView.crearHome(this.currentUser, this.currentStage);
            Scene currentScene = this.currentStage.getScene();
            this.currentStage.setScene(new Scene(homePane, currentScene.getWidth(), currentScene.getHeight()));
            this.currentStage.setTitle("Home - Profile");
        });

        inventoryButton.setOnAction(event -> {
            InventoryView inventoryView = new InventoryView();
            inventoryView.mostrarVista(this.currentStage, this.currentUser);
        });

        usersButton.setOnAction(event -> {
            UsersView usersView = new UsersView();
            usersView.mostrarVista(this.currentStage, this.currentUser);
        });

        transactionsButton.setOnAction(event -> {
            System.out.println("Ya en Transactions. Refrescando pestaña actual...");
            if (sellLabel.getStyle().contains("bold")) {
                selectTab("Sell", this.currentUser);
            } else if (historyLabel.getStyle().contains("bold")) {
                selectTab("History", this.currentUser);
            }
        });

        sidebar.getChildren().addAll(homeButton, inventoryButton, usersButton, transactionsButton);
        return sidebar;
    }

    private Image loadImageSafe(String path) {
        try {
            Image img = new Image(getClass().getResourceAsStream(path));
            if (img != null && img.isError()) {
                System.err.println("Error al cargar imagen (isError=true): " + path + " - " + (img.getException() != null ? img.getException().getMessage() : "Unknown"));
                return null;
            }
            return img;
        } catch (Exception e) {
            System.err.println("Excepción al cargar imagen: " + path + " - " + e.getMessage());
            return null;
        }
    }

    private Button createSidebarButton(String text, Image image, Runnable action) {
        Button button = new Button(text);
        if (image != null) {
            ImageView icon = new ImageView(image);
            icon.setFitWidth(20);
            icon.setFitHeight(20);
            button.setGraphic(icon);
        }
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


