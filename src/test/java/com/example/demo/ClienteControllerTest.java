package com.example.demo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import static org.hamcrest.Matchers.hasItem;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

//Carga la aplicación y sus componentes para la prueba.
@SpringBootTest
// Pide a Spring que asigne el objeto MockMvc al atributo.
@AutoConfigureMockMvc
//Spring Boot que debe cargar la configuración de application-test.properties.
@ActiveProfiles("test")
public class ClienteControllerTest {
    private int clienteGuardado;
    @Autowired
    private MockMvc mockMvc;

    @Autowired 
    private ClienteRepository clienteRepository;

 
    
    @Autowired
    private DataSource dataSource;
    @BeforeEach
    void prepararPrueba() throws SQLException{

        try (Connection conexion = dataSource.getConnection()) {
        if (!"empresa_test".equals(conexion.getCatalog())) {
            throw new IllegalStateException("Base de dato incorrecta");
        }
    }
        clienteRepository.deleteAll();

        Cliente cliente1 = new Cliente( "Leo", "leo@sas");
        Cliente cliente2 = new Cliente("David", "David@empresa.com");
        Cliente cliente3 = new Cliente("Lore", "lore@empresa.com");
    
        
        clienteRepository.save(cliente2);
        clienteRepository.save(cliente3);


        clienteGuardado = clienteRepository.save(cliente1).getId();
    
    }

    @Test
    void obtenerClienteExistente() throws Exception {

        // Realiza la petición simulada.
        mockMvc.perform(get("/clientes/{id}", clienteGuardado))
                // comprueba la respuesta: estado 200 y propiedad JSON nombre igual a "Leo". $
                // representa la raíz del JSON.
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Leo"))
                .andExpect(jsonPath("$.id").value(clienteGuardado));
    }

    @Test
    void obtenerClienteNoExistente() throws Exception {
        Cliente cliente4 = new Cliente("Pepe", "Pepe@empresa.com");

        int id = clienteRepository.save(cliente4).getId();

        clienteRepository.deleteById(id);

        // Simula una petición GET para buscar un cliente eliminado.
         mockMvc.perform(get("/clientes/{id}", id))
                // Comprueba que la respuesta HTTP sea 404 (Not Found).
                .andExpect(status().isNotFound());

    }

