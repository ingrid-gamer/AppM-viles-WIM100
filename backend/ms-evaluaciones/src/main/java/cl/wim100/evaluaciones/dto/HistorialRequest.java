package cl.wim100.evaluaciones.dto;
import jakarta.validation.constraints.*;
public record HistorialRequest(@NotBlank @Size(max=100) String usuario,@NotBlank @Size(max=80) String accion,@NotBlank @Size(max=2000) String detalle) {}
