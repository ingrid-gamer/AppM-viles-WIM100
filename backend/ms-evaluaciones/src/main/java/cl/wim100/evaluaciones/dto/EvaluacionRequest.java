package cl.wim100.evaluaciones.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
public record EvaluacionRequest(
 @NotNull @Positive Long candidataId,
 @NotBlank @Size(max=100) String evaluadoraClave,
 @NotBlank @Size(max=100) String evaluadoraNombre,
 @NotBlank @Size(min=20,max=400) String observacionGeneral,
 @NotNull @Size(min=5,max=5) List<@Valid PuntajeRequest> puntajes
) {}
