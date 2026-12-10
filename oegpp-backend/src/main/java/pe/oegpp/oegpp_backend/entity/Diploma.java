package pe.oegpp.oegpp_backend.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "diplomas")
public class Diploma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_diploma")
    private Long idDiploma;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_matricula", nullable = false)
    private Matricula matricula;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_libro")
    private Libro libro;

    // Página del libro donde está registrado.
    @Column
    private Integer folio;

    @Column(name = "numero_registro", length = 50)
    private String numeroRegistro;

    @Column(name = "codigo_diploma", nullable = false, length = 100)
    private String codigoDiploma;

    @Column(name = "codigo_historico", length = 100)
    private String codigoHistorico;

    @Column(name = "codigo_verificacion", nullable = false, length = 150)
    private String codigoVerificacion;

    @Column(name = "fecha_emision")
    private LocalDate fechaEmision;

    @Column(name = "fecha_culminacion")
    private LocalDate fechaCulminacion;

    @Column(name = "horas_academicas")
    private Integer horasAcademicas;

    @Column(nullable = false, length = 20)
    private String estado = "EMITIDO";

    @Column(name = "archivo_pdf", length = 500)
    private String archivoPdf;

    @Column(columnDefinition = "text")
    private String observaciones;

    public Long getIdDiploma() { return idDiploma; }
    public void setIdDiploma(Long idDiploma) { this.idDiploma = idDiploma; }
    public Matricula getMatricula() { return matricula; }
    public void setMatricula(Matricula matricula) { this.matricula = matricula; }
    public Libro getLibro() { return libro; }
    public void setLibro(Libro libro) { this.libro = libro; }
    public Integer getFolio() { return folio; }
    public void setFolio(Integer folio) { this.folio = folio; }
    public String getNumeroRegistro() { return numeroRegistro; }
    public void setNumeroRegistro(String numeroRegistro) { this.numeroRegistro = numeroRegistro; }
    public String getCodigoHistorico() { return codigoHistorico; }
    public void setCodigoHistorico(String codigoHistorico) { this.codigoHistorico = codigoHistorico; }

    public String getCodigoDiploma() { return codigoDiploma; }
    public void setCodigoDiploma(String codigoDiploma) { this.codigoDiploma = codigoDiploma; }
    public String getCodigoVerificacion() { return codigoVerificacion; }
    public void setCodigoVerificacion(String codigoVerificacion) { this.codigoVerificacion = codigoVerificacion; }
    public LocalDate getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(LocalDate fechaEmision) { this.fechaEmision = fechaEmision; }
    public LocalDate getFechaCulminacion() { return fechaCulminacion; }
    public void setFechaCulminacion(LocalDate fechaCulminacion) { this.fechaCulminacion = fechaCulminacion; }
    public Integer getHorasAcademicas() { return horasAcademicas; }
    public void setHorasAcademicas(Integer horasAcademicas) { this.horasAcademicas = horasAcademicas; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getArchivoPdf() { return archivoPdf; }
    public void setArchivoPdf(String archivoPdf) { this.archivoPdf = archivoPdf; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}