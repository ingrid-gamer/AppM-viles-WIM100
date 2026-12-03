package com.example.appsemestral.data.repository

import com.example.appsemestral.data.remote.dto.FeriadoDto
import com.example.appsemestral.data.remote.external.NagerDateApi
import java.time.LocalDate

class FeriadosRepository(private val api: NagerDateApi) {
    suspend fun obtenerFeriadosChile(year: Int): List<FeriadoDto> =
        api.feriados("CL", year)
            .filter { it.date >= LocalDate.now().toString() }
            .sortedBy { it.date }
}
