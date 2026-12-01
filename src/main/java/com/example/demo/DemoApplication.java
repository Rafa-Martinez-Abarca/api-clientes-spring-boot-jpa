package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Configura Spring Boot y busca componentes en este paquete y sus subpaquetes.
@SpringBootApplication
public class DemoApplication {

	public static void main(String[] args) {
		// Arranca la aplicación y el servidor web integrado.
		SpringApplication.run(DemoApplication.class, args);
	}

}
