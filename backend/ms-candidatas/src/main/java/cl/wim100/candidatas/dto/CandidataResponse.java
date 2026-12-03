package cl.wim100.candidatas.dto;
import cl.wim100.candidatas.entity.Candidata;
import java.time.LocalDateTime;
import cl.wim100.candidatas.entity.EstadoCandidata;
public record CandidataResponse(Long id, String nombre, String correo, String telefono, String area,
 Integer aniosExperiencia, String resumen, String linkedin, EstadoCandidata estado,
 String registradaPor, LocalDateTime fechaRegistro) {
 public static CandidataResponse from(Candidata c) { return new CandidataResponse(c.getId(), c.getNombre(), c.getCorreo(), c.getTelefono(), c.getArea(), c.getAniosExperiencia(), c.getResumen(), c.getLinkedin(), c.getEstado(), c.getRegistradaPor(), c.getFechaRegistro()); }
}
