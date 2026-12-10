package pe.oegpp.oegpp_backend.controller;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.oegpp.oegpp_backend.dto.AnulacionRequest;
import pe.oegpp.oegpp_backend.dto.CertificadoResponse;
import pe.oegpp.oegpp_backend.service.EmisionService;

import java.util.List;

@RestController
@RequestMapping("/api/certificados")
public class CertificadoController {

    private final EmisionService emisionService;

    public CertificadoController(EmisionService emisionService) {
        this.emisionService = emisionService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('CERTIFICADOS_VER')")
    public List<CertificadoResponse> listar(@RequestParam(required = false) Long idMatricula) {
        return emisionService.listarCertificados(idMatricula);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('CERTIFICADOS_VER')")
    public CertificadoResponse obtener(@PathVariable Long id) {
        return emisionService.obtenerCertificado(id);
    }

    @PatchMapping("/{id}/anular")
    @PreAuthorize("hasAuthority('CERTIFICADOS_ANULAR')")
    public CertificadoResponse anular(@PathVariable Long id, @Valid @RequestBody AnulacionRequest request) {
        return emisionService.anularCertificado(id, request.motivo());
    }
}