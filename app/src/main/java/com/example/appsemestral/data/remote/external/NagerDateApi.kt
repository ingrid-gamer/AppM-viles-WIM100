package com.example.appsemestral.data.remote.external

import com.example.appsemestral.data.remote.dto.FeriadoDto
import retrofit2.http.GET
import retrofit2.http.Path

interface NagerDateApi {
    @GET("api/v4/Holidays/{countryCode}/{year}")
    suspend fun feriados(@Path("countryCode") countryCode: String, @Path("year") year: Int): List<FeriadoDto>
}
