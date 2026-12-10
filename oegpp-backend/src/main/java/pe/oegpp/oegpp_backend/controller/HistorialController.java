package pe.oegpp.oegpp_backend.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.oegpp.oegpp_backend.dto.HistorialResponse;
import pe.oegpp.oegpp_backend.service.HistorialService;

import java.util.List;

// Todo lo que tiene una persona: matrículas, notas, certificados y diplomas con su libro y registro.
@RestController
@RequestMapping("/api/historial")
public class HistorialController {

    private final HistorialService historialService;

    public HistorialController(HistorialService historialService) {
        this.historialService = historialService;
    }

    @GetMapping("/cliente/{id}")
    @PreAuthorize("hasAuthority('CLIENTES_VER')")
    public HistorialResponse porCliente(@PathVariable Long id) {
        return historialService.porCliente(id);
    }

    @GetMapping("/documento/{numero}")
    @PreAuthorize("hasAuthority('CLIENTES_VER')")
    public List<HistorialResponse> porDocumento(@PathVariable String numero) {
        return historialService.porDocumento(numero);
    }
}