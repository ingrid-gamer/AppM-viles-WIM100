package cl.wim100.evaluaciones.dto;
import jakarta.validation.constraints.*;
public record PuntajeRequest(@NotNull Long criterioId,@NotNull @Min(1) @Max(5) Integer puntaje,@NotNull @Size(max=500) String observacion) {}
