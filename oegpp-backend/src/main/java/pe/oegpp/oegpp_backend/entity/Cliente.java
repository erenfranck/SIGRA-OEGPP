package pe.oegpp.oegpp_backend.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

// @Entity: esta clase representa una tabla de la base de datos.
@Entity
// @Table: nombre real de la tabla en PostgreSQL.
@Table(name = "clientes")
public class Cliente {

    // @Id: es la clave primaria.
    // @GeneratedValue(IDENTITY): la base de datos genera el número sola (GENERATED ALWAYS AS IDENTITY).
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cliente")
    private Long idCliente;

    // @Column(name = ...): une el nombre Java (tipoDocumento) con el de la columna (tipo_documento).
    // nullable = false  -> equivale a NOT NULL.   length = 20 -> equivale a VARCHAR(20).
    @Column(name = "tipo_documento", nullable = false, length = 20)
    private String tipoDocumento;

    @Column(name = "numero_documento", nullable = false, length = 30)
    private String numeroDocumento;

    // Si la columna se llama igual que el campo, no hace falta poner name.
    @Column(nullable = false, length = 100)
    private String nombres;

    @Column(name = "apellido_paterno", nullable = false, length = 100)
    private String apellidoPaterno;

    @Column(name = "apellido_materno", length = 100)
    private String apellidoMaterno;

    @Column(length = 150)
    private String correo;

    @Column(length = 30)
    private String telefono;

    @Column(length = 255)
    private String direccion;

    // Valor inicial "ACTIVO": así no se envía vacío (la columna es NOT NULL).
    @Column(nullable = false, length = 20)
    private String estado = "ACTIVO";

    // insertable/updatable = false: Java NO la envía; la llena PostgreSQL (DEFAULT CURRENT_TIMESTAMP).
    @Column(name = "fecha_registro", insertable = false, updatable = false)
    private OffsetDateTime fechaRegistro;

    // Getters y setters: permiten leer y cambiar cada campo.
    // fechaRegistro solo tiene getter porque nunca la cambiamos desde Java.
    public Long getIdCliente() { return idCliente; }
    public void setIdCliente(Long idCliente) { this.idCliente = idCliente; }
    public String getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(String tipoDocumento) { this.tipoDocumento = tipoDocumento; }
    public String getNumeroDocumento() { return numeroDocumento; }
    public void setNumeroDocumento(String numeroDocumento) { this.numeroDocumento = numeroDocumento; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidoPaterno() { return apellidoPaterno; }
    public void setApellidoPaterno(String apellidoPaterno) { this.apellidoPaterno = apellidoPaterno; }
    public String getApellidoMaterno() { return apellidoMaterno; }
    public void setApellidoMaterno(String apellidoMaterno) { this.apellidoMaterno = apellidoMaterno; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public OffsetDateTime getFechaRegistro() { return fechaRegistro; }
}