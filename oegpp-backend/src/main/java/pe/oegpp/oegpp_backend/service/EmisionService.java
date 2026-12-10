package pe.oegpp.oegpp_backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.oegpp.oegpp_backend.dto.*;
import pe.oegpp.oegpp_backend.entity.Certificado;
import pe.oegpp.oegpp_backend.entity.Diploma;
import pe.oegpp.oegpp_backend.entity.Libro;
import pe.oegpp.oegpp_backend.entity.Matricula;
import pe.oegpp.oegpp_backend.entity.MatriculaModulo;
import pe.oegpp.oegpp_backend.entity.Modulo;
import pe.oegpp.oegpp_backend.repository.*;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.Year;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
public class EmisionService {

    private static final List<String> INACTIVAS = List.of("CANCELADO", "ANULADO");
    // Sin 0, O, 1, I para evitar confusiones al leer el código.
    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final CertificadoRepository certificadoRepository;
    private final DiplomaRepository diplomaRepository;
    private final MatriculaRepository matriculaRepository;
    private final MatriculaModuloRepository matriculaModuloRepository;
    private final LibroRepository libroRepository;

    public EmisionService(CertificadoRepository certificadoRepository,
                          DiplomaRepository diplomaRepository,
                          MatriculaRepository matriculaRepository,
                          MatriculaModuloRepository matriculaModuloRepository,
                          LibroRepository libroRepository) {
        this.certificadoRepository = certificadoRepository;
        this.diplomaRepository = diplomaRepository;
        this.matriculaRepository = matriculaRepository;
        this.matriculaModuloRepository = matriculaModuloRepository;
        this.libroRepository = libroRepository;
    }

    // ===================== CERTIFICADOS =====================

