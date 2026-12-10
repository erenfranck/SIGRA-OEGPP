package pe.oegpp.oegpp_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.oegpp.oegpp_backend.entity.Libro;

import java.util.List;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    List<Libro> findByTipoOrderByNumeroAsc(String tipo);

    List<Libro> findAllByOrderByTipoAscNumeroAsc();

    java.util.Optional<Libro> findByTipoAndNumero(
            String tipo, Integer numero);
}