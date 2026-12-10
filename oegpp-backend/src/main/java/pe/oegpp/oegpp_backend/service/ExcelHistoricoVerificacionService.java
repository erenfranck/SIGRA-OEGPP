package pe.oegpp.oegpp_backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.oegpp.oegpp_backend.entity.Cliente;
import pe.oegpp.oegpp_backend.entity.Curso;
import pe.oegpp.oegpp_backend.entity.Libro;
import pe.oegpp.oegpp_backend.repository.*;

import java.text.Normalizer;
import java.util.*;

@Service
public class ExcelHistoricoVerificacionService {

    private final ClienteRepository clientes;
    private final CursoRepository cursos;
    private final LibroRepository libros;
    private final DiplomaRepository diplomas;
    private final CertificadoRepository certificados;
    private final ExcelHistoricoValidacionService validador;

    public ExcelHistoricoVerificacionService(
            ClienteRepository clientes,
            CursoRepository cursos,
            LibroRepository libros,
            DiplomaRepository diplomas,
            CertificadoRepository certificados,
            ExcelHistoricoValidacionService validador) {

        this.clientes = clientes;
        this.cursos = cursos;
        this.libros = libros;
        this.diplomas = diplomas;
        this.certificados = certificados;
        this.validador = validador;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> verificar(
            List<Map<String, Object>> filas) {

        List<Map<String, Object>> validados = validador.validar(filas);
        List<Map<String, Object>> resultado = new ArrayList<>();

        Map<String, List<String>> datosPorFila = new HashMap<>();

        for (Map<String, Object> fila : filas) {
            Object numero = fila.get("fila");

            if (numero instanceof Number n) {
                @SuppressWarnings("unchecked")
                List<String> datos = (List<String>) fila.get("datos");
                datosPorFila.put(
                        texto(fila.get("hoja")) + "|" + n.intValue(), datos);
            }
        }

        for (Map<String, Object> registro : validados) {

            int fila = ((Number) registro.get("fila")).intValue();
            List<String> datos = datosPorFila.get(
                    texto(registro.get("hoja")) + "|" + fila);

            String tipo = texto(registro.get("tipo"));
            String dni = texto(registro.get("dni"));
            String curso = texto(registro.get("curso"));
            String numeroRegistro = texto(registro.get("numeroRegistro"));
            String nombreCompleto = celda(datos, 2);

            Optional<Cliente> clienteOpt = dni.isBlank()
                    ? Optional.empty()
                    : clientes.findByTipoDocumentoAndNumeroDocumento("DNI", dni);

            boolean clienteExiste = clienteOpt.isPresent();

            boolean cursoExiste = !curso.isBlank()
                    && buscarCurso(curso).isPresent();

            List<String> observaciones = new ArrayList<>();
            List<String> avisos = new ArrayList<>();

            @SuppressWarnings("unchecked")
            List<String> anteriores =
                    (List<String>) registro.get("observaciones");

            if (anteriores != null) observaciones.addAll(anteriores);

            if (clienteExiste) {
                if ("INACTIVO".equals(clienteOpt.get().getEstado())) {
                    observaciones.add(
                        "El cliente esta INACTIVO: activarlo antes de importar");
                }
            } else if (dni.matches("[0-9]{8}")) {
                if (!nombreCompleto.isBlank() && palabras(nombreCompleto) < 2) {
                    observaciones.add(
                        "Cliente nuevo: se necesita nombre y al menos un apellido");
                } else if (!nombreCompleto.isBlank()) {
                    avisos.add("AVISO: cliente nuevo, se creara al importar");
                }
            }

            if (!cursoExiste)
                observaciones.add(
                    "Curso no encontrado o inactivo en PostgreSQL (revisar el nombre)");

            // Columna 7 del Excel: libro (indice 6).
            String libroTexto = celda(datos, 6);

            // Columna 8 del Excel: folio (indice 7).
            String folioTexto = celda(datos, 7);

            String tipoLibro = tipo.equalsIgnoreCase("DIPLOMA")
                    ? "DIPLOMA" : "CURSO";

            Integer numeroLibro = numeroEntero(libroTexto);
            Integer folio = numeroEntero(folioTexto);

            Optional<Libro> libro = Optional.empty();

            if (numeroLibro != null) {
                libro = libros.findByTipoAndNumero(tipoLibro, numeroLibro);
            }

            boolean libroExiste = libro.isPresent();
            boolean duplicado = false;
            boolean folioOcupado = false;

            if (!libroExiste) {
                observaciones.add(
                    "Libro no encontrado o numero de libro no reconocido"
                );
            } else {

                Long idLibro = libro.get().getIdLibro();

                if (!numeroRegistro.isBlank()) {
                    if (tipo.equalsIgnoreCase("DIPLOMA")) {
                        duplicado = !diplomas
                            .findByLibroIdLibroAndNumeroRegistro(
                                idLibro, numeroRegistro).isEmpty();
                    } else if (tipo.equalsIgnoreCase("CERTIFICADO")) {
                        duplicado = !certificados
                            .findByLibroIdLibroAndNumeroRegistro(
                                idLibro, numeroRegistro).isEmpty();
                    }
                }

                if (folio != null) {
                    if (tipo.equalsIgnoreCase("DIPLOMA")) {
                        folioOcupado = !diplomas
                            .findByLibroIdLibroAndFolio(
                                idLibro, folio).isEmpty();
                    } else if (tipo.equalsIgnoreCase("CERTIFICADO")) {
                        folioOcupado = !certificados
                            .findByLibroIdLibroAndFolio(
                                idLibro, folio).isEmpty();
                    }
                }
            }

            if (duplicado)
                observaciones.add(
                    "Numero de registro ya existente en PostgreSQL"
                );

            if (folioOcupado)
                observaciones.add(
                    "El folio tiene documentos registrados: revisar"
                );

            String estado = observaciones.isEmpty() ? "VALIDO" : "OBSERVADO";

            List<String> mensajes = new ArrayList<>(observaciones);
            mensajes.addAll(avisos);

            Map<String, Object> item = new LinkedHashMap<>(registro);

            item.put("clienteExiste", clienteExiste);
            item.put("clienteNuevo", !clienteExiste && !avisos.isEmpty());
            item.put("cursoExiste", cursoExiste);
            item.put("libroExiste", libroExiste);
            item.put("numeroLibro", numeroLibro);
            item.put("folio", folio);
            item.put("duplicado", duplicado);
            item.put("folioOcupado", folioOcupado);
            item.put("observaciones", mensajes);
            item.put("estado", estado);

            resultado.add(item);
        }

        return resultado;
    }

    // Busca el curso ignorando tildes, mayusculas y espacios repetidos.
    @Transactional(readOnly = true)
    public Optional<Curso> buscarCurso(String nombre) {
        String buscado = normalizar(nombre);
        if (buscado.isEmpty()) return Optional.empty();

        return cursos.findAll().stream()
                .filter(c -> "ACTIVO".equals(c.getEstado()))
                .filter(c -> buscado.equals(normalizar(c.getNombre())))
                .findFirst();
    }

    private static String normalizar(String texto) {
        if (texto == null) return "";
        String sin = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sin.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    private int palabras(String texto) {
        String t = texto == null ? "" : texto.trim();
        return t.isEmpty() ? 0 : t.split("\\s+").length;
    }

    private String texto(Object valor) {
        return valor == null ? "" : valor.toString().trim();
    }

    private String celda(List<String> datos, int indice) {
        if (datos == null || indice >= datos.size()) return "";
        return texto(datos.get(indice));
    }

    private Integer numeroEntero(String valor) {
        if (valor == null || !valor.trim().matches("[0-9]+"))
            return null;

        try {
            return Integer.valueOf(valor.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}