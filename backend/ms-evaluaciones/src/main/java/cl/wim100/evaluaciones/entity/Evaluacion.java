package cl.wim100.evaluaciones.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
@Entity @Table(name="evaluaciones", uniqueConstraints=@UniqueConstraint(name="uk_evaluacion_candidata_evaluadora",columnNames={"candidata_id","evaluadora_clave"}))
public class Evaluacion {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="candidata_id",nullable=false) private Long candidataId;
 @Column(name="evaluadora_clave",nullable=false,length=100) private String evaluadoraClave;
 @Column(name="evaluadora_nombre",nullable=false,length=100) private String evaluadoraNombre;
 @Column(name="puntaje_total",nullable=false) private Double puntajeTotal;
 @Column(nullable=false,length=50) private String categoria;
 @Column(name="observacion_general",nullable=false,length=400) private String observacionGeneral;
 @Column(nullable=false) private LocalDateTime fecha;
 @Column(name="ultimo_editor_nombre",nullable=false,length=100) private String ultimoEditorNombre="";
 @OneToMany(mappedBy="evaluacion",cascade=CascadeType.ALL,orphanRemoval=true,fetch=FetchType.EAGER)
 private List<PuntajeCriterio> puntajes=new ArrayList<>();
 @PrePersist void prePersist(){if(fecha==null)fecha=LocalDateTime.now();}
 public void reemplazarPuntajes(List<PuntajeCriterio> nuevos){puntajes.clear(); for(PuntajeCriterio p:nuevos){p.setEvaluacion(this);puntajes.add(p);}}
 public void agregarPuntaje(PuntajeCriterio p){p.setEvaluacion(this);puntajes.add(p);}
 public Long getId(){return id;} public Long getCandidataId(){return candidataId;} public void setCandidataId(Long v){candidataId=v;}
 public String getEvaluadoraClave(){return evaluadoraClave;} public void setEvaluadoraClave(String v){evaluadoraClave=v;}
 public String getEvaluadoraNombre(){return evaluadoraNombre;} public void setEvaluadoraNombre(String v){evaluadoraNombre=v;}
 public Double getPuntajeTotal(){return puntajeTotal;} public void setPuntajeTotal(Double v){puntajeTotal=v;}
 public String getCategoria(){return categoria;} public void setCategoria(String v){categoria=v;}
 public String getObservacionGeneral(){return observacionGeneral;} public void setObservacionGeneral(String v){observacionGeneral=v;}
 public LocalDateTime getFecha(){return fecha;} public String getUltimoEditorNombre(){return ultimoEditorNombre;} public void setUltimoEditorNombre(String v){ultimoEditorNombre=v;}
 public List<PuntajeCriterio> getPuntajes(){return puntajes;}
}
