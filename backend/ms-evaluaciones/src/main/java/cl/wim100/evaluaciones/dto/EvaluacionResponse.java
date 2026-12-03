package cl.wim100.evaluaciones.dto;
import cl.wim100.evaluaciones.entity.Evaluacion;
import java.time.LocalDateTime;
import java.util.List;
public record EvaluacionResponse(Long id,Long candidataId,String evaluadoraClave,String evaluadoraNombre,Double puntajeTotal,String categoria,String observacionGeneral,LocalDateTime fecha,String ultimoEditorNombre,List<PuntajeResponse> puntajes) {
 public static EvaluacionResponse from(Evaluacion e){return new EvaluacionResponse(e.getId(),e.getCandidataId(),e.getEvaluadoraClave(),e.getEvaluadoraNombre(),e.getPuntajeTotal(),e.getCategoria(),e.getObservacionGeneral(),e.getFecha(),e.getUltimoEditorNombre(),e.getPuntajes().stream().map(PuntajeResponse::from).toList());}
}
