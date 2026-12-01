package com.example.demo;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

// Recibe peticiones HTTP y devuelve los resultados como JSON.
@RestController
public class ClienteController {

    // Delega las operaciones de clientes en el servicio.
    private final ClienteService clienteService;

    // Spring entrega el servicio mediante este constructor.
    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }



    // El id se recibe en la URL; si no existe, responde 404.
    @GetMapping("/clientes/{id}")
    public Cliente mostrarCliente(@PathVariable("id") int id) {
        Cliente cliente = clienteService.mostraClientPorId(id);

        if (cliente == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Cliente no encontrado");
        }
        return cliente;
    }

    // Devuelve todos los clientes; una lista vacía se representa como [].
    @GetMapping("/clientes")
    public List<Cliente> obtenerTodosLosClientes() {
        return clienteService.listaCompleta();

    }

    // Recibe ?nombre= y rechaza el texto vacío con un 400.
    @GetMapping("/clientes/buscar")
    public List<Cliente> obtenerClientePorNombre(@RequestParam("nombre") String nombre) {

        if (nombre.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Nombre vacío");
        }

        return clienteService.buscarClientePorNombre(nombre);

    }

    // Busca por el email recibido como parámetro de la URL.
    @GetMapping("/clientes/email") 
    public Cliente obtenerClientePorEmail(@RequestParam("email") String email){
        if (email.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Email vacío");
        }

        Cliente cliente = clienteService.buscarClientePorEmail(email);
        
        if (cliente != null) {
            return cliente;
        }

        throw new ResponseStatusException(
            HttpStatus.NOT_FOUND, "Cliente no encontrado");
    
    }

   // Convierte el JSON recibido en un Cliente y responde 201 al crearlo.
   @PostMapping("/clientes")
    @ResponseStatus(HttpStatus.CREATED)
    public Cliente aniadirCliente(@RequestBody Cliente cliente) {
    
        if (cliente.getEmail() == null || cliente.getEmail().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Email vacío");
        }

        if (cliente.getNombre() == null || cliente.getNombre().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Nombre vacío");
        }

        try {
            // Ignora el id recibido para que la base de datos genere uno nuevo.
            cliente.setId(0);

        return clienteService.addCliente(cliente);  
        // Aquí se responde 409; esta excepción también puede indicar otras restricciones.
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Email duplicado");
        }
           
        
    }

    // Borra por id: 204 sin cuerpo si se elimina y 404 si no existe.
    @DeleteMapping("/clientes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrarCliente(@PathVariable int id) {
        boolean eliminado = clienteService.borrarCliente(id);
        if (eliminado == false) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Cliente no encontrado");
        }

    }

    // El DTO recibe solo el email del JSON; se valida antes de actualizar.
    @PutMapping("/clientes/{id}/email")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void CambiarEmailRequest(@PathVariable int id, @RequestBody CambiarEmailRequest solicitud) {
        if (solicitud.getEmail() == null || solicitud.getEmail().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Email vacío");
        }

        boolean encontrado = clienteService.cambiarEmail(id, solicitud.getEmail());
        if (encontrado == false) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Cliente no encontrado");
        }

    }


    // El DTO recibe solo el nombre del JSON; se valida antes de actualizar.
    @PutMapping("/clientes/{id}/nombre")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarNombreRequest(@PathVariable int id, @RequestBody CambiarNombreRequest solicitud) {
        if(solicitud.getNombre() == null || solicitud.getNombre().isBlank()){
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Campo vacío o nulo"
            );
        }

        boolean encontrado = clienteService.cambiarNombre(id, solicitud.getNombre());
        if (encontrado == false) {
                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Cliente no encontrado");
        
        }
    
    }

    // Devuelve el número de clientes guardados.
    @GetMapping("/clientes/total")
    public long totalClientes() {
        return clienteService.contarClientes();
    }

    // Devuelve los clientes ordenados por nombre.
    @GetMapping("/clientes/ordenados")
    public List<Cliente> ordenarClientesPorNombre() {
        return clienteService.ordenarAlfabeticamente();
    }

    // Devuelve true o false según exista el id.
    @GetMapping("/clientes/existe/{id}")
    public boolean existeCliente(@PathVariable int id){
        

       return clienteService.existeCliente(id);
    }

    // Busca nombres que contengan el texto recibido.
    @GetMapping("clientes/filtrar")
    public List<Cliente> listaClientesPorLetras(@RequestParam String nombre) {
        return clienteService.buscarClientePorLetras(nombre);
    }

    // Valida nombre y email antes de actualizar ambos datos.
    @PutMapping("/clientes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarEmailYNombreRequest(@PathVariable int id, @RequestBody ActualizarClienteRequest solicitud) {
        if((solicitud.getNombre() == null || solicitud.getNombre().isBlank()) || (solicitud.getEmail() == null || solicitud.getEmail().isBlank())){
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Campo vacío o nulo");
            
        }
        try {
            boolean actualizado = clienteService.actualizarCliente(id, solicitud.getNombre(), solicitud.getEmail());
        
            if(actualizado == false) {
                 throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Cliente no encontrado");
        
            }
        // Aquí se responde 409; esta excepción también puede indicar otras restricciones.
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "email duplicado");
        }
        
    
    }
}
