package cl.wim100.candidatas.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "candidatas", uniqueConstraints = @UniqueConstraint(name = "uk_candidatas_correo", columnNames = "correo"))
public class Candidata {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 100) private String nombre;
    @Column(nullable = false, length = 160) private String correo;
    @Column(nullable = false, length = 30) private String telefono;
    @Column(nullable = false, length = 100) private String area;
    @Column(nullable = false) private Integer aniosExperiencia;
    @Column(nullable = false, columnDefinition = "TEXT") private String resumen;
    @Column(nullable = false, length = 300) private String linkedin;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30) private EstadoCandidata estado;
    @Column(nullable = false, length = 100) private String registradaPor;
    @Column(nullable = false) private LocalDateTime fechaRegistro;

    @PrePersist void prePersist() { if (fechaRegistro == null) fechaRegistro = LocalDateTime.now(); if (estado == null) estado = EstadoCandidata.Postulada; }
    public Long getId() { return id; }
    public String getNombre() { return nombre; } public void setNombre(String v) { nombre=v; }
    public String getCorreo() { return correo; } public void setCorreo(String v) { correo=v; }
    public String getTelefono() { return telefono; } public void setTelefono(String v) { telefono=v; }
    public String getArea() { return area; } public void setArea(String v) { area=v; }
    public Integer getAniosExperiencia() { return aniosExperiencia; } public void setAniosExperiencia(Integer v) { aniosExperiencia=v; }
    public String getResumen() { return resumen; } public void setResumen(String v) { resumen=v; }
    public String getLinkedin() { return linkedin; } public void setLinkedin(String v) { linkedin=v; }
    public EstadoCandidata getEstado() { return estado; } public void setEstado(EstadoCandidata v) { estado=v; }
    public String getRegistradaPor() { return registradaPor; } public void setRegistradaPor(String v) { registradaPor=v; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
}
