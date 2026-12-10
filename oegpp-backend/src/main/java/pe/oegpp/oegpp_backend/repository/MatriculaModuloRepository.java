package pe.oegpp.oegpp_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.oegpp.oegpp_backend.entity.MatriculaModulo;

import java.util.List;
import java.util.Optional;

public interface MatriculaModuloRepository extends JpaRepository<MatriculaModulo, Long> {

    List<MatriculaModulo> findByMatriculaIdMatricula(Long idMatricula);

    Optional<MatriculaModulo> findByMatriculaIdMatriculaAndModuloIdModulo(Long idMatricula, Long idModulo);
}