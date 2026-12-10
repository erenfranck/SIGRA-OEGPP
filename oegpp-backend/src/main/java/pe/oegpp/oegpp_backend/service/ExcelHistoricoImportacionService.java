package pe.oegpp.oegpp_backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.oegpp.oegpp_backend.dto.*;
import pe.oegpp.oegpp_backend.entity.*;
import pe.oegpp.oegpp_backend.repository.*;

import java.time.LocalDate;
import java.util.*;

@Service
public class ExcelHistoricoImportacionService {

    private static final Set<String> PARTICULAS =
            Set.of("DE", "DEL", "LA", "LAS", "LOS", "Y", "SAN", "SANTA");

    private final ExcelHistoricoVerificacionService verificador;
    private final ClienteRepository clientes;
    private final CursoRepository cursos;
    private final LibroRepository libros;
    private final DiplomaRepository diplomas;
    private final HistoricoService historico;

    public ExcelHistoricoImportacionService(
            ExcelHistoricoVerificacionService verificador,
            ClienteRepository clientes,
            CursoRepository cursos,
            LibroRepository libros,
            DiplomaRepository diplomas,
            HistoricoService historico) {
        this.verificador = verificador;
        this.clientes = clientes;
        this.cursos = cursos;
        this.libros = libros;
        this.diplomas = diplomas;
        this.historico = historico;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> importar(
            List<Map<String, Object>> filas) {

        List<Map<String, Object>> registros =
                verificador.verificar(filas);

        if (registros.isEmpty() ||
                registros.stream().anyMatch(
                    r -> !"VALIDO".equals(r.get("estado")))) {
            throw error("El archivo esta vacio o tiene registros observados");
        }

        Map<String, List<String>> datosPorFila = new HashMap<>();

        for (Map<String, Object> fila : filas) {
            Object numero = fila.get("fila");
            Object datos = fila.get("datos");

            if (numero instanceof Number n && datos instanceof List<?> lista) {
                List<String> valores = new ArrayList<>();
                for (Object valor : lista) {
                    valores.add(texto(valor));
                }
                datosPorFila.put(
                    texto(fila.get("hoja")) + "|" + n.intValue(),
                    valores
                );
            }
        }

        List<HistoricoRequest> solicitudes = new ArrayList<>();
        List<String> codigos = new ArrayList<>();
        Set<String> codigosArchivo = new HashSet<>();
        Set<String> registrosArchivo = new HashSet<>();
        Set<String> foliosArchivo = new HashSet<>();
        Set<String> matriculasArchivo = new HashSet<>();

        for (Map<String, Object> registro : registros) {
            String clave = texto(registro.get("hoja"))
                    + "|" + registro.get("fila");

            List<String> datos = datosPorFila.get(clave);
            if (datos == null) {
                throw error("No se encontraron los datos de " + clave);
            }

            String tipo = celda(datos, 0);
            if (!"DIPLOMA".equalsIgnoreCase(tipo)) {
                throw error("Solo se permiten diplomas. Fila: " + clave);
            }

            String codigo = celda(datos, 1);
            String dni = celda(datos, 3);
            String nombreCurso = celda(datos, 4);
            String numeroRegistro = celda(datos, 5);
            Integer numeroLibro = entero(celda(datos, 6), "libro");
            Integer folio = entero(celda(datos, 7), "folio");
            Integer horas = celda(datos, 12).isBlank()
                    ? null : entero(celda(datos, 12), "horas");

            if (codigo.isBlank() || codigo.length() > 100) {
                throw error("Codigo historico obligatorio, maximo 100 caracteres: " + clave);
            }

            if (numeroRegistro.isBlank() || numeroRegistro.length() > 50) {
                throw error("Numero de registro invalido: " + clave);
            }

            if (!dni.matches("[0-9]{8}")) {
                throw error("DNI invalido: " + clave);
            }

            if (!codigosArchivo.add(codigo)) {
                throw error("Codigo historico repetido: " + codigo);
            }

            if (diplomas.existsByCodigoHistorico(codigo)) {
                throw error("Codigo historico ya registrado: " + codigo);
            }

            // Si el cliente no existe se crea con los datos del Excel.
            Optional<Cliente> clienteExistente = clientes
                .findByTipoDocumentoAndNumeroDocumento("DNI", dni);

            Long idClienteExistente = clienteExistente
                .map(Cliente::getIdCliente).orElse(null);

            ClienteHistoricoRequest datosCliente = null;

            if (clienteExistente.isEmpty()) {
                String[] partes = dividirNombre(celda(datos, 2));
                if (partes == null) {
                    throw error("Para crear el cliente nuevo se necesita nombre y apellido: " + clave);
                }
                datosCliente = new ClienteHistoricoRequest(
                    "DNI", dni, partes[0], partes[1], partes[2]
                );
            }

            Curso curso = verificador.buscarCurso(nombreCurso)
                .orElseThrow(() -> error("Curso no encontrado: " + nombreCurso));

            Libro libro = libros.findByTipoAndNumero("DIPLOMA", numeroLibro)
                .orElseThrow(() -> error("Libro no encontrado: " + numeroLibro));

            if (!"ACTIVO".equals(libro.getEstado())) {
                throw error("Libro inactivo: " + numeroLibro);
            }

            Long idLibro = libro.getIdLibro();

            String llaveRegistro = idLibro + "|" + numeroRegistro;
            String llaveFolio = idLibro + "|" + folio;
            String llaveMatricula = dni + "|" + curso.getIdCurso();

            if (!registrosArchivo.add(llaveRegistro)) {
                throw error("Numero de registro duplicado en el Excel: " + clave);
            }

            if (!foliosArchivo.add(llaveFolio)) {
                throw error("Folio duplicado en el Excel: " + clave);
            }

            if (!matriculasArchivo.add(llaveMatricula)) {
                throw error("Cliente y curso repetidos en el Excel: " + clave);
            }

            if (!diplomas.findByLibroIdLibroAndNumeroRegistro(
                    idLibro, numeroRegistro).isEmpty()) {
                throw error("Numero de registro ocupado: " + clave);
            }

            if (!diplomas.findByLibroIdLibroAndFolio(
                    idLibro, folio).isEmpty()) {
                throw error("Folio ocupado: " + clave);
            }

            LocalDate fecha;
            try {
                fecha = LocalDate.parse(celda(datos, 11));
            } catch (Exception e) {
                throw error("Fecha de emision invalida: " + clave);
            }

            if (fecha.isAfter(LocalDate.now())) {
                throw error("Fecha de emision futura: " + clave);
            }

            DiplomaHistoricoRequest diploma =
                new DiplomaHistoricoRequest(
                    idLibro, folio, numeroRegistro, fecha, horas
                );

            solicitudes.add(new HistoricoRequest(
                idClienteExistente,
                datosCliente,
                curso.getIdCurso(),
                List.of(),
                diploma
            ));

            codigos.add(codigo);
        }

        // Se guarda el lote dentro de una unica transaccion.
        // Cualquier excepcion revierte todos los cambios.
        List<Long> ids = new ArrayList<>();

        for (int i = 0; i < solicitudes.size(); i++) {
            HistoricoResponse resultado =
                    historico.registrar(solicitudes.get(i));

            Diploma diploma = diplomas
                .findByMatriculaIdMatricula(resultado.idMatricula())
                .orElseThrow(() -> new IllegalStateException(
                    "No se encontro el diploma recien registrado"
                ));

            diploma.setCodigoHistorico(codigos.get(i));
            diplomas.save(diploma);
            ids.add(diploma.getIdDiploma());
        }

        diplomas.flush();

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("mensaje", "Importacion completada");
        respuesta.put("totalImportados", ids.size());
        respuesta.put("idsDiplomas", ids);
        return respuesta;
    }

    // Los dos ultimos bloques son apellidos; el resto, nombres.
    // Devuelve {nombres, apellidoPaterno, apellidoMaterno} o null.
    private String[] dividirNombre(String completo) {
        String limpio = completo == null ? "" : completo.trim();
        if (limpio.isEmpty()) return null;

        String[] p = limpio.split("\\s+");
        if (p.length < 2) return null;
        if (p.length == 2) return new String[] { p[0], p[1], null };

        int iniMaterno = inicioApellido(p, p.length, 2);
        int iniPaterno = inicioApellido(p, iniMaterno, 1);

        return new String[] {
            String.join(" ", Arrays.copyOfRange(p, 0, iniPaterno)),
            String.join(" ", Arrays.copyOfRange(p, iniPaterno, iniMaterno)),
            String.join(" ", Arrays.copyOfRange(p, iniMaterno, p.length))
        };
    }

    private int inicioApellido(String[] p, int fin, int minimo) {
        int i = fin - 1;
        while (i - 1 >= minimo
                && PARTICULAS.contains(p[i - 1].toUpperCase(Locale.ROOT))) {
            i--;
        }
        return i;
    }

    private String texto(Object valor) {
        return valor == null ? "" : valor.toString().trim();
    }

    private String celda(List<String> datos, int indice) {
        return indice >= datos.size() ? "" : texto(datos.get(indice));
    }

    private Integer entero(String valor, String campo) {
        try {
            int n = Integer.parseInt(valor);
            if (n <= 0) throw new NumberFormatException();
            return n;
        } catch (NumberFormatException e) {
            throw error("Valor invalido para " + campo + ": " + valor);
        }
    }

    private ResponseStatusException error(String mensaje) {
        return new ResponseStatusException(
            HttpStatus.UNPROCESSABLE_ENTITY, mensaje
        );
    }
}