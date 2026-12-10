package pe.oegpp.oegpp_backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.oegpp.oegpp_backend.dto.*;
import pe.oegpp.oegpp_backend.entity.Cliente;
import pe.oegpp.oegpp_backend.entity.Curso;
import pe.oegpp.oegpp_backend.entity.Matricula;
import pe.oegpp.oegpp_backend.entity.MatriculaModulo;
import pe.oegpp.oegpp_backend.entity.Modulo;
import pe.oegpp.oegpp_backend.repository.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class MatriculaService {

    // Estados que ya no cuentan como matrícula vigente.
    private static final List<String> INACTIVAS = List.of("CANCELADO", "ANULADO");

    private final MatriculaRepository matriculaRepository;
    private final MatriculaModuloRepository matriculaModuloRepository;
    private final ClienteRepository clienteRepository;
    private final CursoRepository cursoRepository;
    private final ModuloRepository moduloRepository;

    public MatriculaService(MatriculaRepository matriculaRepository,
                            MatriculaModuloRepository matriculaModuloRepository,
                            ClienteRepository clienteRepository,
                            CursoRepository cursoRepository,
                            ModuloRepository moduloRepository) {
        this.matriculaRepository = matriculaRepository;
        this.matriculaModuloRepository = matriculaModuloRepository;
        this.clienteRepository = clienteRepository;
        this.cursoRepository = cursoRepository;
        this.moduloRepository = moduloRepository;
    }

    @Transactional(readOnly = true)
    public List<MatriculaResponse> listar(Long idCliente) {
        List<Matricula> lista = (idCliente != null)
                ? matriculaRepository.findByClienteIdCliente(idCliente)
                : matriculaRepository.findAll();
        return lista.stream().map(MatriculaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public MatriculaDetalleResponse obtener(Long id) {
        Matricula m = buscar(id);
        return detalle(m, matriculaModuloRepository.findByMatriculaIdMatricula(id));
    }

    @Transactional
    public MatriculaDetalleResponse crear(MatriculaRequest r) {
        validarFechas(r.fechaInicio(), r.fechaFin());

        Cliente cliente = clienteRepository.findById(r.idCliente())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cliente indicado no existe"));
        if (!"ACTIVO".equals(cliente.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El cliente está inactivo");
        }
        Curso curso = cursoRepository.findById(r.idCurso())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El curso indicado no existe"));
        if (!"ACTIVO".equals(curso.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El curso está inactivo");
        }
        if (matriculaRepository.existsByClienteIdClienteAndCursoIdCursoAndEstadoNotIn(
                cliente.getIdCliente(), curso.getIdCurso(), INACTIVAS)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El cliente ya está matriculado en este curso");
        }

        List<Modulo> modulos = moduloRepository.findByCursoIdCursoOrderByOrdenAsc(curso.getIdCurso())
                .stream().filter(mod -> "ACTIVO".equals(mod.getEstado())).toList();
        if (modulos.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El curso no tiene módulos activos");
        }

        Matricula m = new Matricula();
        m.setCliente(cliente);
        m.setCurso(curso);
        m.setCodigoMatricula("TMP-" + UUID.randomUUID()); // provisional, se reemplaza con el id
        m.setFechaInicio(r.fechaInicio());
        m.setFechaFin(r.fechaFin());
        m.setObservaciones(r.observaciones());
        m = matriculaRepository.save(m);
        m.setCodigoMatricula(String.format("MAT-%d-%06d", Year.now().getValue(), m.getIdMatricula()));

        List<MatriculaModulo> filas = new ArrayList<>();
        for (Modulo mod : modulos) {
            MatriculaModulo mm = new MatriculaModulo();
            mm.setMatricula(m);
            mm.setModulo(mod);
            filas.add(matriculaModuloRepository.save(mm));
        }
        return detalle(m, filas);
    }

    @Transactional
    public MatriculaDetalleResponse actualizar(Long id, MatriculaUpdateRequest r) {
        validarFechas(r.fechaInicio(), r.fechaFin());
        Matricula m = buscar(id);
        exigirVigente(m);
        m.setFechaInicio(r.fechaInicio());
        m.setFechaFin(r.fechaFin());
        m.setObservaciones(r.observaciones());
        return detalle(m, matriculaModuloRepository.findByMatriculaIdMatricula(id));
    }

    // Anulación lógica de la matrícula y de sus módulos.
    @Transactional
    public void anular(Long id) {
        Matricula m = buscar(id);
        if ("ANULADO".equals(m.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La matrícula ya está anulada");
        }
        if ("CULMINADO".equals(m.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Una matrícula culminada no se puede anular");
        }
        m.setEstado("ANULADO");
        matriculaModuloRepository.findByMatriculaIdMatricula(id).forEach(mm -> mm.setEstado("ANULADO"));
    }

    // No hay nota mínima: registrar una nota (0 a 20) culmina el módulo.
    @Transactional
    public MatriculaDetalleResponse registrarNota(Long idMatricula, Long idModulo, NotaRequest r) {
        Matricula m = buscar(idMatricula);
        exigirVigente(m);

        MatriculaModulo mm = matriculaModuloRepository
                .findByMatriculaIdMatriculaAndModuloIdModulo(idMatricula, idModulo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "El módulo no pertenece a esta matrícula"));
        if (INACTIVAS.contains(mm.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El módulo de esta matrícula está anulado");
        }

        mm.setNota(r.nota().setScale(2, RoundingMode.HALF_UP));
        mm.setObservaciones(r.observaciones());
        mm.setEstado("CULMINADO");
        if (mm.getFechaInicio() == null) {
            mm.setFechaInicio(LocalDate.now());
        }
        if (mm.getFechaCulminacion() == null) {
            mm.setFechaCulminacion(LocalDate.now());
        }

        List<MatriculaModulo> todos = matriculaModuloRepository.findByMatriculaIdMatricula(idMatricula);
        recalcular(m, todos);
        return detalle(m, todos);
    }

    // Si todos los módulos vigentes están culminados, la matrícula culmina con el promedio.
    private void recalcular(Matricula m, List<MatriculaModulo> todos) {
        List<MatriculaModulo> vigentes = todos.stream()
                .filter(x -> !INACTIVAS.contains(x.getEstado())).toList();
        boolean completa = !vigentes.isEmpty()
                && vigentes.stream().allMatch(x -> "CULMINADO".equals(x.getEstado()));
        if (completa) {
            BigDecimal suma = vigentes.stream().map(MatriculaModulo::getNota).filter(java.util.Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            long conNota = vigentes.stream().filter(x -> x.getNota() != null).count();
            m.setNotaFinal(conNota == 0 ? null : suma.divide(BigDecimal.valueOf(conNota), 2, RoundingMode.HALF_UP));
            m.setEstado("CULMINADO");
        } else {
            m.setNotaFinal(null);
            m.setEstado("EN_PROCESO");
        }
    }

    private MatriculaDetalleResponse detalle(Matricula m, List<MatriculaModulo> filas) {
        List<ModuloNotaResponse> modulos = filas.stream()
                .sorted(Comparator.comparing(mm -> mm.getModulo().getOrden()))
                .map(ModuloNotaResponse::de).toList();
        return new MatriculaDetalleResponse(MatriculaResponse.de(m), modulos);
    }

    private Matricula buscar(Long id) {
        return matriculaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La matrícula no existe"));
    }

    private void exigirVigente(Matricula m) {
        if (INACTIVAS.contains(m.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La matrícula está " + m.getEstado());
        }
    }

    private void validarFechas(LocalDate inicio, LocalDate fin) {
        if (inicio != null && fin != null && fin.isBefore(inicio)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La fecha fin no puede ser anterior a la fecha de inicio");
        }
    }
}