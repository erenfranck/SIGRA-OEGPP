package pe.oegpp.oegpp_backend.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.oegpp.oegpp_backend.dto.RolResponse;
import pe.oegpp.oegpp_backend.service.UsuarioService;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
public class RolController {

    private final UsuarioService usuarioService;

    public RolController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROLES_VER')")
    public List<RolResponse> listar() {
        return usuarioService.listarRoles();
    }
}