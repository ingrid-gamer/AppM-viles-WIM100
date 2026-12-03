package com.example.appsemestral.data.remote.mapper

import com.example.appsemestral.data.local.EvaluacionEntity
import com.example.appsemestral.data.local.PuntajeCriterioEntity
import com.example.appsemestral.data.remote.dto.EvaluacionRequestDto
import com.example.appsemestral.data.remote.dto.PuntajeRequestDto

fun EvaluacionEntity.toRequestDto(candidataServerId: Long, puntajes: List<PuntajeCriterioEntity>) = EvaluacionRequestDto(
    candidataId = candidataServerId,
    evaluadoraClave = evaluadoraClave,
    evaluadoraNombre = evaluadoraNombre,
    observacionGeneral = observacionGeneral,
    puntajes = puntajes.map { PuntajeRequestDto(it.criterioId, it.puntaje, it.observacion) }
)
