package pe.oegpp.oegpp_backend.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pe.oegpp.oegpp_backend.dto.PasswordResetRequest;
import pe.oegpp.oegpp_backend.dto.UsuarioRequest;
import pe.oegpp.oegpp_backend.dto.UsuarioResponse;
import pe.oegpp.oegpp_backend.dto.UsuarioUpdateRequest;
import pe.oegpp.oegpp_backend.service.UsuarioService;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('USUARIOS_VER')")
    public List<UsuarioResponse> buscar(@RequestParam(required = false) String buscar,
                                        @RequestParam(required = false) String estado) {
        return usuarioService.buscar(buscar, estado);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('USUARIOS_VER')")
    public UsuarioResponse obtener(@PathVariable Long id) {
        return usuarioService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('USUARIOS_CREAR')")
    public UsuarioResponse crear(@Valid @RequestBody UsuarioRequest request) {
        return usuarioService.crear(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('USUARIOS_EDITAR')")
    public UsuarioResponse actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioUpdateRequest request) {
        return usuarioService.actualizar(id, request);
    }

    @PatchMapping("/{id}/password")
    @PreAuthorize("hasAuthority('USUARIOS_EDITAR')")
    public void reiniciarPassword(@PathVariable Long id, @Valid @RequestBody PasswordResetRequest request) {
        usuarioService.reiniciarPassword(id, request.nuevaPassword());
    }

    @PatchMapping("/{id}/desactivar")
    @PreAuthorize("hasAuthority('USUARIOS_ELIMINAR')")
    public UsuarioResponse desactivar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        Long actual = ((Number) jwt.getClaim("uid")).longValue();
        return usuarioService.cambiarEstado(id, "INACTIVO", actual);
    }

    @PatchMapping("/{id}/activar")
    @PreAuthorize("hasAuthority('USUARIOS_EDITAR')")
    public UsuarioResponse activar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        Long actual = ((Number) jwt.getClaim("uid")).longValue();
        return usuarioService.cambiarEstado(id, "ACTIVO", actual);
    }
}