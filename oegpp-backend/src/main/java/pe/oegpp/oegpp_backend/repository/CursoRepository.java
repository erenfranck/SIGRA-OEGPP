package pe.oegpp.oegpp_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.oegpp.oegpp_backend.entity.Curso;

import java.util.List;
import java.util.Optional;

public interface CursoRepository extends JpaRepository<Curso, Long> {

    Optional<Curso> findByCodigo(String codigo);
    
    Optional<Curso> findByNombre(String nombre);
}