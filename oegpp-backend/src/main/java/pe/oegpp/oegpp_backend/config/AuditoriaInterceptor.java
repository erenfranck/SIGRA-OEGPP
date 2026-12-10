package pe.oegpp.oegpp_backend.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import pe.oegpp.oegpp_backend.service.AuditoriaService;

import java.net.InetAddress;
import java.util.Set;

// Registra en la tabla auditoria toda operación exitosa que cambia datos (POST, PUT, PATCH, DELETE).
@Component
public class AuditoriaInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AuditoriaInterceptor.class);
    private static final Set<String> METODOS = Set.of("POST", "PUT", "PATCH", "DELETE");

    private final AuditoriaService auditoriaService;

    public AuditoriaInterceptor(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        try {
            String metodo = request.getMethod();
            String ruta = request.getRequestURI();
            int estado = response.getStatus();
            if (!METODOS.contains(metodo)
        || estado < 200
        || estado >= 300
        || ruta.startsWith("/api/auth/")
        || ruta.equals("/api/historico")
        || ruta.equals("/api/historico/excel/previsualizar")) {
    return;
}

            Long idUsuario = null;
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
                Object uid = jwt.getClaim("uid");
                if (uid instanceof Number n) {
                    idUsuario = n.longValue();
                }
            }

            String[] partes = ruta.replaceFirst("^/api/?", "").split("/");
            String recurso = partes.length > 0 ? partes[0] : "";
            Long registroId = null;
            if (partes.length > 1 && partes[1].matches("\\d+")) {
                registroId = Long.parseLong(partes[1]);
            }

            String tabla = switch (recurso) {
                case "perfil" -> "usuarios";
                case "historico" -> "matriculas";
                default -> recurso.isEmpty() ? "desconocida" : recurso;
            };

            if (request.getAttribute(AuditoriaRegistroAdvice.ATTR_TABLA) instanceof String tablaCreada
                    && request.getAttribute(AuditoriaRegistroAdvice.ATTR_ID) instanceof Long idCreado) {
                tabla = tablaCreada;
                registroId = idCreado;
            }

            String accion;
            if ("DELETE".equals(metodo)) {
                accion = "ELIMINAR";
            } else if (ruta.endsWith("/anular")) {
                accion = "ANULAR";
            } else if (ruta.endsWith("/desactivar")) {
                accion = "DESACTIVAR";
            } else if (ruta.endsWith("/activar")) {
                accion = "ACTIVAR";
            } else if (ruta.endsWith("/password")) {
                accion = "CAMBIAR_PASSWORD";
            } else if (ruta.endsWith("/nota")) {
                accion = "REGISTRAR_NOTA";
            } else if (ruta.endsWith("/diploma")) {
                accion = "EMITIR_DIPLOMA";
            } else if (ruta.endsWith("/certificado") || ruta.endsWith("/certificados")) {
                accion = "EMITIR_CERTIFICADO";
            } else if ("historico".equals(recurso)) {
                accion = "REGISTRO_HISTORICO";
            } else if ("POST".equals(metodo)) {
                accion = "CREAR";
            } else {
                accion = "EDITAR";
            }

            InetAddress ip = null;
            try {
                ip = InetAddress.getByName(request.getRemoteAddr());
            } catch (Exception ignorada) {
                // sin IP si no se puede interpretar
            }

            auditoriaService.registrar(idUsuario, accion, tabla, registroId,
                    metodo + " " + ruta + " (HTTP " + estado + ")", ip);
        } catch (Exception e) {
            // La auditoría nunca debe romper la respuesta al usuario.
            log.error("No se pudo registrar la auditoría: {}", e.getMessage());
        }
    }
}