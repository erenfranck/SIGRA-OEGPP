package pe.oegpp.oegpp_backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "modulos")
public class Modulo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_modulo")
    private Long idModulo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_curso", nullable = false)
    private Curso curso;

    @Column(nullable = false, length = 30)
    private String codigo;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(columnDefinition = "text")
    private String descripcion;

    @Column(nullable = false)
    private Integer orden;

    @Column(name = "horas_academicas", nullable = false)
    private Integer horasAcademicas;

    @Column(nullable = false, length = 20)
    private String estado = "ACTIVO";

    public Long getIdModulo() { return idModulo; }
    public void setIdModulo(Long idModulo) { this.idModulo = idModulo; }
    public Curso getCurso() { return curso; }
    public void setCurso(Curso curso) { this.curso = curso; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Integer getOrden() { return orden; }
    public void setOrden(Integer orden) { this.orden = orden; }
    public Integer getHorasAcademicas() { return horasAcademicas; }
    public void setHorasAcademicas(Integer horasAcademicas) { this.horasAcademicas = horasAcademicas; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}