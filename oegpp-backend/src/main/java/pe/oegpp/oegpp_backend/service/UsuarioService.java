package pe.oegpp.oegpp_backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.oegpp.oegpp_backend.dto.*;
import pe.oegpp.oegpp_backend.entity.Rol;
import pe.oegpp.oegpp_backend.entity.Usuario;
import pe.oegpp.oegpp_backend.repository.RolRepository;
import pe.oegpp.oegpp_backend.repository.UsuarioRepository;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          RolRepository rolRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<RolResponse> listarRoles() {
        return rolRepository.findAllByOrderByNombreAsc().stream().map(RolResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> buscar(String texto, String estado) {
        String q = "%" + (texto == null ? "" : texto.trim().toLowerCase()) + "%";
        String est = (estado == null || estado.isBlank()) ? "%" : estado.trim().toUpperCase();
        return usuarioRepository.buscar(q, est).stream().map(UsuarioResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.de(buscarPorId(id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest r) {
        String login = r.usuario().trim().toLowerCase();
        if (usuarioRepository.existsByUsuario(login)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe el usuario " + login);
        }
        String correo = normalizarCorreo(r.correo());
        if (correo != null && usuarioRepository.existsByCorreo(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese correo");
        }
        Usuario u = new Usuario();
        u.setUsuario(login);
        u.setPasswordHash(passwordEncoder.encode(r.password()));
        u.setEstado("ACTIVO");
        aplicar(u, r.nombres(), r.apellidoPaterno(), r.apellidoMaterno(), correo, r.telefono(), r.idRol());
        return UsuarioResponse.de(usuarioRepository.save(u));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioUpdateRequest r) {
        Usuario u = buscarPorId(id);
        String correo = normalizarCorreo(r.correo());
        if (correo != null && usuarioRepository.existsByCorreoAndIdUsuarioNot(correo, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe otro usuario con ese correo");
        }
        aplicar(u, r.nombres(), r.apellidoPaterno(), r.apellidoMaterno(), correo, r.telefono(), r.idRol());
        return UsuarioResponse.de(u);
    }

    @Transactional
    public UsuarioResponse cambiarEstado(Long id, String nuevoEstado, Long idUsuarioActual) {
        Usuario u = buscarPorId(id);
        if ("INACTIVO".equals(nuevoEstado) && u.getIdUsuario().equals(idUsuarioActual)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes desactivar tu propio usuario");
        }
        if (nuevoEstado.equals(u.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario ya está " + nuevoEstado);
        }
        u.setEstado(nuevoEstado);
        return UsuarioResponse.de(u);
    }

    // Un administrador define una contraseña nueva para otro usuario.
    @Transactional
    public void reiniciarPassword(Long id, String nuevaPassword) {
        Usuario u = buscarPorId(id);
        u.setPasswordHash(passwordEncoder.encode(nuevaPassword));
    }

    // El usuario cambia su propia contraseña, confirmando la actual.
    @Transactional
    public void cambiarPropiaPassword(Long idUsuario, String actual, String nueva) {
        Usuario u = buscarPorId(idUsuario);
        if (!passwordEncoder.matches(actual, u.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña actual es incorrecta");
        }
        if (passwordEncoder.matches(nueva, u.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La contraseña nueva debe ser distinta de la actual");
        }
        u.setPasswordHash(passwordEncoder.encode(nueva));
    }

    private void aplicar(Usuario u, String nombres, String apPaterno, String apMaterno,
                         String correo, String telefono, Long idRol) {
        Rol rol = rolRepository.findById(idRol)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El rol indicado no existe"));
        if (!"ACTIVO".equals(rol.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El rol indicado está inactivo");
        }
        u.setRol(rol);
        u.setNombres(nombres.trim());
        u.setApellidoPaterno(apPaterno.trim());
        u.setApellidoMaterno(limpiar(apMaterno));
        u.setCorreo(correo);
        u.setTelefono(limpiar(telefono));
    }

    private String normalizarCorreo(String correo) {
        String c = limpiar(correo);
        return c == null ? null : c.toLowerCase();
    }

    private String limpiar(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }

    private Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El usuario no existe"));
    }
}