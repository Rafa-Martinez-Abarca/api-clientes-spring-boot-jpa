package com.example.demo;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;


// Indica que esta clase representa una entidad persistente.
@Entity 
// Relaciona la entidad con la tabla cliente.
@Table (name = "cliente")

public class Cliente {

    // Identifica la clave primaria.
    @Id
    // PostgreSQL genera el id al insertar el registro.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String nombre;
    private String email;

   
    // Construye un cliente con un id conocido.
    public Cliente(int id, String nombre, String email) {

        
        this.id = id;
        this.nombre = nombre;
        this.email = email;
    }

    // Construye un cliente nuevo sin asignar el id.
    public Cliente(String nombre, String email) {
    this.nombre = nombre;
    this.email = email;
}

    // JPA necesita un constructor sin argumentos para crear la entidad.
    public Cliente() {

    }

    // Los getters permiten leer los datos y exponerlos en el JSON.
    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }

    // Los setters cambian el objeto; en este flujo, el servicio llama a save para guardarlo.
    public void setId(int id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
