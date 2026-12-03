package cl.wim100.evaluaciones.dto;
import cl.wim100.evaluaciones.entity.PuntajeCriterio;
public record PuntajeResponse(Long criterioId,String criterioNombre,Integer peso,Integer puntaje,String observacion) {
 public static PuntajeResponse from(PuntajeCriterio p){return new PuntajeResponse(p.getCriterio().getId(),p.getCriterio().getNombre(),p.getCriterio().getPeso(),p.getPuntaje(),p.getObservacion());}
}
