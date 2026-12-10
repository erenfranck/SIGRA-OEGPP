
package pe.oegpp.oegpp_backend.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

public final class UsuarioActual {

    private UsuarioActual() {
    }

    public static Long obtenerId() {
        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException(
                    "No existe un usuario autenticado"
            );
        }

        if (!(auth.getPrincipal() instanceof Jwt jwt)) {
            throw new IllegalStateException(
                    "La autenticación no contiene un JWT válido"
            );
        }

        Object uid = jwt.getClaim("uid");

        if (!(uid instanceof Number numero)) {
            throw new IllegalStateException(
                    "El JWT no contiene un ID de usuario válido"
            );
        }

        return numero.longValue();
    }
}
