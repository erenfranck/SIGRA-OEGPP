package pe.oegpp.oegpp_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.oegpp.oegpp_backend.entity.RolPermiso;
import pe.oegpp.oegpp_backend.entity.RolPermisoId;

import java.util.List;

public interface RolPermisoRepository extends JpaRepository<RolPermiso, RolPermisoId> {

    List<RolPermiso> findByRolIdRol(Long idRol);

    @Query("select p.nombre from RolPermiso rp join rp.permiso p "
         + "where rp.rol.idRol = :idRol and p.estado = 'ACTIVO' order by p.nombre")
    List<String> findNombresPermisoByRolId(@Param("idRol") Long idRol);
}