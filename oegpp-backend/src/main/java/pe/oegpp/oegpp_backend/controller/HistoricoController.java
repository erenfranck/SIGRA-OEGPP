package pe.oegpp.oegpp_backend.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import pe.oegpp.oegpp_backend.dto.HistoricoRequest;
import pe.oegpp.oegpp_backend.dto.HistoricoResponse;
import pe.oegpp.oegpp_backend.service.HistoricoService;

// Digitación de los registros que ya están escritos en los libros físicos.
@RestController
@RequestMapping("/api/historico")
public class HistoricoController {

    private final HistoricoService historicoService;

    public HistoricoController(HistoricoService historicoService) {
        this.historicoService = historicoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('CERTIFICADOS_EMITIR')")
    public HistoricoResponse registrar(@Valid @RequestBody HistoricoRequest request, Authentication auth) {
        if (request.diploma() != null && !tiene(auth, "DIPLOMAS_EMITIR")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tienes permiso para emitir diplomas");
        }
        if (request.idCliente() == null && !tiene(auth, "CLIENTES_CREAR")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tienes permiso para crear clientes");
        }
        return historicoService.registrar(request);
    }

    private boolean tiene(Authentication auth, String permiso) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals(permiso));
    }
}