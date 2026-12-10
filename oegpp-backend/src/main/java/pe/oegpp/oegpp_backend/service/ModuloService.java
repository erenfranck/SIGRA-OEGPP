package pe.oegpp.oegpp_backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.oegpp.oegpp_backend.dto.ModuloRequest;
import pe.oegpp.oegpp_backend.dto.ModuloResponse;
import pe.oegpp.oegpp_backend.entity.Curso;
import pe.oegpp.oegpp_backend.entity.Modulo;
import pe.oegpp.oegpp_backend.repository.CursoRepository;
import pe.oegpp.oegpp_backend.repository.ModuloRepository;

import java.util.List;

@Service
public class ModuloService {

    private final ModuloRepository moduloRepository;
    private final CursoRepository cursoRepository;

    public ModuloService(ModuloRepository moduloRepository, CursoRepository cursoRepository) {
        this.moduloRepository = moduloRepository;
        this.cursoRepository = cursoRepository;
    }

    // Si llega idCurso lista los módulos de ese curso ordenados; si no, todos.
    @Transactional(readOnly = true)
    public List<ModuloResponse> listar(Long idCurso) {
        List<Modulo> modulos = (idCurso != null)
                ? moduloRepository.findByCursoIdCursoOrderByOrdenAsc(idCurso)
                : moduloRepository.findAll();
        return modulos.stream().map(ModuloResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ModuloResponse obtener(Long id) {
        return ModuloResponse.de(buscar(id));
    }

    @Transactional
    public ModuloResponse crear(ModuloRequest r) {
        Modulo modulo = new Modulo();
        aplicar(modulo, r);
        return ModuloResponse.de(moduloRepository.save(modulo));
    }

    @Transactional
    public ModuloResponse actualizar(Long id, ModuloRequest r) {
        Modulo modulo = buscar(id);
        aplicar(modulo, r);
        return ModuloResponse.de(moduloRepository.save(modulo));
    }

    // Eliminación lógica: el módulo queda INACTIVO.
    @Transactional
    public void eliminar(Long id) {
        Modulo modulo = buscar(id);
        modulo.setEstado("INACTIVO");
        moduloRepository.save(modulo);
    }

    private Modulo buscar(Long id) {
        return moduloRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El módulo no existe"));
    }

    private void aplicar(Modulo m, ModuloRequest r) {
        Curso curso = cursoRepository.findById(r.idCurso())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El curso indicado no existe"));
        String codigo = r.codigo().trim();
        moduloRepository.findByCursoIdCursoAndCodigo(curso.getIdCurso(), codigo)
                .filter(otro -> !otro.getIdModulo().equals(m.getIdModulo()))
                .ifPresent(otro -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Ya existe un módulo con el código " + codigo + " en este curso");
                });
        moduloRepository.findByCursoIdCursoAndOrden(curso.getIdCurso(), r.orden())
                .filter(otro -> !otro.getIdModulo().equals(m.getIdModulo()))
                .ifPresent(otro -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "El orden " + r.orden() + " ya lo usa el módulo " + otro.getCodigo() + " en este curso");
                });
        m.setCurso(curso);
        m.setCodigo(codigo);
        m.setNombre(r.nombre().trim());
        m.setDescripcion(r.descripcion());
        m.setOrden(r.orden());
        m.setHorasAcademicas(r.horasAcademicas());
        if (r.estado() != null) {
            m.setEstado(r.estado());
        }
    }
}