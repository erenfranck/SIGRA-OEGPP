package pe.oegpp.oegpp_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.oegpp.oegpp_backend.entity.Permiso;

import java.util.Optional;

public interface PermisoRepository extends JpaRepository<Permiso, Long> {

    Optional<Permiso> findByNombre(String nombre);
}