package pe.oegpp.oegpp_backend.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.oegpp.oegpp_backend.dto.ClienteRequest;
import pe.oegpp.oegpp_backend.dto.ClienteResponse;
import pe.oegpp.oegpp_backend.service.ClienteService;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    // Búsqueda por nombre, apellidos o documento. Filtro opcional por estado (ACTIVO / INACTIVO).
    
@GetMapping
@PreAuthorize("hasAuthority('CLIENTES_VER')")
public List<ClienteResponse> buscar(
        @RequestParam(required = false) String buscar,
        @RequestParam(required = false) String estado) {

    return clienteService.buscar(buscar, estado);
}
    

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('CLIENTES_VER')")
    public ClienteResponse obtener(@PathVariable Long id) {
        return clienteService.obtener(id);
    }

    @GetMapping("/documento/{numero}")
    @PreAuthorize("hasAuthority('CLIENTES_VER')")
    public List<ClienteResponse> porDocumento(@PathVariable String numero) {
        return clienteService.porDocumento(numero);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('CLIENTES_CREAR')")
    public ClienteResponse crear(@Valid @RequestBody ClienteRequest request) {
        return clienteService.crear(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('CLIENTES_EDITAR')")
    public ClienteResponse actualizar(@PathVariable Long id, @Valid @RequestBody ClienteRequest request) {
        return clienteService.actualizar(id, request);
    }

    @PatchMapping("/{id}/desactivar")
    @PreAuthorize("hasAuthority('CLIENTES_ELIMINAR')")
    public ClienteResponse desactivar(@PathVariable Long id) {
        return clienteService.cambiarEstado(id, "INACTIVO");
    }

    @PatchMapping("/{id}/activar")
    @PreAuthorize("hasAuthority('CLIENTES_EDITAR')")
    public ClienteResponse activar(@PathVariable Long id) {
        return clienteService.cambiarEstado(id, "ACTIVO");
    }
}