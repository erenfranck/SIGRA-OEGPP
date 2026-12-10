package pe.oegpp.oegpp_backend.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.oegpp.oegpp_backend.dto.CertificadoResponse;
import pe.oegpp.oegpp_backend.dto.DiplomaResponse;
import pe.oegpp.oegpp_backend.dto.EmisionLoteRequest;
import pe.oegpp.oegpp_backend.dto.EmisionRequest;
import pe.oegpp.oegpp_backend.service.EmisionService;

import java.util.List;

// Emisión de certificados y diplomas a partir de una matrícula, indicando el libro.
@RestController
@RequestMapping("/api/matriculas")
public class EmisionController {

    private final EmisionService emisionService;

    public EmisionController(EmisionService emisionService) {
        this.emisionService = emisionService;
    }

    // Emite todos los certificados pendientes de la matrícula en un mismo libro de cursos.
    @PostMapping("/{idMatricula}/certificados")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('CERTIFICADOS_EMITIR')")
    public List<CertificadoResponse> emitirCertificados(@PathVariable Long idMatricula,
                                                        @Valid @RequestBody EmisionLoteRequest request) {
        return emisionService.emitirCertificados(idMatricula, request.idLibro());
    }

    // Emite el certificado de un solo módulo (libro, página y número de registro).
    @PostMapping("/{idMatricula}/modulos/{idModulo}/certificado")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('CERTIFICADOS_EMITIR')")
    public CertificadoResponse emitirCertificado(@PathVariable Long idMatricula,
                                                 @PathVariable Long idModulo,
                                                 @Valid @RequestBody EmisionRequest request) {
        return emisionService.emitirCertificado(idMatricula, idModulo, request);
    }

    // Emite el diploma del curso en un libro de diplomas (la matrícula debe estar culminada).
    @PostMapping("/{idMatricula}/diploma")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('DIPLOMAS_EMITIR')")
    public DiplomaResponse emitirDiploma(@PathVariable Long idMatricula,
                                         @Valid @RequestBody EmisionRequest request) {
        return emisionService.emitirDiploma(idMatricula, request);
    }
}