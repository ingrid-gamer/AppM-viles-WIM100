package com.example.appsemestral.data.remote

import com.example.appsemestral.BuildConfig
import com.example.appsemestral.data.remote.candidatas.CandidataApi
import com.example.appsemestral.data.remote.evaluaciones.EvaluacionApi
import com.example.appsemestral.data.remote.external.NagerDateApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Fábrica única de Retrofit; cada servicio conserva su propia URL base. */
object NetworkModule {
    private fun client(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG && BuildConfig.NETWORK_LOGGING) {
                HttpLoggingInterceptor.Level.BASIC
            } else HttpLoggingInterceptor.Level.NONE
        }
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .callTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    private fun retrofit(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client())
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    fun candidatas(baseUrl: String = BuildConfig.MS_CANDIDATAS_BASE_URL): CandidataApi =
        retrofit(baseUrl).create(CandidataApi::class.java)

    fun evaluaciones(baseUrl: String = BuildConfig.MS_EVALUACIONES_BASE_URL): EvaluacionApi =
        retrofit(baseUrl).create(EvaluacionApi::class.java)

    fun nagerDate(): NagerDateApi = retrofit("https://nagerholidays.com/").create(NagerDateApi::class.java)
}