    @Test
    void insertaCliente() throws Exception {

        mockMvc.perform(post("/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {
                                
                                "nombre": "carlos",
                                "email": "carlos@gmail.com"
                            }
                        """))
                .andExpect(status().isCreated());

    }

    @Test
    void insertaClienteIncorrecto() throws Exception {

        mockMvc.perform(post("/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {
                                
                                "nombre": "carlos",
                                "email": ""
                            }
                        """))
                .andExpect(status().isBadRequest());

    }

    @Test
    void insertaClienteConElMismoEmail() throws Exception {

        
        mockMvc.perform(post("/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {
                                
                                "nombre": "carlos",
                                "email": "carlos@gmail.com"
                            }
                        """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {
                                
                                "nombre": "carlos",
                                "email": "carlos@gmail.com"
                            }
                        """))
                .andExpect(status().isConflict());

    }

    @Test
    void borrarCliente() throws Exception {
        // 1. Eliminamos el cliente 1 y esperamos 204.
        mockMvc.perform(delete("/clientes/{id}", clienteGuardado))
                .andExpect(status().isNoContent());
        // 2. Intentamos buscarlo y esperamos 404.
        mockMvc.perform(get("/clientes/{id}", clienteGuardado))
                .andExpect(status().isNotFound());

    }

    

    @Test
    void actualizarEmail() throws Exception {
        // Modificamos el email del cliente 1.
        mockMvc.perform(put("/clientes/{id}/email", clienteGuardado)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {

                                "email": "carlos@gmail.com"
                            }
                        """)).andExpect(status().isNoContent());
        // Consultamos el cliente para comprobar el cambio.
        mockMvc.perform(get("/clientes/{id}", clienteGuardado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("carlos@gmail.com"));

    }

    @Test
    void actualizarNombre() throws Exception {

        mockMvc.perform(put("/clientes/{id}/nombre", clienteGuardado)
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
                {
                    "nombre": "Rafa"

                }""")).andExpect(status().isNoContent());

        mockMvc.perform(get("/clientes/{id}", clienteGuardado))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nombre").value("Rafa"));   
        
    }

    @Test
    void actualizarNombreVacio() throws Exception {

        mockMvc.perform(put("/clientes/{id}/nombre", clienteGuardado)
        .contentType(MediaType.APPLICATION_JSON)
    .content("""
                {
                    "nombre": ""

                }""")).andExpect(status().isBadRequest());

    }

    @Test
    void actualizarEmailConIdNoexitente() throws Exception {
        
        clienteRepository.deleteById(clienteGuardado);

        mockMvc.perform(put("/clientes/{id}/email", clienteGuardado)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {

                                "email": "carlos@gmail.com"
                            }
                        """)).andExpect(status().isNotFound());

    }

    @Test
    void actualizarEmailConCampoVacio() throws Exception {

        mockMvc.perform(put("/clientes/{id}/email", clienteGuardado)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {

                                "email": ""
                            }
                        """)).andExpect(status().isBadRequest());

    }

    

    @Test
    void borrarClienteDosVeces() throws Exception {

     mockMvc.perform(delete("/clientes/{id}", clienteGuardado))

    .andExpect(status().isNoContent());
    // Segunda petición: intentamos eliminarlo otra vez.
    mockMvc.perform(delete("/clientes/{id}", clienteGuardado))
    .andExpect(status().isNotFound());

    // Comprobamos que el cliente ya no existe.
    mockMvc.perform(get("/clientes/{id}", clienteGuardado))
    .andExpect(status().isNotFound());

    }

    @Test 
    void obtenerListaClientes() throws Exception {

        //Que la respuesta HTTP es 200 OK
        mockMvc.perform(get("/clientes"))
        .andExpect(status().isOk());

        //Que la lista contiene 3 clientes
        mockMvc.perform(get("/clientes"))
        .andExpect(jsonPath("$.length()").value(3));

        //Que el segundo cliente se llama "David"
        mockMvc.perform(get("/clientes"))
        .andExpect(jsonPath("$[*].nombre").value(hasItem("David")));
    }

    @Test 
    void  buscarClientePorEmail() throws Exception {

        mockMvc.perform(get("/clientes/email")
        .param("email", "leo@sas"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nombre").value("Leo"));
        
    }

    @Test
    void ordenDeClientePorNombre() throws Exception {
        mockMvc.perform(get("/clientes/ordenados"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].nombre").value("David"))
        .andExpect(jsonPath("$[1].nombre").value("Leo"))
        .andExpect(jsonPath("$[2].nombre").value("Lore"));
    }

    @Test 
    void  buscarClientePorEmailNoExistente() throws Exception {

        mockMvc.perform(get("/clientes/email")
        .param("email", "@"))
        .andExpect(status().isNotFound());
        
    }

    @Test 
    void  buscarClientePorEmailVacio() throws Exception {

        mockMvc.perform(get("/clientes/email")
        .param("email", ""))
        .andExpect(status().isBadRequest());
        
    }

    @Test 
    void totalClientes() throws Exception {

        mockMvc.perform(get("/clientes/total"))
        .andExpect(content().string("3"))
        .andExpect(status().isOk());
    }

    @Test
    void existeCliente() throws Exception {

        mockMvc.perform(get("/clientes/existe/{id}", clienteGuardado))
        .andExpect(content().string("true"))
        .andExpect(status().isOk());

        clienteRepository.deleteById(clienteGuardado);
        mockMvc.perform(get("/clientes/existe/{id}", clienteGuardado))
        .andExpect(content().string("false"))
        .andExpect(status().isOk());
    }

    @Test 
    void buscarClientePorLetras() throws Exception {

        mockMvc.perform(get("/clientes/filtrar")
        .param("nombre", "lo"))
        .andExpect(jsonPath("$[0].nombre").value("Lore"))
        .andExpect(status().isOk());
    }
    
     @Test 
    void buscarClientePorLetrasSinCoincidencias() throws Exception {

        mockMvc.perform(get("/clientes/filtrar")
        .param("nombre", "zzzzz"))
        .andExpect(jsonPath("$.length()").value(0))
        .andExpect(status().isOk());
    }


    @Test
    void actualizarCliente() throws Exception {
        mockMvc.perform(put("/clientes/{id}", clienteGuardado)
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
                            {
                                
                                "nombre": "rosa",
                                "email": "rosa@gmail.com"
                            }
        """))
        .andExpect(status().isNoContent());

        mockMvc.perform(get("/clientes/{id}", clienteGuardado))
        .andExpect(jsonPath("$.nombre").value("rosa"))
        .andExpect((jsonPath("$.email").value("rosa@gmail.com")))
        .andExpect(status().isOk());
    }

    @Test
    void actualizarClienteNoExistente() throws Exception {

        clienteRepository.deleteById(clienteGuardado);
        mockMvc.perform(put("/clientes/{id}", clienteGuardado)
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
                            {
                                
                                "nombre": "rosa",
                                "email": "rosa@gmail.com"
                            }
        """))
        .andExpect(status().isNotFound());
    }

    @Test
    void actualizarClienteConNombreVacio() throws Exception {

        
        mockMvc.perform(put("/clientes/{id}", clienteGuardado)
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
                            {
                                
                                "nombre": "",
                                "email": "rosa@gmail.com"
                            }
        """))
        .andExpect(status().isBadRequest());
    }

    @Test
    void actualizarClienteConEmailVacio() throws Exception {

        
        mockMvc.perform(put("/clientes/{id}", clienteGuardado)
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
                            {
                                
                                "nombre": "rosa",
                                "email": ""
                            }
        """))
        .andExpect(status().isBadRequest());
    }
    
     @Test
    void actualizarClienteConEmailIgual() throws Exception {

        
        mockMvc.perform(put("/clientes/{id}", clienteGuardado)
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
                            {
                                
                                "nombre": "rosa",
                                "email": "lore@empresa.com"
                            }
        """))
        .andExpect(status().isConflict());
    }

    @Test
    void actualizarClienteConEmailInvalido() throws Exception {

        mockMvc.perform(put("/clientes/{id}", clienteGuardado)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {
                                
                                "nombre": "carlos",
                                "email": "hola"
                            }
                        """))
                .andExpect(status().isBadRequest());

    }

    @Test
    void actualizarClienteConNombreDemasiadoLargo() throws Exception {
        String nombre = "C".repeat(101);
        mockMvc.perform(put("/clientes/{id}", clienteGuardado)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {
                                
                                "nombre": "%s",
                                "email": "rosa@gmail.com"
                            }
                        """.formatted(nombre)))
                .andExpect(status().isBadRequest());

    }

    @Test
    void actualizarClienteConNombreLongitudMaxima() throws Exception {
        String nombre = "C".repeat(100);
        mockMvc.perform(put("/clientes/{id}", clienteGuardado)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {
                                
                                "nombre": "%s",
                                "email": "rosa@gmail.com"
                            }
                        """.formatted(nombre)))
                .andExpect(status().isNoContent());

                 mockMvc.perform(get("/clientes/{id}", clienteGuardado))
                 .andExpect(jsonPath("$.nombre").value(nombre))
                .andExpect(status().isOk());

    }

     @Test
    void actualizarClienteConEmailDemasiadoLargo() throws Exception {
        String email = "a".repeat(64) + "@"
             + "c".repeat(63) + "."
             + "b".repeat(18) + ".com";
        mockMvc.perform(put("/clientes/{id}", clienteGuardado)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {
                                
                                "nombre": "Rosa",
                                "email": "%s"
                            }
                        """.formatted(email)))
                .andExpect(status().isBadRequest());

                 mockMvc.perform(get("/clientes/{id}", clienteGuardado))
                 .andExpect(jsonPath("$.email").value("leo@sas"))
                .andExpect(status().isOk());

    }
     @Test
    void actualizarClienteConEmailLongitudMaxima() throws Exception {
        String email = "a".repeat(64) + "@"
             + "c".repeat(63) + "."
             + "b".repeat(17) + ".com";
        mockMvc.perform(put("/clientes/{id}", clienteGuardado)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {
                                
                                "nombre": "Rosa",
                                "email": "%s"
                            }
                        """.formatted(email)))
                .andExpect(status().isNoContent());

                 mockMvc.perform(get("/clientes/{id}", clienteGuardado))
                 .andExpect(jsonPath("$.email").value(email))
                .andExpect(status().isOk());

    }


    
}
