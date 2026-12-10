package pe.oegpp.oegpp_backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "matricula_modulo")
public class MatriculaModulo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_matricula_modulo")
    private Long idMatriculaModulo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_matricula", nullable = false)
    private Matricula matricula;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_modulo", nullable = false)
    private Modulo modulo;

    @Column(nullable = false, length = 20)
    private String estado = "PENDIENTE";

    @Column(precision = 5, scale = 2)
    private BigDecimal nota;

    @Column(name = "fecha_inicio")
    private LocalDate fechaInicio;

    @Column(name = "fecha_culminacion")
    private LocalDate fechaCulminacion;

    @Column(name = "fecha_registro", insertable = false, updatable = false)
    private OffsetDateTime fechaRegistro;

    @Column(columnDefinition = "text")
    private String observaciones;

    public Long getIdMatriculaModulo() { return idMatriculaModulo; }
    public void setIdMatriculaModulo(Long idMatriculaModulo) { this.idMatriculaModulo = idMatriculaModulo; }
    public Matricula getMatricula() { return matricula; }
    public void setMatricula(Matricula matricula) { this.matricula = matricula; }
    public Modulo getModulo() { return modulo; }
    public void setModulo(Modulo modulo) { this.modulo = modulo; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public BigDecimal getNota() { return nota; }
    public void setNota(BigDecimal nota) { this.nota = nota; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public LocalDate getFechaCulminacion() { return fechaCulminacion; }
    public void setFechaCulminacion(LocalDate fechaCulminacion) { this.fechaCulminacion = fechaCulminacion; }
    public OffsetDateTime getFechaRegistro() { return fechaRegistro; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}