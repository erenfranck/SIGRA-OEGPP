package pe.oegpp.oegpp_backend.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.oegpp.oegpp_backend.entity.Auditoria;

import java.time.OffsetDateTime;
import java.util.List;

public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {

    List<Auditoria> findByTablaAfectadaAndRegistroId(String tablaAfectada, Long registroId);

    @Query("select a from Auditoria a left join fetch a.usuario u "
            + "where lower(coalesce(u.usuario, '')) like :usuario "
            + "and lower(coalesce(a.descripcion, '')) like :texto "
            + "and a.fechaHora >= :desde and a.fechaHora < :hasta "
            + "order by a.fechaHora desc")
    List<Auditoria> buscar(@Param("usuario") String usuario, @Param("texto") String texto,
                           @Param("desde") OffsetDateTime desde, @Param("hasta") OffsetDateTime hasta,
                           Pageable pageable);
}