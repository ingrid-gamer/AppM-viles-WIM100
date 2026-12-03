package com.example.appsemestral.data.remote.dto

data class PuntajeRequestDto(
    val criterioId: Long,
    val puntaje: Int,
    val observacion: String
)

data class EvaluacionRequestDto(
    val candidataId: Long,
    val evaluadoraClave: String,
    val evaluadoraNombre: String,
    val observacionGeneral: String,
    val puntajes: List<PuntajeRequestDto>
)

data class PuntajeResponseDto(
    val criterioId: Long,
    val criterioNombre: String,
    val peso: Int,
    val puntaje: Int,
    val observacion: String
)

data class EvaluacionResponseDto(
    val id: Long,
    val candidataId: Long,
    val evaluadoraClave: String,
    val evaluadoraNombre: String,
    val puntajeTotal: Double,
    val categoria: String,
    val observacionGeneral: String,
    val fecha: String,
    val ultimoEditorNombre: String,
    val puntajes: List<PuntajeResponseDto>
)

data class RegistroHistorialRequestDto(val usuario: String, val accion: String, val detalle: String)
data class RegistroHistorialResponseDto(val id: Long, val usuario: String, val accion: String, val detalle: String, val fecha: String)

data class RankingResponseDto(
    val candidataId: Long,
    val nombreCandidata: String,
    val promedio: Double,
    val cantidadEvaluaciones: Int,
    val categoria: String
)
