package cl.wim100.evaluaciones.dto;
import cl.wim100.evaluaciones.entity.RegistroHistorial;
import java.time.LocalDateTime;
public record HistorialResponse(Long id,String usuario,String accion,String detalle,LocalDateTime fecha) {
 public static HistorialResponse from(RegistroHistorial r){return new HistorialResponse(r.getId(),r.getUsuario(),r.getAccion(),r.getDetalle(),r.getFecha());}
}
