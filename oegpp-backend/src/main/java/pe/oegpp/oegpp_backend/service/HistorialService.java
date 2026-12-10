package pe.oegpp.oegpp_backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.oegpp.oegpp_backend.dto.CertificadoResponse;
import pe.oegpp.oegpp_backend.dto.ClienteResponse;
import pe.oegpp.oegpp_backend.dto.DiplomaResponse;
import pe.oegpp.oegpp_backend.dto.HistorialResponse;
import pe.oegpp.oegpp_backend.dto.HistorialResponse.ModuloHistorial;
import pe.oegpp.oegpp_backend.dto.HistorialResponse.Responsable;
import pe.oegpp.oegpp_backend.entity.Auditoria;
import pe.oegpp.oegpp_backend.entity.Usuario;
import java.util.ArrayList;
import java.util.Set;
import pe.oegpp.oegpp_backend.dto.HistorialResponse.MatriculaHistorial;
import pe.oegpp.oegpp_backend.entity.Certificado;
import pe.oegpp.oegpp_backend.entity.Cliente;
import pe.oegpp.oegpp_backend.entity.Matricula;
import pe.oegpp.oegpp_backend.entity.MatriculaModulo;
import pe.oegpp.oegpp_backend.repository.*;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class HistorialService {

    private final ClienteRepository clienteRepository;
    private final MatriculaRepository matriculaRepository;
    private final MatriculaModuloRepository matriculaModuloRepository;
    private final CertificadoRepository certificadoRepository;
    private final DiplomaRepository diplomaRepository;
    private final AuditoriaRepository auditoriaRepository;

    public HistorialService(ClienteRepository clienteRepository,
                            MatriculaRepository matriculaRepository,
                            MatriculaModuloRepository matriculaModuloRepository,
                            CertificadoRepository certificadoRepository,
                            DiplomaRepository diplomaRepository,
                            AuditoriaRepository auditoriaRepository) {
        this.clienteRepository = clienteRepository;
        this.matriculaRepository = matriculaRepository;
        this.matriculaModuloRepository = matriculaModuloRepository;
        this.certificadoRepository = certificadoRepository;
        this.diplomaRepository = diplomaRepository;
        this.auditoriaRepository = auditoriaRepository;
    }

    @Transactional(readOnly = true)
    public HistorialResponse porCliente(Long idCliente) {
        Cliente c = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El cliente no existe"));
        return armar(c);
    }

    // Normalmente devuelve una sola persona; puede haber más si el mismo número se usó con otro tipo de documento.
    @Transactional(readOnly = true)
    public List<HistorialResponse> porDocumento(String numero) {
        List<Cliente> clientes = clienteRepository.findByNumeroDocumentoOrderByIdClienteAsc(numero.trim());
        if (clientes.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No hay ningún cliente con ese documento");
        }
        return clientes.stream().map(this::armar).toList();
    }

    private HistorialResponse armar(Cliente cliente) {
        List<Matricula> matriculas = matriculaRepository.findByClienteIdCliente(cliente.getIdCliente())
                .stream()
                .sorted(Comparator.comparing(Matricula::getFechaMatricula).reversed())
                .toList();

        List<MatriculaHistorial> resultado = matriculas.stream().map(m -> {
            Map<Long, Certificado> certPorModulo = new HashMap<>();
            for (Certificado c : certificadoRepository.findByMatriculaIdMatricula(m.getIdMatricula())) {
                certPorModulo.put(c.getModulo().getIdModulo(), c);
            }
            List<ModuloHistorial> modulos = matriculaModuloRepository.findByMatriculaIdMatricula(m.getIdMatricula())
                    .stream()
                    .sorted(Comparator.comparing((MatriculaModulo mm) -> mm.getModulo().getOrden()))
                    .map(mm -> {
                        Certificado cert = certPorModulo.get(mm.getModulo().getIdModulo());
                        return new ModuloHistorial(mm.getModulo().getIdModulo(), mm.getModulo().getCodigo(),
                                mm.getModulo().getNombre(), mm.getModulo().getOrden(), mm.getEstado(),
                                mm.getNota(), mm.getFechaCulminacion(),
                                cert == null ? null : CertificadoResponse.de(cert));
                    }).toList();
            DiplomaResponse diploma = diplomaRepository.findByMatriculaIdMatricula(m.getIdMatricula())
                    .map(DiplomaResponse::de).orElse(null);
            return new MatriculaHistorial(m.getIdMatricula(), m.getCodigoMatricula(), m.getCurso().getNombre(),
                    m.getEstado(), m.getFechaMatricula(), m.getFechaFin(), m.getNotaFinal(), modulos, diploma);
        }).toList();

        List<Responsable> responsables = new ArrayList<>();
        agregarResponsable(responsables, "CLIENTE", "clientes", cliente.getIdCliente(), Set.of("CREAR"));
        for (MatriculaHistorial m : resultado) {
            agregarResponsable(responsables, "MATRICULA", "matriculas", m.idMatricula(), Set.of("CREAR"));
            for (ModuloHistorial mod : m.modulos()) {
                if (mod.certificado() != null) {
                    agregarResponsable(responsables, "CERTIFICADO", "certificados",
                            mod.certificado().idCertificado(), Set.of("EMITIR_CERTIFICADO"));
                }
            }
            if (m.diploma() != null) {
                agregarResponsable(responsables, "DIPLOMA", "diplomas",
                        m.diploma().idDiploma(), Set.of("EMITIR_DIPLOMA"));
            }
        }

        return new HistorialResponse(ClienteResponse.de(cliente), resultado, responsables);
    }

    private void agregarResponsable(List<Responsable> lista, String tipo, String tabla,
                                    Long idRegistro, Set<String> acciones) {
        if (idRegistro == null) {
            return;
        }
        auditoriaRepository.findByTablaAfectadaAndRegistroId(tabla, idRegistro).stream()
                .filter(a -> acciones.contains(a.getAccion()) && a.getUsuario() != null)
                .min(Comparator.comparing(Auditoria::getFechaHora,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .ifPresent(a -> {
                    Usuario u = a.getUsuario();
                    String nombre = (u.getNombres() + " " + u.getApellidoPaterno()).trim();
                    lista.add(new Responsable(tipo, idRegistro, u.getUsuario(), nombre,
                            a.getFechaHora() == null ? null : a.getFechaHora().toString()));
                });
    }
}