package pe.oegpp.oegpp_backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import pe.oegpp.oegpp_backend.repository.*;
import pe.oegpp.oegpp_backend.entity.*;
import pe.oegpp.oegpp_backend.dto.*;

import java.time.LocalDate;
import java.util.*;

@Service
public class ExcelHistoricoImportacionService {

    private final ExcelHistoricoVerificacionService verificador;
    private final ClienteRepository clientes;
    private final CursoRepository cursos;
    private final LibroRepository libros;
    private final HistoricoService historico;

    public ExcelHistoricoImportacionService(
            ExcelHistoricoVerificacionService verificador,
            ClienteRepository clientes,
            CursoRepository cursos,
            LibroRepository libros,
            HistoricoService historico) {

        this.verificador = verificador;
        this.clientes = clientes;
        this.cursos = cursos;
        this.libros = libros;
        this.historico = historico;
    }

    @Transactional
    public Map<String, Object> importar(
            List<Map<String, Object>> filas) {

        List<Map<String, Object>> registros =
                verificador.verificar(filas);

        if (registros.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "El Excel no contiene registros para importar");
        }

        boolean observados = registros.stream()
                .anyMatch(r -> !"VALIDO".equals(r.get("estado")));

        if (observados) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Importacion bloqueada: existen registros observados");
        }

        Map<String, List<String>> datosPorFila = new HashMap<>();

        for (Map<String, Object> fila : filas) {
            Object numero = fila.get("fila");

            if (numero instanceof Number n) {
                @SuppressWarnings("unchecked")
                List<String> datos = (List<String>) fila.get("datos");

                datosPorFila.put(
                        texto(fila.get("hoja")) + "|" + n.intValue(),
                        datos
                );
            }
        }

        List<HistoricoRequest> solicitudes = new ArrayList<>();

        for (Map<String, Object> registro : registros) {

            String tipo = texto(registro.get("tipo"));

            if (!"DIPLOMA".equalsIgnoreCase(tipo)) {
                throw new ResponseStatusException(
                        HttpStatus.UNPROCESSABLE_ENTITY,
                        "Importacion de certificados pendiente: falta identificar el modulo");
            }

            String dni = texto(registro.get("dni"));
            String nombreCurso = texto(registro.get("curso"));

            Cliente cliente = clientes
                    .findByTipoDocumentoAndNumeroDocumento("DNI", dni)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.UNPROCESSABLE_ENTITY,
                            "Cliente no encontrado: " + dni));

            Curso curso = cursos.findByNombre(nombreCurso)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.UNPROCESSABLE_ENTITY,
                            "Curso no encontrado: " + nombreCurso));

            Integer numeroLibro = (Integer) registro.get("numeroLibro");

            Libro libro = libros.findByTipoAndNumero(
                    "DIPLOMA", numeroLibro
            ).orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Libro no encontrado"));

            String clave = texto(registro.get("hoja"))
                    + "|" + registro.get("fila");

            List<String> datos = datosPorFila.get(clave);

            if (datos == null) {
                throw new ResponseStatusException(
                        HttpStatus.UNPROCESSABLE_ENTITY,
                        "No se encontraron los datos de la fila " + clave);
            }

            String fechaTexto = celda(datos, 11);
            LocalDate fecha;

            try {
                fecha = LocalDate.parse(fechaTexto);
            } catch (Exception e) {
                throw new ResponseStatusException(
                        HttpStatus.UNPROCESSABLE_ENTITY,
                        "Fecha de emision invalida en " + clave);
            }

            if (fecha.isAfter(LocalDate.now())) {
                throw new ResponseStatusException(
                        HttpStatus.UNPROCESSABLE_ENTITY,
                        "Fecha de emision futura en " + clave);
            }

            Integer folio = enteroOpcional(celda(datos, 7));
            Integer horas = enteroOpcional(celda(datos, 12));

            DiplomaHistoricoRequest diploma =
                    new DiplomaHistoricoRequest(
                            libro.getIdLibro(),
                            folio,
                            texto(registro.get("numeroRegistro")),
                            fecha,
                            horas
                    );

            solicitudes.add(new HistoricoRequest(
                    cliente.getIdCliente(),
                    null,
                    curso.getIdCurso(),
                    List.of(),
                    diploma
            ));
        }

        // Seguridad: no habilitar la emision hasta completar
        // los controles de identidad, duplicados y codigo original.
        throw new ResponseStatusException(
                HttpStatus.NOT_IMPLEMENTED,
                "Solicitudes preparadas: " + solicitudes.size()
                        + ". Falta habilitar el guardado seguro");
    }

    private String texto(Object valor) {
        return valor == null ? "" : valor.toString().trim();
    }

    private String celda(List<String> datos, int indice) {
        return datos == null || indice >= datos.size()
                ? "" : texto(datos.get(indice));
    }

    private Integer enteroOpcional(String valor) {
        if (valor.isBlank()) return null;

        try {
            int numero = Integer.parseInt(valor);
            if (numero <= 0) throw new NumberFormatException();
            return numero;
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Valor numerico invalido: " + valor);
        }
    }
}