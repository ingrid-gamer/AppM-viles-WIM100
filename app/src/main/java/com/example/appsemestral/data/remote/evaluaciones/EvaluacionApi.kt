package com.example.appsemestral.data.remote.evaluaciones

import com.example.appsemestral.data.remote.dto.EvaluacionRequestDto
import com.example.appsemestral.data.remote.dto.EvaluacionResponseDto
import com.example.appsemestral.data.remote.dto.RankingResponseDto
import com.example.appsemestral.data.remote.dto.RegistroHistorialRequestDto
import com.example.appsemestral.data.remote.dto.RegistroHistorialResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface EvaluacionApi {
    @POST("api/evaluaciones") suspend fun crear(@Body request: EvaluacionRequestDto): EvaluacionResponseDto
    @GET("api/evaluaciones/{id}") suspend fun obtener(@Path("id") id: Long): EvaluacionResponseDto
    @GET("api/evaluaciones") suspend fun listarPorCandidata(@Query("candidataId") candidataId: Long): List<EvaluacionResponseDto>
    @PUT("api/evaluaciones/{id}") suspend fun actualizar(@Path("id") id: Long, @Body request: EvaluacionRequestDto): EvaluacionResponseDto
    @GET("api/resultados/ranking") suspend fun ranking(): List<RankingResponseDto>
    @GET("api/historial") suspend fun historial(): List<RegistroHistorialResponseDto>
    @POST("api/historial") suspend fun registrarHistorial(@Body request: RegistroHistorialRequestDto): RegistroHistorialResponseDto
}