    // Certificado de un solo módulo, registrado en un libro de cursos.
    @Transactional
    public CertificadoResponse emitirCertificado(Long idMatricula, Long idModulo, EmisionRequest r) {
        Matricula m = buscarMatricula(idMatricula);
        exigirVigente(m);
        MatriculaModulo mm = matriculaModuloRepository
                .findByMatriculaIdMatriculaAndModuloIdModulo(idMatricula, idModulo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "El módulo no pertenece a esta matrícula"));
        if (!"CULMINADO".equals(mm.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El módulo aún no está culminado (falta registrar su nota)");
        }
        certificadoRepository.findByMatriculaIdMatriculaAndModuloIdModulo(idMatricula, idModulo)
                .filter(c -> "EMITIDO".equals(c.getEstado()))
                .ifPresent(c -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Ya existe un certificado emitido para este módulo");
                });
        Libro libro = libroPara(r.idLibro(), "CURSO");
        return CertificadoResponse.de(
                emitirUno(m, mm.getModulo(), libro, r.folio(), limpiar(r.numeroRegistro())));
    }

    // Emite todos los certificados pendientes de la matrícula en un mismo libro de cursos.
    @Transactional
    public List<CertificadoResponse> emitirCertificados(Long idMatricula, Long idLibro) {
        Matricula m = buscarMatricula(idMatricula);
        exigirVigente(m);
        Libro libro = libroPara(idLibro, "CURSO");
        List<MatriculaModulo> culminados = matriculaModuloRepository.findByMatriculaIdMatricula(idMatricula)
                .stream().filter(mm -> "CULMINADO".equals(mm.getEstado()))
                .sorted(Comparator.comparing((MatriculaModulo mm) -> mm.getModulo().getOrden()))
                .toList();
        if (culminados.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La matrícula no tiene módulos culminados");
        }
        for (MatriculaModulo mm : culminados) {
            Optional<Certificado> existente = certificadoRepository
                    .findByMatriculaIdMatriculaAndModuloIdModulo(idMatricula, mm.getModulo().getIdModulo());
            if (existente.isPresent() && "EMITIDO".equals(existente.get().getEstado())) {
                continue;
            }
            emitirUno(m, mm.getModulo(), libro, null, null);
        }
        return certificadoRepository.findByMatriculaIdMatricula(idMatricula).stream()
                .sorted(Comparator.comparing((Certificado c) -> c.getModulo().getOrden()))
                .map(CertificadoResponse::de).toList();
    }

    private Certificado emitirUno(Matricula m, Modulo modulo, Libro libro, Integer folio, String numeroRegistro) {
        Optional<Certificado> existente = certificadoRepository
                .findByMatriculaIdMatriculaAndModuloIdModulo(m.getIdMatricula(), modulo.getIdModulo());
        if (existente.isPresent()) {
            // Estaba anulado: se reactiva con un código de verificación nuevo.
            Certificado c = existente.get();
            c.setCodigoVerificacion(nuevoCodigoVerificacion());
            c.setFechaEmision(LocalDate.now());
            c.setLibro(libro);
            c.setFolio(folio);
            c.setNumeroRegistro(numeroRegistro);
            c.setEstado("EMITIDO");
            c.setObservaciones(agregarNota(c.getObservaciones(), "Reemitido el " + LocalDate.now()));
            return certificadoRepository.save(c);
        }
        Certificado c = new Certificado();
        c.setMatricula(m);
        c.setModulo(modulo);
        c.setLibro(libro);
        c.setFolio(folio);
        c.setNumeroRegistro(numeroRegistro);
        c.setCodigoCertificado("TMP-" + UUID.randomUUID()); // provisional, se reemplaza con el id
        c.setCodigoVerificacion(nuevoCodigoVerificacion());
        c = certificadoRepository.save(c);
        c.setCodigoCertificado(String.format("CERT-%d-%06d", Year.now().getValue(), c.getIdCertificado()));
        return c;
    }

    @Transactional(readOnly = true)
    public List<CertificadoResponse> listarCertificados(Long idMatricula) {
        List<Certificado> lista = (idMatricula != null)
                ? certificadoRepository.findByMatriculaIdMatricula(idMatricula)
                : certificadoRepository.findAll();
        return lista.stream().map(CertificadoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public CertificadoResponse obtenerCertificado(Long id) {
        return CertificadoResponse.de(buscarCertificado(id));
    }

    @Transactional
    public CertificadoResponse anularCertificado(Long id, String motivo) {
        Certificado c = buscarCertificado(id);
        if ("ANULADO".equals(c.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El certificado ya está anulado");
        }
        c.setEstado("ANULADO");
        c.setObservaciones(agregarNota(c.getObservaciones(), "ANULADO el " + LocalDate.now() + ": " + motivo));
        return CertificadoResponse.de(c);
    }

    // ======================= DIPLOMAS =======================

    // Diploma del curso, registrado en un libro de diplomas.
    @Transactional
    public DiplomaResponse emitirDiploma(Long idMatricula, EmisionRequest r) {
        Matricula m = buscarMatricula(idMatricula);
        exigirVigente(m);
        if (!"CULMINADO".equals(m.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La matrícula aún no está culminada (todos sus módulos deben tener nota)");
        }
        Libro libro = libroPara(r.idLibro(), "DIPLOMA");
        String numeroRegistro = limpiar(r.numeroRegistro());

        LocalDate fechaCulminacion = matriculaModuloRepository.findByMatriculaIdMatricula(idMatricula)
                .stream().filter(mm -> !INACTIVAS.contains(mm.getEstado()))
                .map(MatriculaModulo::getFechaCulminacion)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .orElse(LocalDate.now());
        Integer horas = m.getCurso().getHorasAcademicas();

        Optional<Diploma> existente = diplomaRepository.findByMatriculaIdMatricula(idMatricula);
        if (existente.isPresent()) {
            Diploma d = existente.get();
            if ("EMITIDO".equals(d.getEstado())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un diploma emitido para esta matrícula");
            }
            // Estaba anulado: se reactiva con un código de verificación nuevo.
            d.setCodigoVerificacion(nuevoCodigoVerificacion());
            d.setFechaEmision(LocalDate.now());
            d.setFechaCulminacion(fechaCulminacion);
            d.setHorasAcademicas(horas);
            d.setLibro(libro);
            d.setFolio(r.folio());
            d.setNumeroRegistro(numeroRegistro);
            d.setEstado("EMITIDO");
            d.setObservaciones(agregarNota(d.getObservaciones(), "Reemitido el " + LocalDate.now()));
            return DiplomaResponse.de(diplomaRepository.save(d));
        }

        Diploma d = new Diploma();
        d.setMatricula(m);
        d.setLibro(libro);
        d.setFolio(r.folio());
        d.setNumeroRegistro(numeroRegistro);
        d.setCodigoDiploma("TMP-" + UUID.randomUUID()); // provisional, se reemplaza con el id
        d.setCodigoVerificacion(nuevoCodigoVerificacion());
        d.setFechaCulminacion(fechaCulminacion);
        d.setHorasAcademicas(horas);
        d = diplomaRepository.save(d);
        d.setCodigoDiploma(String.format("DIP-%d-%06d", Year.now().getValue(), d.getIdDiploma()));
        return DiplomaResponse.de(d);
    }

    @Transactional(readOnly = true)
    public List<DiplomaResponse> listarDiplomas(Long idMatricula) {
        List<Diploma> lista = (idMatricula != null)
                ? diplomaRepository.findByMatriculaIdMatricula(idMatricula).map(List::of).orElse(List.of())
                : diplomaRepository.findAll();
        return lista.stream().map(DiplomaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public DiplomaResponse obtenerDiploma(Long id) {
        return DiplomaResponse.de(buscarDiploma(id));
    }

    @Transactional
    public DiplomaResponse anularDiploma(Long id, String motivo) {
        Diploma d = buscarDiploma(id);
        if ("ANULADO".equals(d.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El diploma ya está anulado");
        }
        d.setEstado("ANULADO");
        d.setObservaciones(agregarNota(d.getObservaciones(), "ANULADO el " + LocalDate.now() + ": " + motivo));
        return DiplomaResponse.de(d);
    }

    // ==================== VERIFICACIÓN PÚBLICA ====================

    @Transactional(readOnly = true)
    public VerificacionResponse verificar(String codigoVerificacion) {
        String codigo = codigoVerificacion == null ? "" : codigoVerificacion.trim().toUpperCase();

        Optional<Certificado> cert = certificadoRepository.findByCodigoVerificacion(codigo);
        if (cert.isPresent()) {
            Certificado c = cert.get();
            boolean valido = esValido(c.getEstado(), c.getMatricula());
            return new VerificacionResponse(valido, "CERTIFICADO", c.getCodigoCertificado(), c.getEstado(),
                    Nombres.completo(c.getMatricula().getCliente()),
                    c.getMatricula().getCurso().getNombre(), c.getModulo().getNombre(),
                    c.getFechaEmision(),
                    c.getLibro() != null ? c.getLibro().getNombre() : null,
                    c.getFolio(), c.getNumeroRegistro(),
                    mensaje(c.getEstado(), c.getMatricula()));
        }

        Optional<Diploma> dip = diplomaRepository.findByCodigoVerificacion(codigo);
        if (dip.isPresent()) {
            Diploma d = dip.get();
            boolean valido = esValido(d.getEstado(), d.getMatricula());
            return new VerificacionResponse(valido, "DIPLOMA", d.getCodigoDiploma(), d.getEstado(),
                    Nombres.completo(d.getMatricula().getCliente()),
                    d.getMatricula().getCurso().getNombre(), null,
                    d.getFechaEmision(),
                    d.getLibro() != null ? d.getLibro().getNombre() : null,
                    d.getFolio(), d.getNumeroRegistro(),
                    mensaje(d.getEstado(), d.getMatricula()));
        }

        return new VerificacionResponse(false, null, codigo,
                null, null, null, null, null, null, null, null,
                "No se encontró ningún documento con ese código");
    }

    private boolean esValido(String estadoDocumento, Matricula m) {
        return "EMITIDO".equals(estadoDocumento) && !INACTIVAS.contains(m.getEstado());
    }

    private String mensaje(String estadoDocumento, Matricula m) {
        if ("ANULADO".equals(estadoDocumento)) {
            return "Documento anulado";
        }
        if (INACTIVAS.contains(m.getEstado())) {
            return "Documento no vigente: la matrícula asociada fue anulada";
        }
        return "Documento válido";
    }

    // ======================== AUXILIARES ========================

    // Verifica que el libro exista, esté activo y sea del tipo correcto (CURSO o DIPLOMA).
    private Libro libroPara(Long idLibro, String tipoEsperado) {
        Libro libro = libroRepository.findById(idLibro)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El libro indicado no existe"));
        if (!"ACTIVO".equals(libro.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El libro indicado está inactivo");
        }
        if (!tipoEsperado.equals(libro.getTipo())) {
            String que = "CURSO".equals(tipoEsperado)
                    ? "Los certificados van en un libro de cursos"
                    : "Los diplomas van en un libro de diplomas";
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    que + ", y el libro indicado es de tipo " + libro.getTipo());
        }
        return libro;
    }

    private String limpiar(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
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

    private Matricula buscarMatricula(Long id) {
        return matriculaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La matrícula no existe"));
    }

    private Certificado buscarCertificado(Long id) {
        return certificadoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El certificado no existe"));
    }

    private Diploma buscarDiploma(Long id) {
        return diplomaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El diploma no existe"));
    }

    private void exigirVigente(Matricula m) {
        if (INACTIVAS.contains(m.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La matrícula está " + m.getEstado());
        }
    }
}