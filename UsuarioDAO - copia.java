package com.miapp.operaciones;

import java.sql.Connection; // Asegúrate de importar tu clase User
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.miapp.datos.User;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class UsuarioDAO {

    /**
     * Valida un usuario y contraseña contra la tabla 'usuarios'.
     * @param email El email ingresado por el usuario para el login.
     * @param password La contraseña ingresada.
     * @return true si el email y contraseña son válidos, false en caso contrario.
     */
    public boolean validarUsuario(String email, String password) {
        Connection conexion = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        boolean valido = false;

        // Ahora validamos contra la tabla 'usuarios'
        String sql = "SELECT * FROM usuarios WHERE email = ? AND contraseña = ?";

        try {
            conexion = ConexionMySQL.conectar();
            if (conexion == null) {
                System.out.println("❌ Error en validarUsuario: No se pudo conectar a la base de datos.");
                return false;
            }
            stmt = conexion.prepareStatement(sql);
            stmt.setString(1, email);
            stmt.setString(2, password);  // ¡PELIGRO! Compara contraseña en texto plano. Implementar hashing.

            rs = stmt.executeQuery();
            if (rs.next()) {
                valido = true;
                System.out.println("✔️ Usuario validado exitosamente (tabla usuarios): " + email);
            } else {
                System.out.println("❌ Validación fallida para (tabla usuarios): " + email);
            }
        } catch (SQLException e) {
            System.out.println("❌ Error SQL validando usuario: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                ConexionMySQL.cerrarConexion(conexion);
            } catch (SQLException e) {
                System.out.println("❌ Error cerrando recursos en validarUsuario: " + e.getMessage());
            }
        }
        return valido;
    }

    /**
     * Registra un nuevo usuario en la tabla 'usuarios'.
     * ¡ADVERTENCIA: Guarda la contraseña en texto plano! Implementar hashing en producción.
     * @param usuario El objeto User a registrar.
     * @return true si el registro fue exitoso, false en caso contrario.
     */
 public User obtenerUsuarioPorEmail(String email) {
        User usuario = null;
        // Ajusta las columnas según tu tabla 'usuarios'
        String sql = "SELECT id_usuario, nombre, apellido, identificacion, email, telefono, tipo_usuario FROM usuarios WHERE email = ?";

        try (Connection conn = ConexionMySQL.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (conn == null) {
                System.out.println("❌ Error en obtenerUsuarioPorEmail: No se pudo conectar a la base de datos.");
                return null;
            }
            pstmt.setString(1, email);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    usuario = new User(
                            rs.getInt("id_usuario"),
                            rs.getString("nombre"),
                            rs.getString("apellido"),
                            rs.getString("identificacion"),
                            rs.getString("email"),
                            rs.getString("telefono"),
                            rs.getString("tipo_usuario")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("❌ Error SQL al obtener usuario por email '" + email + "': " + e.getMessage());
            e.printStackTrace();
        }
        return usuario;
    }

    /**
     * Actualiza los datos de un usuario existente en la base de datos.
     * No actualiza la contraseña directamente aquí; eso debería ser un proceso separado
     * si se implementa cambio de contraseña (con verificación de la antigua, etc.).
     * Si la contraseña en el objeto User es diferente de null/vacía, se asume que se quiere cambiar.
     * @param usuario El objeto User con los datos actualizados (debe incluir el id_usuario).
     * @return true si la actualización fue exitosa, false en caso contrario.
     */
    public boolean actualizarPerfilUsuario(User usuario) {
        if (usuario.getIdUsuario() == 0) {
            System.out.println("❌ Error: No se puede actualizar perfil de usuario sin ID válido.");
            return false;
        }

        // Construir la consulta SQL dinámicamente si la contraseña se actualiza o no
        StringBuilder sqlBuilder = new StringBuilder("UPDATE usuarios SET nombre = ?, apellido = ?, identificacion = ?, email = ?, telefono = ?, tipo_usuario = ?");
        boolean actualizandoPassword = usuario.getPassword() != null && !usuario.getPassword().isEmpty();

        if (actualizandoPassword) {
            sqlBuilder.append(", contraseña = ?"); // ¡PELIGRO! Almacenar hasheado
        }
        sqlBuilder.append(" WHERE id_usuario = ?");

        try (Connection conn = ConexionMySQL.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sqlBuilder.toString())) {

            if (conn == null) {
                System.out.println("❌ Error en actualizarPerfilUsuario: No se pudo conectar a la BD.");
                return false;
            }

            pstmt.setString(1, usuario.getFirstName());
            pstmt.setString(2, usuario.getLastName());
            pstmt.setString(3, usuario.getIdentificacion());
            pstmt.setString(4, usuario.getEmail());
            pstmt.setString(5, usuario.getPhoneNumber());
            pstmt.setString(6, usuario.getUserType());

            int paramIndex = 7;
            if (actualizandoPassword) {
                // En una app real: hashear usuario.getPassword() antes de hacer setString
                pstmt.setString(paramIndex++, usuario.getPassword()); 
            }
            pstmt.setInt(paramIndex, usuario.getIdUsuario());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.out.println("❌ Error SQL al actualizar perfil de usuario con ID " + usuario.getIdUsuario() + ": " + e.getMessage());
            if (e.getErrorCode() == 1062) { // Error de entrada duplicada (email o identificacion)
                System.err.println("    Error de duplicado: El nuevo email o identificación ya existen para otro usuario.");
            }
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminarUsuario(int idUsuario) {
        String sql = "DELETE FROM usuarios WHERE id_usuario = ?";

        try (Connection conn = ConexionMySQL.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (conn == null) {
                System.out.println("❌ Error en eliminarUsuario: No se pudo conectar a la base de datos.");
                return false;
            }

            pstmt.setInt(1, idUsuario);
            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                System.out.println("✔️ Usuario con ID " + idUsuario + " eliminado exitosamente de la tabla 'usuarios'.");
                return true;
            } else {
                System.out.println("⚠️ No se encontró usuario con ID " + idUsuario + " para eliminar, o la eliminación no afectó filas.");
                return false; // No se eliminó ninguna fila (podría no existir)
            }

        } catch (SQLException e) {
            System.out.println("❌ Error SQL al eliminar usuario con ID " + idUsuario + ": " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    public boolean registrarUsuario(User usuario) {
        String sql = "INSERT INTO usuarios (nombre, apellido, identificacion, email, contraseña, telefono, tipo_usuario) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionMySQL.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            if (conn == null) {
                System.out.println("❌ Error en registrarUsuario: No se pudo conectar a la base de datos.");
                return false;
            }

            pstmt.setString(1, usuario.getFirstName());
            pstmt.setString(2, usuario.getLastName());
            pstmt.setString(3, usuario.getIdentificacion());
            pstmt.setString(4, usuario.getEmail());
            pstmt.setString(5, usuario.getPassword()); // ¡PELIGROSO! Almacenar hasheado.
            pstmt.setString(6, usuario.getPhoneNumber());
            pstmt.setString(7, usuario.getUserType());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        usuario.setIdUsuario(generatedKeys.getInt(1));
                        System.out.println("✔️ Usuario registrado en tabla 'usuarios' con ID: " + usuario.getIdUsuario());
                    }
                }
                // Ya no es necesario llamar a guardarCredencialesLogin, todo está en 'usuarios'
                return true;
            }
            return false;

        } catch (SQLException e) {
            System.out.println("❌ Error al registrar usuario en tabla 'usuarios': " + e.getMessage());
            if (e.getErrorCode() == 1062) { // Código de error de MySQL para entrada duplicada
                System.err.println("    Error de duplicado: El email o la identificación ya existen en 'usuarios'.");
            }
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Obtiene todos los usuarios de la tabla 'usuarios' para mostrarlos en UsersView.
     * @return Una ObservableList de objetos User.
     */
    public ObservableList<User> obtenerTodosLosUsuarios() {
        ObservableList<User> listaUsuarios = FXCollections.observableArrayList();
        String sql = "SELECT id_usuario, nombre, apellido, identificacion, email, telefono, tipo_usuario FROM usuarios ORDER BY apellido, nombre";

        try (Connection conn = ConexionMySQL.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (conn == null) {
                System.out.println("❌ Error en obtenerTodosLosUsuarios: No se pudo conectar a la base de datos.");
                return listaUsuarios;
            }

            while (rs.next()) {
                listaUsuarios.add(new User(
                        rs.getInt("id_usuario"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getString("identificacion"),
                        rs.getString("email"),
                        rs.getString("telefono"),
                        rs.getString("tipo_usuario")
                ));
            }
        } catch (SQLException e) {
            System.out.println("❌ Error al cargar la lista de usuarios: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println("✔️ Usuarios cargados desde BD (tabla 'usuarios'): " + listaUsuarios.size());
        return listaUsuarios;
    }
}