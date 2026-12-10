
package pe.oegpp.oegpp_backend.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "certificados")
public class Certificado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_certificado")
    private Long idCertificado;

    // Relación con la matrícula
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_matricula", nullable = false)
    private Matricula matricula;

    // Módulo opcional para registros históricos
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_modulo")
    private Modulo modulo;

    // Libro físico donde figura el certificado
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_libro")
    private Libro libro;

    // Página del libro físico
    @Column
    private Integer folio;

    // Número de registro del libro
    @Column(name = "numero_registro", length = 50)
    private String numeroRegistro;

    // Horas académicas, si están disponibles
    @Column(name = "horas_academicas")
    private Integer horasAcademicas;

    // Código del certificado
    @Column(name = "codigo_certificado", nullable = false, length = 100)
    private String codigoCertificado;

    // Código de verificación
    @Column(name = "codigo_verificacion", nullable = false, length = 150)
    private String codigoVerificacion;

    // Fecha opcional para registros históricos
    @Column(name = "fecha_emision")
    private LocalDate fechaEmision;

    // Estado del certificado
    @Column(nullable = false, length = 20)
    private String estado = "EMITIDO";

    // Archivo PDF asociado
    @Column(name = "archivo_pdf", length = 500)
    private String archivoPdf;

    // Observaciones del registro
    @Column(columnDefinition = "text")
    private String observaciones;

    // GETTERS Y SETTERS

    public Long getIdCertificado() {
        return idCertificado;
    }

    public void setIdCertificado(Long idCertificado) {
        this.idCertificado = idCertificado;
    }

    public Matricula getMatricula() {
        return matricula;
    }

    public void setMatricula(Matricula matricula) {
        this.matricula = matricula;
    }

    public Modulo getModulo() {
        return modulo;
    }

    public void setModulo(Modulo modulo) {
        this.modulo = modulo;
    }

    public Libro getLibro() {
        return libro;
    }

    public void setLibro(Libro libro) {
        this.libro = libro;
    }

    public Integer getFolio() {
        return folio;
    }

    public void setFolio(Integer folio) {
        this.folio = folio;
    }

    public String getNumeroRegistro() {
        return numeroRegistro;
    }

    public void setNumeroRegistro(String numeroRegistro) {
        this.numeroRegistro = numeroRegistro;
    }

    public Integer getHorasAcademicas() {
        return horasAcademicas;
    }

    public void setHorasAcademicas(Integer horasAcademicas) {
        this.horasAcademicas = horasAcademicas;
    }

    public String getCodigoCertificado() {
        return codigoCertificado;
    }

    public void setCodigoCertificado(String codigoCertificado) {
        this.codigoCertificado = codigoCertificado;
    }

    public String getCodigoVerificacion() {
        return codigoVerificacion;
    }

    public void setCodigoVerificacion(String codigoVerificacion) {
        this.codigoVerificacion = codigoVerificacion;
    }

    public LocalDate getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(LocalDate fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getArchivoPdf() {
        return archivoPdf;
    }

    public void setArchivoPdf(String archivoPdf) {
        this.archivoPdf = archivoPdf;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
