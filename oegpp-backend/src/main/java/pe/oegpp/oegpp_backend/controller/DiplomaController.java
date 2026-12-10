package pe.oegpp.oegpp_backend.controller;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.oegpp.oegpp_backend.dto.AnulacionRequest;
import pe.oegpp.oegpp_backend.dto.DiplomaResponse;
import pe.oegpp.oegpp_backend.service.EmisionService;

import java.util.List;

@RestController
@RequestMapping("/api/diplomas")
public class DiplomaController {

    private final EmisionService emisionService;

    public DiplomaController(EmisionService emisionService) {
        this.emisionService = emisionService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('DIPLOMAS_VER')")
    public List<DiplomaResponse> listar(@RequestParam(required = false) Long idMatricula) {
        return emisionService.listarDiplomas(idMatricula);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('DIPLOMAS_VER')")
    public DiplomaResponse obtener(@PathVariable Long id) {
        return emisionService.obtenerDiploma(id);
    }

    @PatchMapping("/{id}/anular")
    @PreAuthorize("hasAuthority('DIPLOMAS_ANULAR')")
    public DiplomaResponse anular(@PathVariable Long id, @Valid @RequestBody AnulacionRequest request) {
        return emisionService.anularDiploma(id, request.motivo());
    }
}