package pe.oegpp.oegpp_backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.oegpp.oegpp_backend.dto.VerificacionResponse;
import pe.oegpp.oegpp_backend.service.EmisionService;

// Verificación pública: no requiere token.
@RestController
@RequestMapping("/api/public")
public class VerificacionController {

    private final EmisionService emisionService;

    public VerificacionController(EmisionService emisionService) {
        this.emisionService = emisionService;
    }

    @GetMapping("/verificar/{codigo}")
    public VerificacionResponse verificar(@PathVariable String codigo) {
        return emisionService.verificar(codigo);
    }
}