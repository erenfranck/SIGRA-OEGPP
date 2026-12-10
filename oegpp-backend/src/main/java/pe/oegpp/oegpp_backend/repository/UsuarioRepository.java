package pe.oegpp.oegpp_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.oegpp.oegpp_backend.entity.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsuario(String usuario);

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByUsuario(String usuario);

    boolean existsByCorreo(String correo);

    boolean existsByCorreoAndIdUsuarioNot(String correo, Long idUsuario);

    @Query("select u from Usuario u join fetch u.rol where u.estado like :estado and "
            + "(lower(u.usuario) like :q "
            + "or lower(concat(u.nombres, ' ', u.apellidoPaterno, ' ', coalesce(u.apellidoMaterno, ''))) like :q) "
            + "order by u.apellidoPaterno, u.nombres")
    List<Usuario> buscar(@Param("q") String q, @Param("estado") String estado);
}