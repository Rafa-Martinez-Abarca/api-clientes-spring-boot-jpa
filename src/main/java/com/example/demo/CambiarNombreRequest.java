package com.example.demo;

// DTO: recibe el nombre del JSON de una petición, sin representar una tabla.
public class CambiarNombreRequest {
    


    private String nombre;



    
    // Permite crear el DTO vacío antes de asignar sus datos.
    public CambiarNombreRequest() {
}

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}


