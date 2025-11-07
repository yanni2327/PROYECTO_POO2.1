package com.miapp.datos; // O donde pongas tus modelos

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class VentaItemTemporal {
    private int itemId; // ID del producto en la tabla inventario
    private String nombreProducto;
    private int cantidadVendida;
    private double precioUnitarioVenta;
    private double subtotal;

    public VentaItemTemporal(int itemId, String nombreProducto, int cantidadVendida, double precioUnitarioVenta) {
        this.itemId = itemId;
        this.nombreProducto = nombreProducto;
        this.cantidadVendida = cantidadVendida;
        this.precioUnitarioVenta = precioUnitarioVenta;
        this.subtotal = cantidadVendida * precioUnitarioVenta;
    }

    // Getters (y Setters si permites modificar en el carrito, ej. cantidad)
    public int getItemId() { return itemId; }
    public String getNombreProducto() { return nombreProducto; }
    public int getCantidadVendida() { return cantidadVendida; }
    public void setCantidadVendida(int cantidadVendida) { // Si permites cambiar cantidad
        this.cantidadVendida = cantidadVendida;
        this.subtotal = this.cantidadVendida * this.precioUnitarioVenta;
    }
    public double getPrecioUnitarioVenta() { return precioUnitarioVenta; }
    public double getSubtotal() { return subtotal; }

    // Para mostrar en la TableView (necesitas PropertyValueFactory compatibles)
    public String getNombreProductoProperty() { return nombreProducto; }
    public Integer getCantidadVendidaProperty() { return cantidadVendida; }
    public Double getPrecioUnitarioVentaProperty() { return precioUnitarioVenta; }
    public Double getSubtotalProperty() { return subtotal; }

    // Este código generalmente va dentro de la clase TransactionsView.java

public static class Transaction {
    
      
        private int items;
       
        private String customer;
        private String type;
        private int idVenta;
        private String fechaVenta;
        private String productoNombre;
        private String clienteNombre;
        private String precioUnitario;
        private String tipoPago;
        private String precioTotalLinea;
        
        
    private final SimpleIntegerProperty id;
    private final SimpleStringProperty date;
    private final SimpleStringProperty product;
    private final SimpleIntegerProperty quantity; // Cantidad vendida
    private final SimpleStringProperty price; // Precio unitario
    private final SimpleStringProperty client;
    private final SimpleStringProperty paymentType;
    private final SimpleStringProperty priceTotal; // Precio total de la línea

    public Transaction(int items, String costumer, String type, int id, String date, String product, int quantity, String price, String client, String paymentType, String priceTotal, int idVenta, String fechaVenta, String productoNombre, int itemsVendidos, String precioUnitario, String clienteNombre, String tipoPago, String precioTotalLinea) {
        this.items = items;
        this.customer = costumer;
        this.type = type;
        this.id = new SimpleIntegerProperty(id);
        this.date = new SimpleStringProperty(date);
        this.product = new SimpleStringProperty(product);
        this.quantity = new SimpleIntegerProperty(itemsVendidos); // Use itemsVendidos instead of quantity
        this.price = new SimpleStringProperty(precioUnitario); // Use precioUnitario instead of price
        this.client = new SimpleStringProperty(clienteNombre); // Use clienteNombre instead of client
        this.paymentType = new SimpleStringProperty(tipoPago); // Use tipoPago instead of paymentType
        this.priceTotal = new SimpleStringProperty(priceTotal); // Use priceTotal instead of priceTotalLinea
        this.idVenta = idVenta;
        this.fechaVenta = fechaVenta;
        this.productoNombre = productoNombre;
    }
       
                      
      

    // --- Getters para las propiedades de JavaFX (necesarios para la tabla) ---
    public int getItems() {
        return items;
    }
    public String getCustomer() {
        return customer;
    }
   public String getType() {
        return type;
    }       
    public SimpleIntegerProperty idProperty() { return id; }
    public SimpleStringProperty dateProperty() { return date; }
    public SimpleStringProperty productProperty() { return product; }
    public SimpleIntegerProperty quantityProperty() { return quantity; }
    public SimpleStringProperty priceProperty() { return price; }
    public SimpleStringProperty clientProperty() { return client; }
    public SimpleStringProperty paymentTypeProperty() { return paymentType; }
    public SimpleStringProperty priceTotalProperty() { return priceTotal; }
    
    // --- Getters para los valores (los que causaban el error) ---
    public int getId() { return id.get(); }
    public String getDate() { return date.get(); }
    public String getProduct() { return product.get(); }
    public int getQuantity() { return quantity.get(); }
    public String getPrice() { return price.get(); }
    public String getClient() { return client.get(); }
    public String getPaymentType() { return paymentType.get(); }
    public String getPriceTotal() { return priceTotal.get(); }
    public int getIdVenta() { return idVenta; }
    public String getFechaVenta() { return fechaVenta; }
    public String getProductoNombre() { return productoNombre; }
    public int getItemsVendidos() { return quantity.get(); }
    public String getPrecioUnitario() { return price.get(); }
    public String getClienteNombre() { return client.get(); }
    public String getTipoPago() { return paymentType.get(); }
    public String getPrecioTotalLinea() { return priceTotal.get(); }
    public void setItems(int items) {
        this.items = items;
    }
    public void setCustomer(String customer) {
        this.customer = customer;
    }
    public void setType(String type) {
        this.type = type;
    }
    
}

}