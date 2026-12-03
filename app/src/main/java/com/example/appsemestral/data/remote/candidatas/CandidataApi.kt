package com.example.appsemestral.data.remote.candidatas

import com.example.appsemestral.data.remote.dto.CandidataRequestDto
import com.example.appsemestral.data.remote.dto.CandidataResponseDto
import com.example.appsemestral.data.remote.dto.EstadoCandidataRequestDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface CandidataApi {
    @GET("api/candidatas") suspend fun listar(): List<CandidataResponseDto>
    @GET("api/candidatas/{id}") suspend fun obtener(@Path("id") id: Long): CandidataResponseDto
    @POST("api/candidatas") suspend fun crear(@Body request: CandidataRequestDto): CandidataResponseDto
    @PUT("api/candidatas/{id}") suspend fun actualizar(@Path("id") id: Long, @Body request: CandidataRequestDto): CandidataResponseDto
    @PATCH("api/candidatas/{id}/estado") suspend fun cambiarEstado(@Path("id") id: Long, @Body request: EstadoCandidataRequestDto): CandidataResponseDto
    @DELETE("api/candidatas/{id}") suspend fun eliminar(@Path("id") id: Long)
}
