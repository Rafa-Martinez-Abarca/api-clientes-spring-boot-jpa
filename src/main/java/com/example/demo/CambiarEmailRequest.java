package com.example.demo;

// DTO: recibe el email del JSON de una petición, sin representar una tabla.
public class CambiarEmailRequest {
    private String email;



    
    // Permite crear el DTO vacío antes de asignar sus datos.
    public CambiarEmailRequest() {
}

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
