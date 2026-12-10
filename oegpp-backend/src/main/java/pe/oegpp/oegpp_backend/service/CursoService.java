package pe.oegpp.oegpp_backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.oegpp.oegpp_backend.dto.CursoRequest;
import pe.oegpp.oegpp_backend.dto.CursoResponse;
import pe.oegpp.oegpp_backend.entity.Curso;
import pe.oegpp.oegpp_backend.repository.CursoRepository;

import java.util.List;

@Service
public class CursoService {

    private final CursoRepository cursoRepository;

    public CursoService(CursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    @Transactional(readOnly = true)
    public List<CursoResponse> listar() {
        return cursoRepository.findAll().stream().map(CursoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public CursoResponse obtener(Long id) {
        return CursoResponse.de(buscar(id));
    }

    @Transactional
    public CursoResponse crear(CursoRequest r) {
        validarFechas(r);
        cursoRepository.findByCodigo(r.codigo()).ifPresent(c -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un curso con ese código");
        });
        Curso curso = new Curso();
        aplicar(curso, r);
        return CursoResponse.de(cursoRepository.save(curso));
    }

    @Transactional
    public CursoResponse actualizar(Long id, CursoRequest r) {
        validarFechas(r);
        Curso curso = buscar(id);
        cursoRepository.findByCodigo(r.codigo())
                .filter(otro -> !otro.getIdCurso().equals(id))
                .ifPresent(otro -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un curso con ese código");
                });
        aplicar(curso, r);
        return CursoResponse.de(cursoRepository.save(curso));
    }

    // Eliminación lógica: el curso queda INACTIVO, no se borra la fila.
    @Transactional
    public void eliminar(Long id) {
        Curso curso = buscar(id);
        curso.setEstado("INACTIVO");
        cursoRepository.save(curso);
    }

    private Curso buscar(Long id) {
        return cursoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El curso no existe"));
    }

    private void aplicar(Curso c, CursoRequest r) {
        c.setCodigo(r.codigo().trim());
        c.setNombre(r.nombre().trim());
        c.setDescripcion(r.descripcion());
        c.setHorasAcademicas(r.horasAcademicas());
        c.setModalidad(r.modalidad().trim());
        if (r.estado() != null) {
            c.setEstado(r.estado());
        }
        c.setFechaInicio(r.fechaInicio());
        c.setFechaFin(r.fechaFin());
    }

    private void validarFechas(CursoRequest r) {
        if (r.fechaInicio() != null && r.fechaFin() != null && r.fechaFin().isBefore(r.fechaInicio())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La fecha fin no puede ser anterior a la fecha de inicio");
        }
    }
}