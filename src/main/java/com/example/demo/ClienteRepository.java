package com.example.demo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

// Spring Data implementa este repositorio: Cliente es la entidad e Integer su tipo de id.
public interface ClienteRepository extends JpaRepository<Cliente, Integer>{
   
    // Genera una consulta por nombre completo sin distinguir mayúsculas.
    List<Cliente> findByNombreIgnoreCase(String nombre);
    // Optional puede contener un cliente o estar vacío.
    Optional<Cliente> findByEmail(String email);
    // Containing busca un fragmento del nombre; IgnoreCase ignora mayúsculas.
    List<Cliente> findByNombreContainingIgnoreCase(String nombre);

}
