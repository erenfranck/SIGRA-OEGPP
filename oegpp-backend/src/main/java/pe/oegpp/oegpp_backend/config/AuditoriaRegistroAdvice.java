package pe.oegpp.oegpp_backend.config;

import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.lang.reflect.Method;

// Cuando un POST crea un registro, anota en la petición qué tabla y qué id se creó,
// para que AuditoriaInterceptor pueda guardar en la auditoría quién lo registró.
@RestControllerAdvice
public class AuditoriaRegistroAdvice implements ResponseBodyAdvice<Object> {

    public static final String ATTR_TABLA = "auditoria.tabla";
    public static final String ATTR_ID = "auditoria.registroId";

    @Override
    public boolean supports(MethodParameter returnType,
                            Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        try {
            if (body == null
                    || !"POST".equals(request.getMethod().name())
                    || !(request instanceof ServletServerHttpRequest servlet)) {
                return body;
            }
            // Al crear una matrícula el controlador devuelve MatriculaDetalleResponse (matrícula + módulos).
            Object objetivo = body;
            if ("MatriculaDetalleResponse".equals(body.getClass().getSimpleName())) {
                objetivo = body.getClass().getMethod("matricula").invoke(body);
                if (objetivo == null) {
                    return body;
                }
            }
            String[] destino = switch (objetivo.getClass().getSimpleName()) {
                case "ClienteResponse" -> new String[]{"clientes", "idCliente"};
                case "MatriculaResponse" -> new String[]{"matriculas", "idMatricula"};
                case "CertificadoResponse" -> new String[]{"certificados", "idCertificado"};
                case "DiplomaResponse" -> new String[]{"diplomas", "idDiploma"};
                case "CursoResponse" -> new String[]{"cursos", "idCurso"};
                case "ModuloResponse" -> new String[]{"modulos", "idModulo"};
                default -> null;
            };
            if (destino == null) {
                return body;
            }
            Method lector = objetivo.getClass().getMethod(destino[1]);
            if (lector.invoke(objetivo) instanceof Number id) {
                servlet.getServletRequest().setAttribute(ATTR_TABLA, destino[0]);
                servlet.getServletRequest().setAttribute(ATTR_ID, id.longValue());
            }
        } catch (Exception ignorada) {
            // La auditoría nunca debe romper la respuesta al usuario.
        }
        return body;
    }
}
