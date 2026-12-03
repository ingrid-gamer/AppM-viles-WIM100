package com.example.appsemestral.data.repository

import com.example.appsemestral.data.remote.dto.FeriadoDto
import com.example.appsemestral.data.remote.external.NagerDateApi
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class FeriadosRepositoryTest {
    @Test fun devuelveFeriadosDeChileOrdenadosYNoPasados() = runBlocking {
        val api = mockk<NagerDateApi>()
        val today = LocalDate.now()
        val yesterday = today.minusDays(1).toString()
        val tomorrow = today.plusDays(1).toString()
        val dto = { date: String, name: String ->
            FeriadoDto(date, name, "CL", true, null, listOf("Public"))
        }
        coEvery { api.feriados("CL", today.year) } returns listOf(dto(tomorrow, "Futuro"), dto(yesterday, "Pasado"))
        val result = FeriadosRepository(api).obtenerFeriadosChile(today.year)
        assertEquals(listOf("Futuro"), result.map { it.name })
    }
}
