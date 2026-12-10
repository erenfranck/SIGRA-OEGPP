package pe.oegpp.oegpp_backend.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pe.oegpp.oegpp_backend.entity.Rol;
import pe.oegpp.oegpp_backend.entity.Usuario;
import pe.oegpp.oegpp_backend.repository.RolRepository;
import pe.oegpp.oegpp_backend.repository.UsuarioRepository;

@Component
public class AdminInicializador implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInicializador.class);

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final String usuario;
    private final String password;

    public AdminInicializador(UsuarioRepository usuarioRepository,
                              RolRepository rolRepository,
                              PasswordEncoder passwordEncoder,
                              @Value("${app.admin.usuario}") String usuario,
                              @Value("${app.admin.password}") String password) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.usuario = usuario;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (password == null || password.isBlank()) {
            log.warn("ADMIN_PASSWORD no está definida: no se crea el usuario administrador.");
            return;
        }
        if (usuarioRepository.findByUsuario(usuario).isPresent()) {
            return;
        }
        Rol rolAdmin = rolRepository.findByNombre("ADMIN")
                .orElseThrow(() -> new IllegalStateException(
                        "No existe el rol ADMIN. Ejecuta primero el SQL de roles y permisos."));

        Usuario admin = new Usuario();
        admin.setUsuario(usuario);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setNombres("Administrador");
        admin.setApellidoPaterno("Sistema");
        admin.setRol(rolAdmin);
        usuarioRepository.save(admin);
        log.info("Usuario administrador '{}' creado.", usuario);
    }
}