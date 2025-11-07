package com.miapp.operaciones;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.miapp.datos.Item;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class ItemDAO {

    /**
     * Obtiene todos los productos para la vista de inventario.
     * La cantidad de stock se lee directamente de la tabla 'productos'.
     */
    public ObservableList<Item> getInventoryItems() {
        ObservableList<Item> items = FXCollections.observableArrayList();
        
        // Consulta simplificada: lee directamente de 'productos'.
        String sql = "SELECT id, nombre, cantidad, precio_distribuidor, precio_publico FROM productos";

        try (Connection conn = ConexionMySQL.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                // Se usa el constructor de 5 parámetros de tu clase Item.
                items.add(new Item(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getInt("cantidad"), // <-- Fuente de verdad única para el stock.
                    rs.getDouble("precio_distribuidor"),
                    rs.getDouble("precio_publico")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }

    /**
     * Agrega un nuevo producto a la tabla 'productos' y su registro de metadatos en 'inventario'.
     * La cantidad de stock solo se gestiona en 'productos'.
     */
    public boolean addItem(Item item) {
        String sqlProducto = "INSERT INTO productos (nombre, cantidad, precio_distribuidor, precio_publico) VALUES (?, ?, ?, ?)";
        // La consulta a 'inventario' ya NO incluye la columna 'items'.
        String sqlInventario = "INSERT INTO inventario (producto_id, distribuidor_id, precio_distribuidor, precio_venta, tipo, estado) VALUES (?, 1, ?, ?, 'Product', ?)";
        
        Connection conn = null;
        try {
            conn = ConexionMySQL.conectar();
            conn.setAutoCommit(false); // Iniciar transacción

            int nuevoId = -1;
            // 1. Insertar en la tabla 'productos' con la cantidad inicial.
            try (PreparedStatement pstmtProducto = conn.prepareStatement(sqlProducto, Statement.RETURN_GENERATED_KEYS)) {
                pstmtProducto.setString(1, item.getProduct());
                pstmtProducto.setInt(2, item.getItems()); // Usa getItems() para la cantidad.
                pstmtProducto.setDouble(3, Double.parseDouble(item.getDistributorPrice().replace(",", ".")));
                pstmtProducto.setDouble(4, Double.parseDouble(item.getPrice().replace(",", ".")));

                if (pstmtProducto.executeUpdate() > 0) {
                    try (ResultSet generatedKeys = pstmtProducto.getGeneratedKeys()) {
                        if (generatedKeys.next()) nuevoId = generatedKeys.getInt(1);
                    }
                }
            }

            if (nuevoId == -1) throw new SQLException("Fallo al crear el producto, no se generó ID.");

            // 2. Insertar en la tabla 'inventario' solo los metadatos.
            try (PreparedStatement pstmtInventario = conn.prepareStatement(sqlInventario)) {
                pstmtInventario.setInt(1, nuevoId);
                pstmtInventario.setDouble(2, Double.parseDouble(item.getDistributorPrice().replace(",", ".")));
                pstmtInventario.setDouble(3, Double.parseDouble(item.getPrice().replace(",", ".")));
                pstmtInventario.setString(4, item.getItems() > 0 ? "available" : "missing");

                pstmtInventario.executeUpdate();
            }
            
            conn.commit(); // Confirmar transacción si todo fue exitoso.
            System.out.println("✅ Producto y registro de inventario agregados. ID: " + nuevoId);
            return true;

        } catch (SQLException | NumberFormatException e) {
            System.out.println("❌ Error en addItem, revirtiendo: " + e.getMessage());
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { e.printStackTrace(); }
            e.printStackTrace();
            return false;
        } finally {
            try { if (conn != null) { conn.setAutoCommit(true); conn.close(); } } catch (SQLException e) { e.printStackTrace(); }
        }
    }
    
    /**
     * Elimina un producto. La llave foránea con ON DELETE CASCADE se encargará de 'inventario'.
     */
    public boolean deleteItem(int productoId) {
        String sqlProducto = "DELETE FROM productos WHERE id = ?";
        
        try (Connection conn = ConexionMySQL.conectar();
             PreparedStatement pstmtProducto = conn.prepareStatement(sqlProducto)) {
             
            pstmtProducto.setInt(1, productoId);
            if (pstmtProducto.executeUpdate() > 0) {
                System.out.println("✅ Producto ID " + productoId + " eliminado. El registro de inventario se elimina en cascada.");
                return true;
            }
            return false;
            
        } catch (SQLException e) {
            System.out.println("❌ Error en deleteItem: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Actualiza los datos de un producto, incluyendo su stock en la tabla 'productos'.
     */
    public boolean updateItem(Item item) {
        if (item.getId() == 0) return false;
        
        String sqlProducto = "UPDATE productos SET nombre = ?, precio_distribuidor = ?, precio_publico = ?, cantidad = ? WHERE id = ?";

        try (Connection conn = ConexionMySQL.conectar();
             PreparedStatement pstmtProducto = conn.prepareStatement(sqlProducto)) {
             
            pstmtProducto.setString(1, item.getProduct());
            pstmtProducto.setDouble(2, Double.parseDouble(item.getDistributorPrice().replace(",", ".")));
            pstmtProducto.setDouble(3, Double.parseDouble(item.getPrice().replace(",", ".")));
            pstmtProducto.setInt(4, item.getItems());
            pstmtProducto.setInt(5, item.getId());
            
            int rowsAffected = pstmtProducto.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Producto ID " + item.getId() + " actualizado.");
                return true;
            }
            return false;

        } catch (SQLException | NumberFormatException e) {
            System.out.println("❌ Error en updateItem: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Busca un producto por su nombre y obtiene sus datos, incluyendo el stock desde 'productos.cantidad'.
     */
    public Item getItemByName(String productName) {
        Item item = null;
        String sql = "SELECT id, nombre, cantidad, precio_distribuidor, precio_publico FROM productos WHERE nombre = ?";

        try (Connection conn = ConexionMySQL.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, productName);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                item = new Item(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getInt("cantidad"), // <-- Stock correcto.
                    rs.getDouble("precio_distribuidor"),
                    rs.getDouble("precio_publico")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return item;
    }
}
