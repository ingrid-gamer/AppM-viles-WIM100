package cl.wim100.evaluaciones.entity;
import jakarta.persistence.*;
@Entity @Table(name="puntajes_criterio",uniqueConstraints=@UniqueConstraint(name="uk_puntaje_criterio",columnNames={"evaluacion_id","criterio_id"}))
public class PuntajeCriterio {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="evaluacion_id",nullable=false) private Evaluacion evaluacion;
 @ManyToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(name="criterio_id",nullable=false) private Criterio criterio;
 @Column(nullable=false) private Integer puntaje;
 @Column(nullable=false,length=500) private String observacion;
 protected PuntajeCriterio(){}
 public PuntajeCriterio(Criterio criterio,Integer puntaje,String observacion){this.criterio=criterio;this.puntaje=puntaje;this.observacion=observacion;}
 void setEvaluacion(Evaluacion e){evaluacion=e;}
 public Criterio getCriterio(){return criterio;} public Integer getPuntaje(){return puntaje;} public String getObservacion(){return observacion;}
}
