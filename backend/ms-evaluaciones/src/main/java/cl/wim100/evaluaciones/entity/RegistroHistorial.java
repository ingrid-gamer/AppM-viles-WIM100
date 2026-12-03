package cl.wim100.evaluaciones.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="registro_historial")
public class RegistroHistorial {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=100) private String usuario;
 @Column(nullable=false,length=80) private String accion;
 @Column(nullable=false,length=2000) private String detalle;
 @Column(nullable=false) private LocalDateTime fecha;
 @PrePersist void prePersist(){if(fecha==null)fecha=LocalDateTime.now();}
 protected RegistroHistorial(){}
 public RegistroHistorial(String usuario,String accion,String detalle){this.usuario=usuario;this.accion=accion;this.detalle=detalle;}
 public Long getId(){return id;} public String getUsuario(){return usuario;} public String getAccion(){return accion;} public String getDetalle(){return detalle;} public LocalDateTime getFecha(){return fecha;}
}
