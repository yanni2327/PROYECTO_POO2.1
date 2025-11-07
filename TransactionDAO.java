package com.miapp.operaciones;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.miapp.datos.VentaItemTemporal;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class TransactionDAO {

    public static class Transaction {
        private int id;
        private String date;
        private String product;
        private int items;
        private String price;
        private String customer;
        private String type;
        private String priceTotal;
        
        public Transaction(int id, String date, String product, int items, String price, String customer, String type, String priceTotal) {
            this.id = id;
            this.date = date;
            this.product = product;
            this.items = items;
            this.price = price;
            this.customer = customer;
            this.type = type;
            this.priceTotal = priceTotal;
        }

        public int getId() { return id; }
        public String getDate() { return date; }
        public String getProduct() { return product; }
        public int getItems() { return items; }
        public String getPrice() { return price; }
        public String getCustomer() { return customer; }
        public String getType() { return type; }
        public String getPriceTotal() { return priceTotal; }
    }

    public ObservableList<Transaction> getAllTransactions() {
    ObservableList<Transaction> transactionsList = FXCollections.observableArrayList();
    
    String sql = "SELECT h.id_venta, h.fecha_venta, " +
                 "COALESCE(p.nombre, CONCAT('Producto ', h.producto_id)) AS producto_nombre, " +
                 "COALESCE(c.nombre, 'Cliente') AS cliente_nombre, " +
                 "h.items_vendidos, h.precio_unitario, h.tipo_pago, h.precio_total_linea " +
                 "FROM historial_ventas h " +
                 "LEFT JOIN productos p ON h.producto_id = p.id " +
                 "LEFT JOIN clientes c ON h.cliente_id = c.id " +
                 "ORDER BY h.fecha_venta DESC, h.id_venta DESC";

    System.out.println("🔍 Ejecutando query para cargar historial de ventas...");

    try (Connection conn = ConexionMySQL.conectar();
         Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(sql)) {

        int count = 0;
        while (rs.next()) {
            Transaction tx = new Transaction(
                rs.getInt("id_venta"),
                rs.getString("fecha_venta"),
                rs.getString("producto_nombre"),
                rs.getInt("items_vendidos"),
                String.format(java.util.Locale.US, "%.2f", rs.getDouble("precio_unitario")),
                rs.getString("cliente_nombre"),
                rs.getString("tipo_pago"),
                String.format(java.util.Locale.US, "%.2f", rs.getDouble("precio_total_linea"))
            );
            transactionsList.add(tx);
            count++;
        }
        
        System.out.println("✅ " + count + " transacciones cargadas desde la base de datos.");

    } catch (SQLException e) {
        System.err.println("❌ Error en getAllTransactions: " + e.getMessage());
        e.printStackTrace();
    }
    
    return transactionsList;
}


   public boolean guardarVentaMultiple(ObservableList<VentaItemTemporal> itemsEnCarrito, String customerName, String paymentType, String usuarioVenta) {
    Connection conn = null;
    System.out.println("\n--- INICIANDO TRANSACCIÓN DE VENTA ---");
    try {
        conn = ConexionMySQL.conectar();
        conn.setAutoCommit(false);
        System.out.println("[DEBUG] Conexión establecida. AutoCommit a false.");

        int usuarioId = getUserId(conn, usuarioVenta);
        int clienteId = getOrCreateCustomerId(conn, customerName);
        System.out.println("[DEBUG] ID de Usuario: " + usuarioId + ", ID de Cliente: " + clienteId);

        int idVentaUnico = (int) (System.currentTimeMillis() % 1000000000);
        System.out.println("[DEBUG] ID de Venta generado: " + idVentaUnico);

        for (VentaItemTemporal itemVendido : itemsEnCarrito) {
            System.out.println("\n  Procesando item: " + itemVendido.getNombreProducto());
            System.out.println("  > ID de Producto a vender: " + itemVendido.getItemId());
            System.out.println("  > Cantidad a vender: " + itemVendido.getCantidadVendida());

            // 1. Guardar en historial_ventas
            String sqlVenta = "INSERT INTO historial_ventas (id_venta, fecha_venta, producto_id, cliente_id, usuario_id, items_vendidos, precio_unitario, tipo_pago, precio_total_linea) VALUES (?, NOW(), ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmtVenta = conn.prepareStatement(sqlVenta)) {
                pstmtVenta.setInt(1, idVentaUnico);
                pstmtVenta.setInt(2, itemVendido.getItemId());
                pstmtVenta.setInt(3, clienteId);
                pstmtVenta.setInt(4, usuarioId);
                pstmtVenta.setInt(5, itemVendido.getCantidadVendida());
                pstmtVenta.setDouble(6, itemVendido.getPrecioUnitarioVenta());
                pstmtVenta.setString(7, paymentType);
                pstmtVenta.setDouble(8, itemVendido.getSubtotal());
                pstmtVenta.executeUpdate();
                System.out.println("  > Registro en historial_ventas: OK");
            }

            // 2. Actualizar stock en la tabla productos
            String sqlStock = "UPDATE productos SET cantidad = cantidad - ? WHERE id = ?";
            System.out.println("  > Query de stock: " + sqlStock);
            try (PreparedStatement pstmtStock = conn.prepareStatement(sqlStock)) {
                pstmtStock.setInt(1, itemVendido.getCantidadVendida());
                pstmtStock.setInt(2, itemVendido.getItemId());
                int rowsAffected = pstmtStock.executeUpdate();
                
                System.out.println("  > Filas afectadas por la actualización de stock: " + rowsAffected);
                if (rowsAffected == 0) {
                    // Esta es la causa más probable del error.
                    throw new SQLException("¡CRÍTICO! No se actualizó el stock para el producto ID: " + itemVendido.getItemId() + ". La venta se cancelará.");
                }
            }
        }

        conn.commit();
        System.out.println("\n[SUCCESS] Transacción completada (COMMIT realizado).");
        System.out.println("--- FIN DE TRANSACCIÓN DE VENTA ---\n");
        return true;

    } catch (SQLException e) {
        System.err.println("\n[ERROR] Ocurrió un error en la transacción. Realizando ROLLBACK.");
        System.err.println("        Causa: " + e.getMessage());
        e.printStackTrace();
        try {
            if (conn != null) {
                conn.rollback();
                System.err.println("[ROLLBACK] La transacción ha sido revertida.");
            }
        } catch (SQLException ex) {
            System.err.println("[ERROR CRÍTICO] Fallo al intentar revertir la transacción: " + ex.getMessage());
        }
        System.out.println("--- FIN DE TRANSACCIÓN DE Venta (CON ERROR) ---\n");
        return false;
    } finally {
        try {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
                System.out.println("[DEBUG] Conexión cerrada.");
            }
        } catch (SQLException e) {
            System.err.println("[ERROR] No se pudo cerrar la conexión: " + e.getMessage());
        }
    }
}




    private int getUserId(Connection conn, String usuarioNombre) throws SQLException {
        String sql = "SELECT id_usuario FROM usuarios WHERE nombre = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, usuarioNombre);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id_usuario");
            }
        }
        return 1;
    }

    private int getOrCreateCustomerId(Connection conn, String customerName) throws SQLException {
        if (customerName == null || customerName.trim().isEmpty()) {
            return 1;
        }
        String sqlSelect = "SELECT id FROM clientes WHERE nombre = ?";
        try (PreparedStatement pstmtSelect = conn.prepareStatement(sqlSelect)) {
            pstmtSelect.setString(1, customerName);
            ResultSet rs = pstmtSelect.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        }

        String sqlInsert = "INSERT INTO clientes (nombre) VALUES (?)";
        try (PreparedStatement pstmtInsert = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
            pstmtInsert.setString(1, customerName);
            pstmtInsert.executeUpdate();
            ResultSet generatedKeys = pstmtInsert.getGeneratedKeys();
            if (generatedKeys.next()) {
                return generatedKeys.getInt(1);
            }
        }
        throw new SQLException("No se pudo obtener o crear el ID del cliente.");
    }
}




