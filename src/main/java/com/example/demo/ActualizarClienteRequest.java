package com.example.demo;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// DTO: recibe el nombre y el email del JSON de una petición, sin representar una tabla.
public class ActualizarClienteRequest {
   @NotBlank 
   @Size(max = 100)
   private String nombre;
   @NotBlank 
   @Email  
   @Size(max = 150)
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
