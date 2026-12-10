package pe.oegpp.oegpp_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.oegpp.oegpp_backend.entity.Diploma;

import java.util.Optional;

public interface DiplomaRepository extends JpaRepository<Diploma, Long> {

    Optional<Diploma> findByMatriculaIdMatricula(Long idMatricula);

    Optional<Diploma> findByCodigoVerificacion(String codigoVerificacion);

    java.util.List<Diploma> findByLibroIdLibroAndNumeroRegistro(
            Long idLibro, String numeroRegistro);

    java.util.List<Diploma> findByLibroIdLibroAndFolio(
            Long idLibro, Integer folio);

    boolean existsByCodigoHistorico(String codigoHistorico);
}