package cl.wim100.candidatas.dto;
import cl.wim100.candidatas.entity.EstadoCandidata;
import jakarta.validation.constraints.*;
public record CandidataRequest(
    @NotBlank @Size(max=100) String nombre,
    @NotBlank @Email @Size(max=160) String correo,
    @NotBlank @Size(max=30) String telefono,
    @NotBlank @Size(max=100) String area,
    @NotNull @Min(0) @Max(60) Integer aniosExperiencia,
    @NotBlank @Size(max=5000) String resumen,
    @NotBlank @Size(max=300) String linkedin,
    EstadoCandidata estado,
    @NotBlank @Size(max=100) String registradaPor
) {}
