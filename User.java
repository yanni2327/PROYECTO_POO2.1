package com.miapp.datos; // O el paquete que prefieras para tus modelos

public class User {
    private int idUsuario; // Para el ID de la base de datos (autogenerado)
    private String firstName;
    private String lastName;
    private String identificacion; // El campo "ID" de tu formulario AddUserView
    private String email;
    private String password; // ¡IMPORTANTE: Esto debe almacenarse hasheado en la BD!
    private String phoneNumber;
    private String userType; // Ej: "Manager", "Employee"

    // Constructor para crear un nuevo usuario (antes de guardarlo en BD)
    public User(String firstName, String lastName, String identificacion, String email, String password, String phoneNumber, String userType) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.identificacion = identificacion;
        this.email = email;
        this.password = password; // En una aplicación real, hashear ANTES de llegar aquí o en el DAO
        this.phoneNumber = phoneNumber;
        this.userType = userType;
    }

    // Constructor para leer un usuario desde la BD (incluye el idUsuario)
    public User(int idUsuario, String firstName, String lastName, String identificacion, String email, String phoneNumber, String userType) {
        this.idUsuario = idUsuario;
        this.firstName = firstName;
        this.lastName = lastName;
        this.identificacion = identificacion;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.userType = userType;
        // La contraseña no se suele cargar de la BD para mostrarla
    }

    // Getters
    public int getIdUsuario() { return idUsuario; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getIdentificacion() { return identificacion; }
    public String getEmail() { return email; }
    public String getPassword() { return password; } // Necesario para el DAO al registrar
    public String getPhoneNumber() { return phoneNumber; }
    public String getUserType() { return userType; }

    // Setters (pueden ser útiles)
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setIdentificacion(String identificacion) { this.identificacion = identificacion; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public void setUserType(String userType) { this.userType = userType; }

    // Para TableView, es útil tener un getter combinado para el nombre completo
    public String getFullName() {
        return firstName + " " + lastName;
    }
}