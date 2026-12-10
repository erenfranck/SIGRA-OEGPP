package pe.oegpp.oegpp_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.oegpp.oegpp_backend.entity.Matricula;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MatriculaRepository extends JpaRepository<Matricula, Long> {

    Optional<Matricula> findByCodigoMatricula(String codigoMatricula);

    List<Matricula> findByClienteIdCliente(Long idCliente);

    boolean existsByClienteIdClienteAndCursoIdCursoAndEstadoNotIn(
            Long idCliente, Long idCurso, Collection<String> estados);

    Optional<Matricula> findFirstByClienteIdClienteAndCursoIdCursoAndEstadoNotIn(
            Long idCliente, Long idCurso, Collection<String> estados);
}