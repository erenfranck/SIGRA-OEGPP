package pe.oegpp.oegpp_backend.dto;

import java.util.List;

public record LoginResponse(
        String token,
        String tipo,
        long expiraEnSegundos,
        String usuario,
        String rol,
        List<String> permisos) {
}