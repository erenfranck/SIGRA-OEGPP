package pe.oegpp.oegpp_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.oegpp.oegpp_backend.entity.Cliente;

import java.util.List;
import java.util.Optional;


public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    boolean existsByTipoDocumentoAndNumeroDocumento(String tipoDocumento, String numeroDocumento);

    boolean existsByTipoDocumentoAndNumeroDocumentoAndIdClienteNot(String tipoDocumento, String numeroDocumento, Long idCliente);

    Optional<Cliente> findByTipoDocumentoAndNumeroDocumento(String tipoDocumento, String numeroDocumento);

    List<Cliente> findByNumeroDocumentoOrderByIdClienteAsc(String numeroDocumento);

   



@Query("""
    SELECT c
    FROM Cliente c
    WHERE c.estado LIKE :estado
    AND (
        LOWER(CONCAT(
            CONCAT(
                CONCAT(c.nombres, ' '),
                CONCAT(c.apellidoPaterno, ' ')
            ),
            COALESCE(c.apellidoMaterno, '')
        )) LIKE :q
        OR LOWER(c.nombres) LIKE :q
        OR LOWER(c.apellidoPaterno) LIKE :q
        OR LOWER(COALESCE(c.apellidoMaterno, '')) LIKE :q
        OR c.numeroDocumento LIKE :q
    )
    ORDER BY c.apellidoPaterno, c.nombres
    """)
List<Cliente> buscar(
    @Param("q") String q,
    @Param("estado") String estado
);

}


