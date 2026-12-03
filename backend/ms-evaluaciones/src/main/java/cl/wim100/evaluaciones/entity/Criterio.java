package cl.wim100.evaluaciones.entity;
import jakarta.persistence.*;
@Entity @Table(name="criterios")
public class Criterio {
 @Id private Long id;
 @Column(nullable=false,length=100) private String nombre;
 @Column(nullable=false,length=500) private String descripcion;
 @Column(nullable=false) private Integer peso;
 @Column(nullable=false) private Integer orden;
 protected Criterio() {}
 public Long getId(){return id;} public String getNombre(){return nombre;} public Integer getPeso(){return peso;} public Integer getOrden(){return orden;}
}
