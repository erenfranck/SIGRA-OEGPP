package pe.oegpp.oegpp_backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.oegpp.oegpp_backend.dto.*;
import pe.oegpp.oegpp_backend.entity.*;
import pe.oegpp.oegpp_backend.repository.*;
import pe.oegpp.oegpp_backend.config.UsuarioActual;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class HistoricoService {

    private static final List<String> INACTIVAS = List.of("CANCELADO", "ANULADO");
    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ClienteRepository clienteRepository;
    private final CursoRepository cursoRepository;
    private final ModuloRepository moduloRepository;
    private final MatriculaRepository matriculaRepository;
    private final MatriculaModuloRepository matriculaModuloRepository;
    private final CertificadoRepository certificadoRepository;
    private final DiplomaRepository diplomaRepository;
    private final LibroRepository libroRepository;
    private final AuditoriaService auditoriaService;

    public HistoricoService(ClienteRepository clienteRepository,
                            CursoRepository cursoRepository,
                            ModuloRepository moduloRepository,
                            MatriculaRepository matriculaRepository,
                            MatriculaModuloRepository matriculaModuloRepository,
                            CertificadoRepository certificadoRepository,
                            DiplomaRepository diplomaRepository,
                            LibroRepository libroRepository,
                            AuditoriaService auditoriaService) {
        this.clienteRepository = clienteRepository;
        this.cursoRepository = cursoRepository;
        this.moduloRepository = moduloRepository;
        this.matriculaRepository = matriculaRepository;
        this.matriculaModuloRepository = matriculaModuloRepository;
        this.certificadoRepository = certificadoRepository;
        this.diplomaRepository = diplomaRepository;
        this.libroRepository = libroRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional
    public HistoricoResponse registrar(HistoricoRequest r) {
        List<CertificadoHistoricoRequest> certs = r.certificados() == null ? List.of() : r.certificados();
        DiplomaHistoricoRequest dip = r.diploma();
        if (certs.isEmpty() && dip == null) {
            throw error(HttpStatus.BAD_REQUEST, "Indica al menos un certificado o el diploma");
        }
        Set<Long> vistos = new HashSet<>();
        for (CertificadoHistoricoRequest c : certs) {
            if (c.idModulo() != null && !vistos.add(c.idModulo())) {
                throw error(HttpStatus.BAD_REQUEST, "El módulo " + c.idModulo() + " está repetido en la solicitud");
            }
        }

        Cliente cliente = resolverCliente(r);
        Curso curso = cursoRepository.findById(r.idCurso())
                .orElseThrow(() -> error(HttpStatus.BAD_REQUEST, "El curso indicado no existe"));

        LocalDate primera = null;

        for (CertificadoHistoricoRequest c : certs) {
            LocalDate fecha = c.fechaEmision();

            if (fecha != null &&
                    (primera == null || fecha.isBefore(primera))) {
                primera = fecha;
            }
        }

        if (dip != null && dip.fechaEmision() != null &&
                (primera == null || dip.fechaEmision().isBefore(primera))) {
            primera = dip.fechaEmision();
        }

        Optional<Matricula> existente = matriculaRepository
                .findFirstByClienteIdClienteAndCursoIdCursoAndEstadoNotIn(
                        cliente.getIdCliente(), curso.getIdCurso(), INACTIVAS);
        Matricula m;
        List<MatriculaModulo> filas;
        if (existente.isPresent()) {
            m = existente.get();
            filas = matriculaModuloRepository.findByMatriculaIdMatricula(m.getIdMatricula());
        } else {
            m = nuevaMatricula(cliente, curso, primera);
            filas = nuevasFilas(m, curso);
        }

        // Certificados de cada módulo
        List<Certificado> creados = new ArrayList<>();
        for (CertificadoHistoricoRequest c : certs) {
            MatriculaModulo mm = c.idModulo() != null
                    ? buscarFila(filas, c.idModulo())
                    : null;

            if (mm != null && INACTIVAS.contains(mm.getEstado())) {
                throw error(HttpStatus.CONFLICT, "El módulo " + mm.getModulo().getNombre() + " está anulado en esta matrícula");
            }
            Libro libro = libroPara(c.idLibro(), "CURSO");

            String numeroHistorico = limpiar(c.numeroRegistro());

            if (libro != null && numeroHistorico != null) {
                boolean duplicado = certificadoRepository
                        .findByLibroIdLibroAndNumeroRegistro(
                                libro.getIdLibro(), numeroHistorico)
                        .stream()
                        .anyMatch(cert -> "EMITIDO".equals(cert.getEstado()));

                if (duplicado) {
                    throw error(HttpStatus.CONFLICT,
                            "Ya existe un certificado emitido con el mismo libro y número de registro");
                }
            }
            Optional<Certificado> ex = c.idModulo() != null
                    ? certificadoRepository.findByMatriculaIdMatriculaAndModuloIdModulo(m.getIdMatricula(), c.idModulo())
                    : Optional.empty();
            if (ex.isPresent() && "EMITIDO".equals(ex.get().getEstado())) {
                throw error(HttpStatus.CONFLICT,
                        "Ya existe un certificado emitido para el módulo " + mm.getModulo().getNombre());
            }

            if (mm != null) {
                mm.setEstado("CULMINADO");
                if (mm.getFechaInicio() == null && c.fechaEmision() != null) {
                    mm.setFechaInicio(c.fechaEmision());
                }
                if (c.fechaEmision() != null) {
                    mm.setFechaCulminacion(c.fechaEmision());
                }
            }

            boolean nuevo = ex.isEmpty();
            Certificado cert;
            if (nuevo) {
                cert = new Certificado();
                cert.setMatricula(m);
                cert.setModulo(mm != null ? mm.getModulo() : null);
                cert.setCodigoCertificado("TMP-" + UUID.randomUUID());
                cert.setObservaciones("Registro histórico de libro físico");
            } else {
                cert = ex.get();
                cert.setObservaciones(agregarNota(cert.getObservaciones(),
                        "Reemitido (registro histórico) el " + LocalDate.now()));
            
            }
            cert.setCodigoVerificacion(nuevoCodigoVerificacion());
            cert.setLibro(libro);
            cert.setFolio(c.folio());
            cert.setNumeroRegistro(limpiar(c.numeroRegistro()));
            cert.setFechaEmision(c.fechaEmision());
            cert.setHorasAcademicas(c.horasAcademicas() != null
                    ? c.horasAcademicas()
                    : mm != null ? mm.getModulo().getHorasAcademicas() : null);
            cert.setEstado("EMITIDO");
            cert = certificadoRepository.save(cert);

            if (nuevo) {
                cert.setCodigoCertificado(String.format(
                        "CERT-%d-%06d",
                        Year.now().getValue(),
                        cert.getIdCertificado()
                ));
            }

            creados.add(cert);

            // Auditoría del certificado histórico
            auditoriaService.registrar(
                    UsuarioActual.obtenerId(),
                    nuevo ? "CREAR_CERTIFICADO" : "REEMITIR_CERTIFICADO",
                    "certificados",
                    cert.getIdCertificado(),
                    "Origen: MANUAL. Registro histórico de certificado "
                            + cert.getCodigoCertificado(),
                    null
            );
        }

        // Actualizar el estado de la matrícula
        recalcular(m, filas);

        // Diploma del curso
        Diploma diploma = null;
        if (dip != null) {
            diploma = emitirDiploma(m, curso, filas, dip);

// Auditoría del diploma histórico
auditoriaService.registrar(
        UsuarioActual.obtenerId(),
        "CREAR_DIPLOMA",
        "diplomas",
        diploma.getIdDiploma(),
        "Origen: MANUAL. Registro histórico de diploma "
                + diploma.getCodigoDiploma(),
        null
);

        }

        List<CertificadoResponse> certResp = creados.stream()
                .sorted(Comparator.comparing(
                        (Certificado c) -> c.getModulo() != null ? c.getModulo().getOrden() : null,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .map(CertificadoResponse::de).toList();
        return new HistoricoResponse(ClienteResponse.de(cliente), m.getIdMatricula(), m.getCodigoMatricula(),
                m.getEstado(), certResp, diploma == null ? null : DiplomaResponse.de(diploma));
    }

    private Diploma emitirDiploma(Matricula m, Curso curso, List<MatriculaModulo> filas, DiplomaHistoricoRequest dip) {
        Libro libro = libroPara(dip.idLibro(), "DIPLOMA");
        Optional<Diploma> ex = diplomaRepository.findByMatriculaIdMatricula(m.getIdMatricula());
        if (ex.isPresent() && "EMITIDO".equals(ex.get().getEstado())) {
            throw error(HttpStatus.CONFLICT, "Ya existe un diploma emitido para esta matrícula");
        }
        LocalDate culminacion = null;
        for (MatriculaModulo mm : filas) {
            if (!INACTIVAS.contains(mm.getEstado()) && mm.getFechaCulminacion() != null
                    && (culminacion == null || mm.getFechaCulminacion().isAfter(culminacion))) {
                culminacion = mm.getFechaCulminacion();
            }
        }
        if (culminacion == null) {
            culminacion = dip.fechaEmision();
        }

        boolean nuevo = ex.isEmpty();
        Diploma d;
        if (nuevo) {
            d = new Diploma();
            d.setMatricula(m);
            d.setCodigoDiploma("TMP-" + UUID.randomUUID());
            d.setObservaciones("Registro histórico de libro físico");
        } else {
            d = ex.get();
            d.setObservaciones(agregarNota(d.getObservaciones(),
                    "Reemitido (registro histórico) el " + LocalDate.now()));
        }
        d.setCodigoVerificacion(nuevoCodigoVerificacion());
        d.setLibro(libro);
        d.setFolio(dip.folio());
        d.setNumeroRegistro(limpiar(dip.numeroRegistro()));
        d.setFechaEmision(dip.fechaEmision());
        d.setFechaCulminacion(culminacion);
        d.setHorasAcademicas(dip.horasAcademicas() != null ? dip.horasAcademicas() : curso.getHorasAcademicas());
        d.setEstado("EMITIDO");
        d = diplomaRepository.save(d);
        if (nuevo) {
            d.setCodigoDiploma(String.format("DIP-%d-%06d", Year.now().getValue(), d.getIdDiploma()));
        }
        return d;
    }

    // ---------- persona ----------

    private Cliente resolverCliente(HistoricoRequest r) {
        if (r.idCliente() != null) {
            return clienteRepository.findById(r.idCliente())
                    .orElseThrow(() -> error(HttpStatus.BAD_REQUEST, "El cliente indicado no existe"));
        }
        ClienteHistoricoRequest d = r.cliente();
        if (d == null) {
            throw error(HttpStatus.BAD_REQUEST, "Indica idCliente o los datos de la persona en \"cliente\"");
        }
        String numero = limpiar(d.numeroDocumento());
        String tipo = "OTRO";
        if (numero != null) {
            String t = limpiar(d.tipoDocumento());
            tipo = (t == null) ? "DNI" : t.toUpperCase();
            if ("DNI".equals(tipo) && !numero.matches("\\d{8}")) {
                throw error(HttpStatus.BAD_REQUEST, "El DNI debe tener exactamente 8 dígitos");
            }
            Optional<Cliente> ya = clienteRepository.findByTipoDocumentoAndNumeroDocumento(tipo, numero);
            if (ya.isPresent()) {
                return ya.get();
            }
        }
        Cliente c = new Cliente();
        c.setTipoDocumento(tipo);
        c.setNumeroDocumento(numero != null ? numero : "SD-TMP-" + UUID.randomUUID().toString().substring(0, 8));
        c.setNombres(d.nombres().trim());
        c.setApellidoPaterno(d.apellidoPaterno().trim());
        c.setApellidoMaterno(limpiar(d.apellidoMaterno()));
        c.setEstado("ACTIVO");
        c = clienteRepository.save(c);
        if (numero == null) {
            c.setNumeroDocumento(String.format("SD-%06d", c.getIdCliente()));
        }
        return c;
    }

    // ---------- matrícula ----------

    private Matricula nuevaMatricula(Cliente cliente, Curso curso, LocalDate fecha) {
        Matricula m = new Matricula();
        m.setCliente(cliente);
        m.setCurso(curso);
        m.setCodigoMatricula("TMP-" + UUID.randomUUID());
        m.setFechaMatricula(fecha != null ? fecha : LocalDate.now());
        m.setEstado("EN_PROCESO");
        m.setObservaciones("Registro histórico de libro físico");
        m = matriculaRepository.save(m);
        m.setCodigoMatricula(String.format("MAT-%d-%06d", Year.now().getValue(), m.getIdMatricula()));
        return m;
    }

    private List<MatriculaModulo> nuevasFilas(Matricula m, Curso curso) {
        List<Modulo> modulos = moduloRepository.findByCursoIdCursoOrderByOrdenAsc(curso.getIdCurso())
                .stream().filter(mod -> "ACTIVO".equals(mod.getEstado())).toList();
        List<MatriculaModulo> filas = new ArrayList<>();
        for (Modulo mod : modulos) {
            MatriculaModulo mm = new MatriculaModulo();
            mm.setMatricula(m);
            mm.setModulo(mod);
            filas.add(matriculaModuloRepository.save(mm));
        }
        return filas;
    }

    private MatriculaModulo buscarFila(List<MatriculaModulo> filas, Long idModulo) {
        for (MatriculaModulo mm : filas) {
            if (mm.getModulo().getIdModulo().equals(idModulo)) {
                return mm;
            }
        }
        throw error(HttpStatus.BAD_REQUEST, "El módulo " + idModulo + " no pertenece a ese curso (o está inactivo)");
    }

    // Igual que en MatriculaService, pero sin exigir notas: los libros no las tienen.
    private void recalcular(Matricula m, List<MatriculaModulo> todos) {
        List<MatriculaModulo> vigentes = todos.stream()
                .filter(x -> !INACTIVAS.contains(x.getEstado())).toList();
        boolean completa = !vigentes.isEmpty()
                && vigentes.stream().allMatch(x -> "CULMINADO".equals(x.getEstado()));
        if (completa) {
            List<BigDecimal> notas = vigentes.stream().map(MatriculaModulo::getNota)
                    .filter(Objects::nonNull).toList();
            if (notas.isEmpty()) {
                m.setNotaFinal(null);
            } else {
                BigDecimal suma = notas.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
                m.setNotaFinal(suma.divide(BigDecimal.valueOf(notas.size()), 2, RoundingMode.HALF_UP));
            }
            m.setEstado("CULMINADO");
            vigentes.stream().map(MatriculaModulo::getFechaCulminacion).filter(Objects::nonNull)
                    .max(Comparator.naturalOrder()).ifPresent(m::setFechaFin);
        } else {
            m.setNotaFinal(null);
            m.setEstado("EN_PROCESO");
        }
    }

    // ---------- auxiliares ----------

    private Libro libroPara(Long idLibro, String tipoEsperado) {
        // En registros historicos, el libro puede ser desconocido.
        if (idLibro == null) {
            return null;
        }
        Libro libro = libroRepository.findById(idLibro)
                .orElseThrow(() -> error(HttpStatus.BAD_REQUEST, "El libro " + idLibro + " no existe"));
        if (!"ACTIVO".equals(libro.getEstado())) {
            throw error(HttpStatus.CONFLICT, "El libro " + libro.getNombre() + " está inactivo");
        }
        if (!tipoEsperado.equals(libro.getTipo())) {
            String que = "CURSO".equals(tipoEsperado)
                    ? "Los certificados van en un libro de cursos"
                    : "Los diplomas van en un libro de diplomas";
            throw error(HttpStatus.BAD_REQUEST, que + ", y el libro indicado es de tipo " + libro.getTipo());
        }
        return libro;
    }

    private String nuevoCodigoVerificacion() {
        String codigo;
        do {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 20; i++) {
                if (i > 0 && i % 4 == 0) {
                    sb.append('-');
                }
                sb.append(ALFABETO.charAt(RANDOM.nextInt(ALFABETO.length())));
            }
            codigo = sb.toString();
        } while (certificadoRepository.findByCodigoVerificacion(codigo).isPresent()
                || diplomaRepository.findByCodigoVerificacion(codigo).isPresent());
        return codigo;
    }

    private String agregarNota(String actual, String nota) {
        return (actual == null || actual.isBlank()) ? nota : actual + "\n" + nota;
    }

    private String limpiar(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }

    private ResponseStatusException error(HttpStatus estado, String mensaje) {
        return new ResponseStatusException(estado, mensaje);
    }
}
