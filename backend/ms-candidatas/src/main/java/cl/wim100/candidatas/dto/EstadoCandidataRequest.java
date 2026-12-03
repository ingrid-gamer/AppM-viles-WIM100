package cl.wim100.candidatas.dto;
import cl.wim100.candidatas.entity.EstadoCandidata;
import jakarta.validation.constraints.NotNull;
public record EstadoCandidataRequest(@NotNull EstadoCandidata estado) {}
