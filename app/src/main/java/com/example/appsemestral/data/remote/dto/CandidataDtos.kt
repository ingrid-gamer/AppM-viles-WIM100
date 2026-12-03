package com.example.appsemestral.data.remote.dto

data class CandidataRequestDto(
    val nombre: String,
    val correo: String,
    val telefono: String,
    val area: String,
    val aniosExperiencia: Int,
    val resumen: String,
    val linkedin: String,
    val estado: String,
    val registradaPor: String
)

data class CandidataResponseDto(
    val id: Long,
    val nombre: String,
    val correo: String,
    val telefono: String,
    val area: String,
    val aniosExperiencia: Int,
    val resumen: String,
    val linkedin: String,
    val estado: String,
    val registradaPor: String,
    val fechaRegistro: String
)

data class EstadoCandidataRequestDto(val estado: String)
