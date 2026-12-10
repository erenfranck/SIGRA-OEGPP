
package pe.oegpp.oegpp_backend.dto;

import pe.oegpp.oegpp_backend.entity.Certificado;
import pe.oegpp.oegpp_backend.entity.Modulo;

import java.time.LocalDate;

public record CertificadoResponse(
        Long idCertificado,
        Long idMatricula,
        String codigoMatricula,
        Long idModulo,
        String modulo,
        String cliente,
        String codigoCertificado,
        String codigoVerificacion,
        LocalDate fechaEmision,
        String estado,
        Long idLibro,
        String libro,
        Integer folio,
        String numeroRegistro,
        Integer horasAcademicas,
        String observaciones) {

    public static CertificadoResponse de(Certificado c) {

        Modulo modulo = c.getModulo();

        Long idModulo = modulo != null
                ? modulo.getIdModulo()
                : null;

        String nombreModulo = modulo != null
                ? modulo.getNombre()
                : null;

        Integer horas = c.getHorasAcademicas() != null
                ? c.getHorasAcademicas()
                : modulo != null
                    ? modulo.getHorasAcademicas()
                    : null;

        return new CertificadoResponse(
                c.getIdCertificado(),
                c.getMatricula().getIdMatricula(),
                c.getMatricula().getCodigoMatricula(),
                idModulo,
                nombreModulo,
                Nombres.completo(c.getMatricula().getCliente()),
                c.getCodigoCertificado(),
                c.getCodigoVerificacion(),
                c.getFechaEmision(),
                c.getEstado(),
                c.getLibro() != null
                        ? c.getLibro().getIdLibro()
                        : null,
                c.getLibro() != null
                        ? c.getLibro().getNombre()
                        : null,
                c.getFolio(),
                c.getNumeroRegistro(),
                horas,
                c.getObservaciones()
        );
    }
}
