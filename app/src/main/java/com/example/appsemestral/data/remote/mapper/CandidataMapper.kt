package com.example.appsemestral.data.remote.mapper

import com.example.appsemestral.data.local.CandidataEntity
import com.example.appsemestral.data.remote.dto.CandidataRequestDto
import com.example.appsemestral.data.remote.dto.CandidataResponseDto
import com.example.appsemestral.domain.model.EstadoCandidata

fun CandidataEntity.toRequestDto() = CandidataRequestDto(
    nombre = nombre, correo = correo, telefono = telefono, area = area,
    aniosExperiencia = aniosExperiencia, resumen = resumen, linkedin = linkedin,
    estado = estado.name, registradaPor = registradaPor
)

fun CandidataResponseDto.toEntity(localId: Long = 0L, cvUri: String = "") = CandidataEntity(
    id = localId, nombre = nombre, correo = correo, telefono = telefono, area = area,
    aniosExperiencia = aniosExperiencia, resumen = resumen, linkedin = linkedin,
    cvUri = cvUri, estado = runCatching { EstadoCandidata.valueOf(estado) }.getOrDefault(EstadoCandidata.Postulada),
    registradaPor = registradaPor, fechaRegistro = runCatching { java.time.LocalDateTime.parse(fechaRegistro).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli() }.getOrDefault(System.currentTimeMillis()),
    serverId = id, syncStatus = "SYNCED"
)
