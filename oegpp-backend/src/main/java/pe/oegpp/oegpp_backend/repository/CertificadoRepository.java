package pe.oegpp.oegpp_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.oegpp.oegpp_backend.entity.Certificado;

import java.util.List;
import java.util.Optional;

public interface CertificadoRepository extends JpaRepository<Certificado, Long> {

    List<Certificado> findByMatriculaIdMatricula(Long idMatricula);

    Optional<Certificado> findByMatriculaIdMatriculaAndModuloIdModulo(Long idMatricula, Long idModulo);

    Optional<Certificado> findByCodigoVerificacion(String codigoVerificacion);

    List<Certificado> findByLibroIdLibroAndFolio(
            Long idLibro, Integer folio);

    List<Certificado> findByLibroIdLibroAndNumeroRegistro(
            Long idLibro, String numeroRegistro);
}