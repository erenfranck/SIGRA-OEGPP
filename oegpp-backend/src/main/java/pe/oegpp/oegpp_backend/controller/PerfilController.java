package pe.oegpp.oegpp_backend.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pe.oegpp.oegpp_backend.dto.CambioPasswordRequest;
import pe.oegpp.oegpp_backend.dto.UsuarioResponse;
import pe.oegpp.oegpp_backend.service.UsuarioService;

// Datos y contraseña del usuario que inició sesión. Solo requiere estar autenticado.
@RestController
@RequestMapping("/api/perfil")
public class PerfilController {

    private final UsuarioService usuarioService;

    public PerfilController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public UsuarioResponse miPerfil(@AuthenticationPrincipal Jwt jwt) {
        return usuarioService.obtener(((Number) jwt.getClaim("uid")).longValue());
    }

    @PatchMapping("/password")
    public void cambiarPassword(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CambioPasswordRequest request) {
        usuarioService.cambiarPropiaPassword(((Number) jwt.getClaim("uid")).longValue(),
                request.actualPassword(), request.nuevaPassword());
    }
}