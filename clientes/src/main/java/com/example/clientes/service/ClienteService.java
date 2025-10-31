package com.example.clientes.service;

import com.example.clientes.domain.Cliente;
import com.example.clientes.domain.Persona;
import com.example.clientes.dto.ClienteCreadoEventDTO;
import com.example.clientes.dto.ClienteEliminadoEventDTO;
import com.example.clientes.dto.ClienteRequestDTO;
import com.example.clientes.dto.ClienteResponseDTO;
import com.example.clientes.exception.ClienteNotFoundException;
import com.example.clientes.exception.DuplicateIdentificacionException;
import com.example.clientes.rabbit.ClienteEventPublisher;
import com.example.clientes.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteEventPublisher eventPublisher;

    public ClienteService(ClienteRepository clienteRepository, ClienteEventPublisher eventPublisher) {
        this.clienteRepository = clienteRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public ClienteResponseDTO crearCliente(ClienteRequestDTO request) {
        // Validar que no exista un cliente con la misma identificación
        if (clienteRepository.existsByIdentificacion(request.getIdentificacion())) {
            throw new DuplicateIdentificacionException(request.getIdentificacion());
        }

        // Crear la entidad Persona
        Persona persona = new Persona();
        persona.setNombre(request.getNombre());
        persona.setGenero(request.getGenero());
        persona.setEdad(request.getEdad());
        persona.setIdentificacion(request.getIdentificacion());
        persona.setDireccion(request.getDireccion());
        persona.setTelefono(request.getTelefono());

        // Crear la entidad Cliente
        Cliente cliente = new Cliente();
        cliente.setPersona(persona);
        cliente.setContrasena(request.getContrasena());
        cliente.setEstado(request.getEstado() != null ? request.getEstado() : true);

        // Guardar el cliente (Cascade ALL también guarda la persona)
        Cliente clienteGuardado = clienteRepository.save(cliente);

        // Publicar evento de cliente creado para notificar al microservicio de cuentas
        ClienteCreadoEventDTO evento = new ClienteCreadoEventDTO(
                clienteGuardado.getIdCliente(),
                clienteGuardado.getPersona().getNombre(),
                clienteGuardado.getPersona().getIdentificacion(),
                clienteGuardado.getPersona().getDireccion(),
                clienteGuardado.getPersona().getTelefono()
        );
        eventPublisher.publicarClienteCreado(evento);

        return convertirAResponseDTO(clienteGuardado);
    }

    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> listarClientes() {
        List<Cliente> clientes = clienteRepository.findAll();
        return clientes.stream()
                .map(this::convertirAResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ClienteResponseDTO obtenerClientePorId(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNotFoundException(id));
        return convertirAResponseDTO(cliente);
    }

    @Transactional
    public ClienteResponseDTO actualizarCliente(Long id, ClienteRequestDTO request) {
        Cliente clienteExistente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNotFoundException(id));

        // Validar identificación única si se está cambiando
        if (!clienteExistente.getPersona().getIdentificacion().equals(request.getIdentificacion())) {
            if (clienteRepository.existsByIdentificacion(request.getIdentificacion())) {
                throw new DuplicateIdentificacionException(request.getIdentificacion());
            }
        }

        // Actualizar datos de Persona
        Persona persona = clienteExistente.getPersona();
        persona.setNombre(request.getNombre());
        persona.setGenero(request.getGenero());
        persona.setEdad(request.getEdad());
        persona.setIdentificacion(request.getIdentificacion());
        persona.setDireccion(request.getDireccion());
        persona.setTelefono(request.getTelefono());

        // Actualizar datos de Cliente
        clienteExistente.setContrasena(request.getContrasena());
        if (request.getEstado() != null) {
            clienteExistente.setEstado(request.getEstado());
        }

        Cliente clienteActualizado = clienteRepository.save(clienteExistente);

        return convertirAResponseDTO(clienteActualizado);
    }

    @Transactional
    public void eliminarCliente(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNotFoundException(id));
        
        // Soft delete: cambiar estado a false en lugar de eliminar físicamente
        cliente.setEstado(false);
        clienteRepository.save(cliente);
        
        // Publicar evento de cliente eliminado para notificar al microservicio de cuentas
        ClienteEliminadoEventDTO evento = new ClienteEliminadoEventDTO(
                cliente.getIdCliente(),
                cliente.getPersona().getIdentificacion(),
                LocalDateTime.now()
        );
        eventPublisher.publicarClienteEliminado(evento);
    }

    private ClienteResponseDTO convertirAResponseDTO(Cliente cliente) {
        ClienteResponseDTO dto = new ClienteResponseDTO();
        dto.setIdCliente(cliente.getIdCliente());
        dto.setIdPersona(cliente.getPersona().getIdPersona());
        dto.setNombre(cliente.getPersona().getNombre());
        dto.setGenero(cliente.getPersona().getGenero());
        dto.setEdad(cliente.getPersona().getEdad());
        dto.setIdentificacion(cliente.getPersona().getIdentificacion());
        dto.setDireccion(cliente.getPersona().getDireccion());
        dto.setTelefono(cliente.getPersona().getTelefono());
        dto.setEstado(cliente.getEstado());
        return dto;
    }
}
