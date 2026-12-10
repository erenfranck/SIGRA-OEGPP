package pe.oegpp.oegpp_backend.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.oegpp.oegpp_backend.dto.ModuloRequest;
import pe.oegpp.oegpp_backend.dto.ModuloResponse;
import pe.oegpp.oegpp_backend.service.ModuloService;

import java.util.List;

@RestController
@RequestMapping("/api/modulos")
public class ModuloController {

    private final ModuloService moduloService;

    public ModuloController(ModuloService moduloService) {
        this.moduloService = moduloService;
    }

    // GET /api/modulos?idCurso=1 -> módulos de ese curso, ordenados.
    @GetMapping
    @PreAuthorize("hasAuthority('MODULOS_VER')")
    public List<ModuloResponse> listar(@RequestParam(required = false) Long idCurso) {
        return moduloService.listar(idCurso);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('MODULOS_VER')")
    public ModuloResponse obtener(@PathVariable Long id) {
        return moduloService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('MODULOS_CREAR')")
    public ModuloResponse crear(@Valid @RequestBody ModuloRequest request) {
        return moduloService.crear(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('MODULOS_EDITAR')")
    public ModuloResponse actualizar(@PathVariable Long id, @Valid @RequestBody ModuloRequest request) {
        return moduloService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('MODULOS_ELIMINAR')")
    public void eliminar(@PathVariable Long id) {
        moduloService.eliminar(id);
    }
}