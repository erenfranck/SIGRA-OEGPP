package pe.oegpp.oegpp_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.oegpp.oegpp_backend.entity.Modulo;

import java.util.List;
import java.util.Optional;

public interface ModuloRepository extends JpaRepository<Modulo, Long> {

    List<Modulo> findByCursoIdCursoOrderByOrdenAsc(Long idCurso);

    Optional<Modulo> findByCursoIdCursoAndCodigo(Long idCurso, String codigo);

    Optional<Modulo> findByCursoIdCursoAndOrden(Long idCurso, Integer orden);
}