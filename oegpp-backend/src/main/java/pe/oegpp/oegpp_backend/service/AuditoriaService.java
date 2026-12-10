package pe.oegpp.oegpp_backend.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.oegpp.oegpp_backend.dto.AuditoriaResponse;
import pe.oegpp.oegpp_backend.entity.Auditoria;
import pe.oegpp.oegpp_backend.repository.AuditoriaRepository;
import pe.oegpp.oegpp_backend.repository.UsuarioRepository;

import java.net.InetAddress;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;

@Service
public class AuditoriaService {

    private static final ZoneId ZONA = ZoneId.of("America/Lima");

    private final AuditoriaRepository auditoriaRepository;
    private final UsuarioRepository usuarioRepository;

    public AuditoriaService(AuditoriaRepository auditoriaRepository, UsuarioRepository usuarioRepository) {
        this.auditoriaRepository = auditoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public void registrar(Long idUsuario, String accion, String tabla, Long registroId,
                          String descripcion, InetAddress ip) {
        Auditoria a = new Auditoria();
        if (idUsuario != null) {
            a.setUsuario(usuarioRepository.getReferenceById(idUsuario));
        }
        a.setAccion(accion);
        a.setTablaAfectada(tabla);
        a.setRegistroId(registroId);
        a.setDescripcion(descripcion);
        a.setIp(ip);
        auditoriaRepository.save(a);
    }

    @Transactional(readOnly = true)
    public List<AuditoriaResponse> buscar(String usuario, String texto, LocalDate desde, LocalDate hasta, int limite) {
        String u = "%" + (usuario == null ? "" : usuario.trim().toLowerCase()) + "%";
        String t = "%" + (texto == null ? "" : texto.trim().toLowerCase()) + "%";
        OffsetDateTime d = (desde == null ? LocalDate.of(2000, 1, 1) : desde).atStartOfDay(ZONA).toOffsetDateTime();
        OffsetDateTime h = (hasta == null ? LocalDate.of(2100, 1, 1) : hasta.plusDays(1))
                .atStartOfDay(ZONA).toOffsetDateTime();
        int n = Math.max(1, Math.min(limite, 500));
        return auditoriaRepository.buscar(u, t, d, h, PageRequest.of(0, n))
                .stream().map(AuditoriaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<AuditoriaResponse> porRegistro(String tabla, Long id) {
        return auditoriaRepository.findByTablaAfectadaAndRegistroId(tabla, id).stream()
                .sorted(Comparator.comparing(Auditoria::getFechaHora, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(AuditoriaResponse::de).toList();
    }
}