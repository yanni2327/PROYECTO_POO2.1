package com.miapp.datos;

public class Item {
    // ✅ Campos que SÍ existen en tu BD
    private int id;                    // BD: id
    private String nombre;             // BD: nombre  
    private int cantidad;              // BD: cantidad
    private double precioDistribuidor; // BD: precio_distribuidor
    private double precioPublico;      // BD: precio_publico
    
    // ✅ Campos extra para la aplicación (NO van a BD)
    private String distributor = "General";
    private String type = "Product";
    private String state = "available";

    // Constructor vacío
    public Item() {}

    // Constructor con los campos de BD
    public Item(String nombre, int cantidad, double precioDistribuidor, double precioPublico) {
        this.nombre = nombre;
        this.cantidad = cantidad;
        this.precioDistribuidor = precioDistribuidor;
        this.precioPublico = precioPublico;
    }

    // Constructor completo con ID (para cargar desde BD)
    public Item(int id, String nombre, int cantidad, double precioDistribuidor, double precioPublico) {
        this.id = id;
        this.nombre = nombre;
        this.cantidad = cantidad;
        this.precioDistribuidor = precioDistribuidor;
        this.precioPublico = precioPublico;
    }

    // ✅ Getters que coinciden con tu ItemDAO
    public int getId() { return id; }
    public String getProduct() { return nombre; }           // ← Mantiene compatibilidad con tu ItemDAO
    public int getItems() { return cantidad; }              // ← Mantiene compatibilidad con tu ItemDAO
    public String getDistributorPrice() { return String.valueOf(precioDistribuidor); } // ← Para compatibilidad
    public String getPrice() { return String.valueOf(precioPublico); }                // ← Para compatibilidad
    public String getDistributor() { return distributor; }
    public String getType() { return type; }
    public String getState() { return state; }

    // ✅ Setters que coinciden con tu ItemDAO
    public void setId(int id) { this.id = id; }
    public void setProduct(String nombre) { this.nombre = nombre; }
    public void setItems(int cantidad) { this.cantidad = cantidad; }
    public void setDistributorPrice(String precio) { this.precioDistribuidor = Double.parseDouble(precio); }
    public void setPrice(String precio) { this.precioPublico = Double.parseDouble(precio); }
    public void setDistributor(String distributor) { this.distributor = distributor; }
    public void setType(String type) { this.type = type; }
    public void setState(String state) { this.state = state; }

    // ✅ Getters adicionales para acceso directo
    public String getNombre() { return nombre; }
    public int getCantidad() { return cantidad; }
    public double getPrecioDistribuidor() { return precioDistribuidor; }
    public double getPrecioPublico() { return precioPublico; }

    @Override
    public String toString() {
        return "Item{" +
               "id=" + id +
               ", nombre='" + nombre + '\'' +
               ", cantidad=" + cantidad +
               ", precioDistribuidor=" + precioDistribuidor +
               ", precioPublico=" + precioPublico +
               '}';
    }
}
