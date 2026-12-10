package pe.oegpp.oegpp_backend.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.oegpp.oegpp_backend.dto.*;
import pe.oegpp.oegpp_backend.service.MatriculaService;

import java.util.List;

@RestController
@RequestMapping("/api/matriculas")
public class MatriculaController {

    private final MatriculaService matriculaService;

    public MatriculaController(MatriculaService matriculaService) {
        this.matriculaService = matriculaService;
    }

    // GET /api/matriculas?idCliente=1 -> matrículas de ese cliente; sin parámetro, todas.
    @GetMapping
    @PreAuthorize("hasAuthority('MATRICULAS_VER')")
    public List<MatriculaResponse> listar(@RequestParam(required = false) Long idCliente) {
        return matriculaService.listar(idCliente);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('MATRICULAS_VER')")
    public MatriculaDetalleResponse obtener(@PathVariable Long id) {
        return matriculaService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('MATRICULAS_CREAR')")
    public MatriculaDetalleResponse crear(@Valid @RequestBody MatriculaRequest request) {
        return matriculaService.crear(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('MATRICULAS_EDITAR')")
    public MatriculaDetalleResponse actualizar(@PathVariable Long id,
                                               @RequestBody MatriculaUpdateRequest request) {
        return matriculaService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('MATRICULAS_ELIMINAR')")
    public void anular(@PathVariable Long id) {
        matriculaService.anular(id);
    }

    // Registra o corrige la nota de un módulo dentro de una matrícula.
    @PutMapping("/{idMatricula}/modulos/{idModulo}/nota")
    @PreAuthorize("hasAnyAuthority('NOTAS_CREAR','NOTAS_EDITAR')")
    public MatriculaDetalleResponse registrarNota(@PathVariable Long idMatricula,
                                                  @PathVariable Long idModulo,
                                                  @Valid @RequestBody NotaRequest request) {
        return matriculaService.registrarNota(idMatricula, idModulo, request);
    }
}