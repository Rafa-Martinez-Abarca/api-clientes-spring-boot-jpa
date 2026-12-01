package com.example.demo;

// DTO: recibe el nombre y el email del JSON de una petición, sin representar una tabla.
public class ActualizarClienteRequest {
   private String nombre; 
   private String email;
   
   // Permite crear el DTO vacío antes de asignar sus datos.
   public ActualizarClienteRequest() {

   }

   public String getEmail() {
       return email;
   }
   public void setEmail(String email) {
       this.email = email;
   }

   public String getNombre() {
       return nombre;
   }

   public void setNombre(String nombre) {
       this.nombre = nombre;
   }
}
