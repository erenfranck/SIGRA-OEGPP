package pe.oegpp.oegpp_backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.oegpp.oegpp_backend.dto.ClienteRequest;
import pe.oegpp.oegpp_backend.dto.ClienteResponse;
import pe.oegpp.oegpp_backend.entity.Cliente;
import pe.oegpp.oegpp_backend.repository.ClienteRepository;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    

@Transactional(readOnly = true)
public List<ClienteResponse> buscar(String texto, String estado) {

    // Permite buscar por coincidencias parciales.
    String buscar = "%" + (texto == null
            ? ""
            : texto.trim().toLowerCase()) + "%";

    // Si no se indica estado, busca en todos.
    String est = (estado == null || estado.isBlank())
            ? "%"
            : estado.trim().toUpperCase();

    return clienteRepository.buscar(buscar, est)
            .stream()
            .map(ClienteResponse::de)
            .toList();
}



    @Transactional(readOnly = true)
    public ClienteResponse obtener(Long id) {
        return ClienteResponse.de(buscarPorId(id));
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> porDocumento(String numero) {
        return clienteRepository.findByNumeroDocumentoOrderByIdClienteAsc(numero.trim())
                .stream().map(ClienteResponse::de).toList();
    }

    @Transactional
    public ClienteResponse crear(ClienteRequest r) {
        String tipo = r.tipoDocumento().trim().toUpperCase();
        String numero = r.numeroDocumento().trim();
        validarDocumento(tipo, numero);
        if (clienteRepository.existsByTipoDocumentoAndNumeroDocumento(tipo, numero)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un cliente con el documento " + tipo + " " + numero);
        }
        Cliente c = new Cliente();
        aplicar(c, r, tipo, numero);
        c.setEstado("ACTIVO");
        return ClienteResponse.de(clienteRepository.save(c));
    }

    @Transactional
    public ClienteResponse actualizar(Long id, ClienteRequest r) {
        Cliente c = buscarPorId(id);
        String tipo = r.tipoDocumento().trim().toUpperCase();
        String numero = r.numeroDocumento().trim();
        validarDocumento(tipo, numero);
        if (clienteRepository.existsByTipoDocumentoAndNumeroDocumentoAndIdClienteNot(tipo, numero, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe otro cliente con el documento " + tipo + " " + numero);
        }
        aplicar(c, r, tipo, numero);
        return ClienteResponse.de(c);
    }

    @Transactional
    public ClienteResponse cambiarEstado(Long id, String nuevoEstado) {
        Cliente c = buscarPorId(id);
        if (nuevoEstado.equals(c.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El cliente ya está " + nuevoEstado);
        }
        c.setEstado(nuevoEstado);
        return ClienteResponse.de(c);
    }

    private void aplicar(Cliente c, ClienteRequest r, String tipo, String numero) {
        c.setTipoDocumento(tipo);
        c.setNumeroDocumento(numero);
        c.setNombres(r.nombres().trim());
        c.setApellidoPaterno(r.apellidoPaterno().trim());
        c.setApellidoMaterno(limpiar(r.apellidoMaterno()));
        String correo = limpiar(r.correo());
        c.setCorreo(correo == null ? null : correo.toLowerCase());
        c.setTelefono(limpiar(r.telefono()));
        c.setDireccion(limpiar(r.direccion()));
    }

    // El DNI peruano tiene exactamente 8 dígitos.
    private void validarDocumento(String tipo, String numero) {
        if ("DNI".equals(tipo) && !numero.matches("\\d{8}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El DNI debe tener exactamente 8 dígitos");
        }
    }

    private String limpiar(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }

    private Cliente buscarPorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El cliente no existe"));
    }
}