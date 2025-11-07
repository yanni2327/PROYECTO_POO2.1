package com.miapp.vista;

import java.util.Optional;
import java.util.function.Predicate;

import com.miapp.datos.Item;
import com.miapp.operaciones.AddProductView;
import com.miapp.operaciones.ItemDAO;
    
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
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
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class InventoryView {

    // --- Atributos de la clase ---
    private TableView<Item> inventoryTable;
    private Rectangle underline;
    private StackPane tabsStackPane;
    private Label allItemsTabLabel;
    private Label missingItemsTabLabel;
    private ItemDAO itemDAO;
    private ObservableList<Item> masterItemList;
    private Label currentActiveTabLabel;
    private String currentUserInInventory;
    
    // Atributos para la barra de título
    private double xOffset = 0;
    private double yOffset = 0;
    private boolean isMaximized = false;
    
    /**
     * Método principal que construye y muestra la vista de Inventario.
     */
    public void mostrarVista(Stage primaryStage, String usuario) {
        this.currentUserInInventory = usuario;
        this.itemDAO = new ItemDAO();
        
        // Inicializar la lista observable VACÍA primero
        this.masterItemList = FXCollections.observableArrayList();

        // 1. Barra de Título Personalizada
        HBox titleBar = createCustomTitleBar(primaryStage, "CeluCenter - Inventory");

        // 2. Contenido Principal
        VBox sidebar = crearSidebar(primaryStage, usuario);
        VBox inventoryContent = createInventoryContent(primaryStage);
        
        HBox mainContent = new HBox(sidebar, inventoryContent);
        HBox.setHgrow(inventoryContent, Priority.ALWAYS);

        // 3. Layout Final
        VBox finalLayout = new VBox(titleBar, mainContent);
        VBox.setVgrow(mainContent, Priority.ALWAYS);

        // Configuración y muestra de la escena
        double sceneWidth = (primaryStage.getScene() != null) ? primaryStage.getScene().getWidth() : 1000;
        double sceneHeight = (primaryStage.getScene() != null) ? primaryStage.getScene().getHeight() : 650;
        
        Scene inventoryScene = new Scene(finalLayout, sceneWidth, sceneHeight);
        
        // NO cargar CSS para evitar conflictos - aplicaremos estilos inline
        System.out.println("⚠ CSS deshabilitado - usando estilos inline");
        
        primaryStage.setScene(inventoryScene);
        primaryStage.setTitle("Inventory");
        
        // IMPORTANTE: Cargar datos DESPUÉS de que la UI esté completamente construida
        Platform.runLater(() -> refreshInventoryTable());
    }

    /**
     * Crea el panel principal del inventario con la tabla y controles.
     */
    private VBox createInventoryContent(Stage primaryStage) {
        Label inventoryTitleLabel = new Label("Inventory");
        inventoryTitleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        // Pestañas
        setupTabs();

        // Tabla de inventario
        setupInventoryTable();

        Button newStockButton = new Button("+ New Stock");
        newStockButton.setStyle("-fx-background-color: #73d16b; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15;");
        newStockButton.setCursor(Cursor.HAND);
        newStockButton.setOnAction(event -> {
            AddProductView addProductView = new AddProductView();
            addProductView.mostrarVista(primaryStage, this.currentUserInInventory, this::refreshInventoryTable);
        });

        Region spacer = new Region(); 
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox buttonBox = new HBox(spacer, newStockButton);
        buttonBox.setPadding(new Insets(0,0,10,0));

        VBox inventoryContent = new VBox(15, inventoryTitleLabel, tabsStackPane, inventoryTable, buttonBox);
        inventoryContent.setPadding(new Insets(20, 30, 20, 30));
        
        HBox.setHgrow(inventoryContent, Priority.ALWAYS);
        
        return inventoryContent;
    }
    
    /**
     * Configura las pestañas "All" y "Missing".
     */
    private void setupTabs() {
        allItemsTabLabel = new Label("All");
        missingItemsTabLabel = new Label("Missing");

        final String activeTabStyle = "-fx-font-family: Arial; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: black;";
        final String inactiveTabStyle = "-fx-font-family: Arial; -fx-font-weight: normal; -fx-font-size: 14px; -fx-text-fill: black;";
        allItemsTabLabel.setStyle(activeTabStyle);
        missingItemsTabLabel.setStyle(inactiveTabStyle);
        currentActiveTabLabel = allItemsTabLabel;

        HBox tabLabelsHBox = new HBox(20, allItemsTabLabel, missingItemsTabLabel);
        tabLabelsHBox.setAlignment(Pos.CENTER_LEFT);

        underline = new Rectangle(0, 2, Color.BLACK);
        
        tabsStackPane = new StackPane(tabLabelsHBox, underline);
        StackPane.setAlignment(underline, Pos.BOTTOM_LEFT);

        // NO llamar selectTab aquí todavía - esperar a que los datos estén cargados
        allItemsTabLabel.setOnMouseClicked(event -> selectTab(allItemsTabLabel));
        missingItemsTabLabel.setOnMouseClicked(event -> selectTab(missingItemsTabLabel));
    }

    /**
     * Configura la TableView del inventario con sus columnas.
     */
    private void setupInventoryTable() {
        inventoryTable = new TableView<>();
        VBox.setVgrow(inventoryTable, Priority.ALWAYS);
        
        // Estilo base de la tabla (SIN CSS externo)
        inventoryTable.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #E5E7EB;" +
            "-fx-border-width: 1px;" +
            "-fx-border-radius: 8px;"
        );
        
        inventoryTable.setEditable(false);
        inventoryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // --- Columnas de Acciones ---
        TableColumn<Item, Void> editColumn = createActionColumn("Edit", "/images/logo_lapiz.png", this::handleEditAction);
        editColumn.setMinWidth(60);
        editColumn.setMaxWidth(60);
        
        TableColumn<Item, Void> deleteColumn = createActionColumn("Del", "/images/logo_papelera.png", this::handleDeleteAction);
        deleteColumn.setMinWidth(60);
        deleteColumn.setMaxWidth(60);

        // --- Columnas de Datos ---
        
        // Columna Producto
        TableColumn<Item, String> productColumn = new TableColumn<>("Product");
        productColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getProduct()));
        productColumn.setMinWidth(150);
        productColumn.setCellFactory(column -> {
            TableCell<Item, String> cell = new TableCell<Item, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setStyle("");
                    } else {
                        setText(item);
                        setStyle("-fx-text-fill: BLACK; -fx-font-size: 14px; -fx-padding: 10px;");
                    }
                }
            };
            return cell;
        });

        // Columna Cantidad
        TableColumn<Item, String> cantidadColumn = new TableColumn<>("Cantidad");
        cantidadColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(String.valueOf(cellData.getValue().getCantidad())));
        cantidadColumn.setMinWidth(100);
        cantidadColumn.setCellFactory(column -> {
            TableCell<Item, String> cell = new TableCell<Item, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setStyle("");
                    } else {
                        setText(item);
                        setStyle("-fx-text-fill: BLACK; -fx-font-size: 14px; -fx-padding: 10px; -fx-alignment: CENTER;");
                    }
                }
            };
            cell.setAlignment(Pos.CENTER);
            return cell;
        });

        // Columna Precio Distribuidor
        TableColumn<Item, String> distributorPriceColumn = new TableColumn<>("Distributor Price");
        distributorPriceColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(String.format("$%.2f", cellData.getValue().getPrecioDistribuidor())));
        distributorPriceColumn.setMinWidth(120);
        distributorPriceColumn.setCellFactory(column -> {
            TableCell<Item, String> cell = new TableCell<Item, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setStyle("");
                    } else {
                        setText(item);
                        setStyle("-fx-text-fill: BLACK; -fx-font-size: 14px; -fx-padding: 10px;");
                    }
                }
            };
            return cell;
        });

        // Columna Distribuidor
        TableColumn<Item, String> distributorColumn = new TableColumn<>("Distributor");
        distributorColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDistributor()));
        distributorColumn.setMinWidth(120);
        distributorColumn.setCellFactory(column -> {
            TableCell<Item, String> cell = new TableCell<Item, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setStyle("");
                    } else {
                        setText(item);
                        setStyle("-fx-text-fill: BLACK; -fx-font-size: 14px; -fx-padding: 10px;");
                    }
                }
            };
            return cell;
        });

        // Columna Precio Público
        TableColumn<Item, String> priceColumn = new TableColumn<>("Price");
        priceColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(String.format("$%.2f", cellData.getValue().getPrecioPublico())));
        priceColumn.setMinWidth(100);
        priceColumn.setCellFactory(column -> {
            TableCell<Item, String> cell = new TableCell<Item, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setStyle("");
                    } else {
                        setText(item);
                        setStyle("-fx-text-fill: BLACK; -fx-font-size: 14px; -fx-padding: 10px;");
                    }
                }
            };
            return cell;
        });

        // Columna Tipo
        TableColumn<Item, String> typeColumn = new TableColumn<>("Type");
        typeColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getType()));
        typeColumn.setMinWidth(100);
        typeColumn.setCellFactory(column -> {
            TableCell<Item, String> cell = new TableCell<Item, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setStyle("");
                    } else {
                        setText(item);
                        setStyle("-fx-text-fill: BLACK; -fx-font-size: 14px; -fx-padding: 10px;");
                    }
                }
            };
            return cell;
        });

        // Columna Estado
        TableColumn<Item, String> stateColumn = new TableColumn<>("State");
        stateColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getState()));
        stateColumn.setMinWidth(100);
        stateColumn.setCellFactory(column -> {
            TableCell<Item, String> cell = new TableCell<Item, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setStyle("");
                    } else {
                        setText(item);
                        setStyle("-fx-text-fill: BLACK; -fx-font-size: 14px; -fx-padding: 10px;");
                    }
                }
            };
            return cell;
        });

        // --- Añadir todas las columnas a la tabla ---
        inventoryTable.getColumns().clear();
        inventoryTable.getColumns().addAll(
            editColumn, deleteColumn, productColumn, cantidadColumn, 
            distributorPriceColumn, distributorColumn, priceColumn, 
            typeColumn, stateColumn
        );
        
        // Placeholder
        Label placeholderLabel = new Label("No hay productos en el inventario");
        placeholderLabel.setStyle("-fx-text-fill: BLACK; -fx-font-size: 14px;");
        inventoryTable.setPlaceholder(placeholderLabel);
        
        System.out.println("✓ Tabla configurada con " + inventoryTable.getColumns().size() + " columnas");
    }
    
    /**
     * Crea una celda de texto personalizada con estilo forzado
     */
    private TableCell<Item, String> createTextCell() {
        return new TableCell<Item, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("");
                } else {
                    setText(item);
                    setGraphic(null);
                    // Forzar el estilo del texto
                    setStyle("-fx-text-fill: BLACK; -fx-font-size: 14px; -fx-padding: 10px;");
                }
            }
        };
    }
    
    // --- Métodos de Ayuda para la Barra de Título y Sidebar ---
    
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

        Button homeButton = createSidebarButton("Home", "/images/logo1.png", () -> {
            MainView mainView = new MainView();
            VBox homePane = mainView.crearHome(this.currentUserInInventory, primaryStage);
            primaryStage.getScene().setRoot(homePane);
        });
        Button inventoryButton = createSidebarButton("Inventory", "/images/logo2.png", () -> {
            mostrarVista(primaryStage, this.currentUserInInventory);
        });
        Button usersButton = createSidebarButton("Users", "/images/logo3.png", () -> {
            new UsersView().mostrarVista(primaryStage, this.currentUserInInventory);
        });
        Button transactionsButton = createSidebarButton("Transactions", "/images/logo4.png", () -> {
            new TransactionsView().mostrarVista(primaryStage, this.currentUserInInventory);
        });
        
        // Marcar el botón de inventario como activo con estilo inline
        inventoryButton.setStyle(
            "-fx-background-color: #F0FDF4;" +
            "-fx-text-fill: #166534;" +
            "-fx-alignment: center-left;" +
            "-fx-padding: 0 0 0 20;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;"
        );
        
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
            System.err.println("Error cargando ícono: " + imagePath); 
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

    // --- MÉTODOS DE ACCIÓN PARA LA TABLA ---
    
    private void handleEditAction(Item item) {
        Stage stage = (Stage) inventoryTable.getScene().getWindow();
        AddProductView addProductView = new AddProductView();
        addProductView.mostrarVista(stage, currentUserInInventory, item, this::refreshInventoryTable);
    }
    
    private void handleDeleteAction(Item item) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Eliminación");
        alert.setHeaderText("¿Eliminar permanentemente el producto '" + item.getProduct() + "'?");
        alert.setContentText("Esta acción no se puede deshacer.");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean deleted = itemDAO.deleteItem(item.getId());
            if (deleted) {
                mostrarAlerta("Eliminado", "Producto eliminado correctamente.", AlertType.INFORMATION);
                refreshInventoryTable();
            } else {
                mostrarAlerta("Error", "No se pudo eliminar el producto.", AlertType.ERROR);
            }
        }
    }

    private TableColumn<Item, Void> createActionColumn(String title, String iconPath, java.util.function.Consumer<Item> action) {
        TableColumn<Item, Void> column = new TableColumn<>(title);
        column.setPrefWidth(60); 
        column.setResizable(false); 
        column.setSortable(false);
        column.setCellFactory(param -> new TableCell<Item, Void>() {
            private final Button actionButton = new Button();
            {
                try {
                    ImageView icon = new ImageView(new Image(getClass().getResourceAsStream(iconPath)));
                    icon.setFitWidth(16); 
                    icon.setFitHeight(16);
                    actionButton.setGraphic(icon);
                    actionButton.setStyle("-fx-background-color: transparent; -fx-padding: 3;");
                    actionButton.setCursor(Cursor.HAND);
                    actionButton.setOnAction(event -> {
                        Item item = getTableView().getItems().get(getIndex());
                        action.accept(item);
                    });
                } catch (Exception e) { 
                    e.printStackTrace(); 
                }
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : actionButton);
                setAlignment(Pos.CENTER);
            }
        });
        return column;
    }
    
    // --- LÓGICA DE ACTUALIZACIÓN Y FILTRADO ---
    
    public void refreshInventoryTable() {
        try {
            var itemsFromDB = itemDAO.getInventoryItems();
            
            if (itemsFromDB != null && !itemsFromDB.isEmpty()) {
                masterItemList.setAll(itemsFromDB);
                actualizarTablaSegunTabSeleccionada();
                
                // Actualizar el subrayado de la pestaña
                Platform.runLater(() -> {
                    if (currentActiveTabLabel != null) {
                        Point2D labelOrigin = currentActiveTabLabel.localToParent(0, 0);
                        underline.setTranslateX(labelOrigin.getX());
                        underline.setWidth(currentActiveTabLabel.getWidth());
                    }
                });
            } else {
                masterItemList.clear();
                inventoryTable.setItems(FXCollections.observableArrayList());
            }
        } catch (Exception e) {
            System.err.println("Error en refreshInventoryTable: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void selectTab(Label selectedLabel) {
        if (selectedLabel == null) return;
        currentActiveTabLabel = selectedLabel;
        
        final String activeTabStyle = "-fx-font-family: Arial; -fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: black;";
        final String inactiveTabStyle = "-fx-font-family: Arial; -fx-font-weight: normal; -fx-font-size: 14px; -fx-text-fill: black;";
        allItemsTabLabel.setStyle(selectedLabel == allItemsTabLabel ? activeTabStyle : inactiveTabStyle);
        missingItemsTabLabel.setStyle(selectedLabel == missingItemsTabLabel ? activeTabStyle : inactiveTabStyle);

        actualizarTablaSegunTabSeleccionada();

        Platform.runLater(() -> {
            Point2D labelOrigin = selectedLabel.localToParent(0, 0);
            underline.setTranslateX(labelOrigin.getX());
            underline.setWidth(selectedLabel.getWidth());
        });
    }

    private void actualizarTablaSegunTabSeleccionada() {
        Predicate<Item> predicate;
        
        if (currentActiveTabLabel == allItemsTabLabel) {
            // Pestaña "All" - mostrar items con cantidad > 0
            predicate = item -> item.getCantidad() > 0;
        } else {
            // Pestaña "Missing" - mostrar items con cantidad <= 0
            predicate = item -> item.getCantidad() <= 0;
        }

        actualizarTablaConFiltro(predicate);
    }
    
    private void actualizarTablaConFiltro(Predicate<Item> predicate) {
        if (masterItemList == null || masterItemList.isEmpty()) {
            inventoryTable.setItems(FXCollections.observableArrayList());
            return;
        }
        
        FilteredList<Item> filteredData = new FilteredList<>(masterItemList, predicate);
        
        // Forzar refresh de la tabla
        inventoryTable.setItems(null);
        inventoryTable.layout();
        inventoryTable.setItems(filteredData);
    }
    
    private void mostrarAlerta(String titulo, String mensaje, AlertType tipoAlerta) {
        Alert alert = new Alert(tipoAlerta);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}