package com.example.demo;


import java.util.List;


import org.springframework.stereotype.Service;
import org.springframework.data.domain.Sort;

// Spring gestiona este servicio y permite inyectarlo en el controller.
@Service
public class ClienteService {
    
    private final ClienteRepository clienteRepository;

   
     // Recibe el repositorio que accede a la base de datos.
     public ClienteService(ClienteRepository clieneteRepository) {

        this.clienteRepository = clieneteRepository;
    
    }

   // findById devuelve un Optional; orElse(null) indica que no se encontró.
   public Cliente mostraClientPorId(int id) {
      return clienteRepository.findById(id).orElse(null);
        
    }

    // Consulta todos los clientes guardados.
    public List<Cliente> listaCompleta() {
        return clienteRepository.findAll();
    }

   // Busca el nombre completo sin distinguir mayúsculas.
   public List<Cliente> buscarClientePorNombre(String nombre) {
       return  clienteRepository.findByNombreIgnoreCase(nombre);
     
    }

    // Busca por email y devuelve null si no existe.
    public Cliente buscarClientePorEmail(String email){
        
        return clienteRepository.findByEmail(email).orElse(null);
    }

   
    // save guarda la entidad y devuelve el cliente con su id generado.
    public Cliente addCliente(Cliente cliente) {
        
        return clienteRepository.save(cliente);
    }

   // Comprueba que exista antes de borrarlo; devuelve false si no existe.
   public boolean borrarCliente(int id) {

        if (clienteRepository.existsById(id)) {
            clienteRepository.deleteById(id);
            return true;
        } else {
            return false;
        }

    }

    // Busca al cliente, cambia el email y guarda la modificación.
    public boolean cambiarEmail(int id, String email) {
        Cliente cliente = clienteRepository.findById(id).orElse(null);
        if (cliente != null) {
            cliente.setEmail(email);
            clienteRepository.save(cliente);
            return true;
        } else {
            return false;
        }

    }

    // Busca al cliente, cambia el nombre y guarda la modificación.
    public boolean cambiarNombre(int id, String nombre) {
        Cliente cliente = clienteRepository.findById(id).orElse(null);
        if (cliente != null) {
            cliente.setNombre(nombre);
            clienteRepository.save(cliente);
            return true;
        } else {
            return false;
        }

    }

    // count cuenta los registros sin cargar toda la lista.
    public long contarClientes(){
        return clienteRepository.count();
    }


    // ASC ordena por nombre de forma ascendente según la base de datos.
    public List<Cliente> ordenarAlfabeticamente(){

        return clienteRepository.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
   
    }

    // Consulta si existe el id sin recuperar el cliente completo.
    public boolean existeCliente(int id){

        return clienteRepository.existsById(id);
    }

    // Busca coincidencias parciales sin distinguir mayúsculas.
    public List<Cliente> buscarClientePorLetras(String nombre) {
        return clienteRepository.findByNombreContainingIgnoreCase(nombre);
    }

   // Modifica ambos atributos y los guarda; false indica un id inexistente.
   public boolean actualizarCliente(int id, String nombre, String email) {
        Cliente cliente = clienteRepository.findById(id).orElse(null);

        if (cliente != null) {
            cliente.setNombre(nombre);
            cliente.setEmail(email);
            clienteRepository.save(cliente);
            return true;
        }
        return false;
   
    }
}
