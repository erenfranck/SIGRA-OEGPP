package pe.oegpp.oegpp_backend.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.oegpp.oegpp_backend.dto.AuditoriaResponse;
import pe.oegpp.oegpp_backend.service.AuditoriaService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/auditoria")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    public AuditoriaController(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    // Filtros opcionales: usuario, texto de la ruta, fechas (AAAA-MM-DD). Los más recientes primero.
    @GetMapping
    @PreAuthorize("hasAuthority('AUDITORIA_VER')")
    public List<AuditoriaResponse> buscar(
            @RequestParam(required = false) String usuario,
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "100") int limite) {
        return auditoriaService.buscar(usuario, texto, desde, hasta, limite);
    }

    // Historia de un registro concreto, por ejemplo /api/auditoria/registro/certificados/5
    @GetMapping("/registro/{tabla}/{id}")
    @PreAuthorize("hasAuthority('AUDITORIA_VER')")
    public List<AuditoriaResponse> porRegistro(@PathVariable String tabla, @PathVariable Long id) {
        return auditoriaService.porRegistro(tabla, id);
    }
}