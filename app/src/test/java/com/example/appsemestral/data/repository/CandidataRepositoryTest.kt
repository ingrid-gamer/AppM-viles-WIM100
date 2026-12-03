package com.example.appsemestral.data.repository

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.appsemestral.data.local.CandidataEntity
import com.example.appsemestral.data.local.WimDatabase
import com.example.appsemestral.data.remote.candidatas.CandidataApi
import com.example.appsemestral.data.remote.dto.CandidataResponseDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CandidataRepositoryTest {
    private lateinit var db: WimDatabase
    private lateinit var repo: CandidataRepository
    private lateinit var api: CandidataApi

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, WimDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        api = mockk()
        val history = HistorialRepository(db.historialDao())
        repo = CandidataRepository(db, db.candidataDao(), history, api)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun guardaLocalYSincronizaServerId() = runBlocking {
        coEvery { api.crear(any()) } returns response(id = 44L, correo = "ana@example.com")

        val estado = repo.registrar(candidata(correo = " Ana@Example.com "))
        val saved = db.candidataDao().obtenerPorId(1L)!!

        assertEquals(EstadoSincronizacionCandidata.SINCRONIZADA, estado)
        assertEquals("ana@example.com", saved.correo)
        assertEquals(44L, saved.serverId)
        assertEquals("SYNCED", saved.syncStatus)
    }

    @Test
    fun rechazaCorreoDuplicadoLocalSinDistinguirMayusculasNiEspacios() = runBlocking {
        db.candidataDao().insertar(candidata(correo = "ana@example.com"))

        val error = assertThrows(CorreoCandidataDuplicadoException::class.java) {
            runBlocking { repo.registrar(candidata(correo = " ANA@EXAMPLE.COM ")) }
        }

        assertTrue(error.message.orEmpty().contains("Ya existe"))
        assertEquals(1, db.candidataDao().cantidad())
    }

    @Test
    fun unaRestriccionUnicaDistintaAlCorreoNoSeInformaComoDuplicado() = runBlocking {
        db.candidataDao().insertar(candidata(correo = "ana@example.com", serverId = 44L, syncStatus = "SYNCED"))

        assertThrows(SQLiteConstraintException::class.java) {
            runBlocking {
                repo.registrar(candidata(correo = "beatriz@example.com", serverId = 44L))
            }
        }
        assertEquals(1, db.candidataDao().cantidad())
    }

    @Test
    fun editarConservandoElCorreoPropioEsValido() = runBlocking {
        db.candidataDao().insertar(candidata(correo = "ana@example.com", serverId = 44L, syncStatus = "SYNCED"))
        coEvery { api.actualizar(44L, any()) } returns response(id = 44L, correo = "ana@example.com")

        val original = db.candidataDao().obtenerPorId(1L)!!
        val estado = repo.actualizarDatos(1L, original.copy(nombre = "Ana Pérez actualizada", correo = "ANA@example.com"))
        val saved = db.candidataDao().obtenerPorId(1L)!!

        assertEquals(EstadoSincronizacionCandidata.SINCRONIZADA, estado)
        assertEquals("ana@example.com", saved.correo)
        assertEquals("Ana Pérez actualizada", saved.nombre)
        assertEquals("SYNCED", saved.syncStatus)
    }

    @Test
    fun editarConCorreoDeOtraCandidataEsRechazado() = runBlocking {
        db.candidataDao().insertar(candidata(correo = "ana@example.com"))
        db.candidataDao().insertar(candidata(correo = "beatriz@example.com"))

        assertThrows(CorreoCandidataDuplicadoException::class.java) {
            runBlocking {
                repo.actualizarDatos(
                    1L,
                    db.candidataDao().obtenerPorId(1L)!!.copy(correo = "BEATRIZ@example.com")
                )
            }
        }

        assertEquals("ana@example.com", db.candidataDao().obtenerPorId(1L)!!.correo)
        assertEquals("beatriz@example.com", db.candidataDao().obtenerPorId(2L)!!.correo)
    }

    @Test
    fun rechazoHttp409RevierteAltaLocalYExponeMensajeDeDuplicidad() = runBlocking {
        val body = """{"status":409,"message":"El correo ya está registrado."}"""
            .toResponseBody("application/json".toMediaType())
        coEvery { api.crear(any()) } throws HttpException(Response.error<CandidataResponseDto>(409, body))

        val error = assertThrows(CorreoCandidataDuplicadoException::class.java) {
            runBlocking { repo.registrar(candidata(correo = "ana@example.com")) }
        }

        assertEquals("El correo ya está registrado.", error.message)
        assertEquals(0, db.candidataDao().cantidad())
        assertNull(db.candidataDao().buscarPorCorreo("ana@example.com"))
        assertTrue(db.historialDao().observarTodo().first().any { it.accion == "CANDIDATA_REGISTRO_RECHAZADO" })
    }

    @Test
    fun caidaDeRedConservaRegistroLocalComoPendiente() = runBlocking {
        coEvery { api.crear(any()) } throws IOException("sin conexión")

        val estado = repo.registrar(candidata(correo = "ana@example.com"))
        val saved = db.candidataDao().obtenerPorId(1L)!!

        assertEquals(EstadoSincronizacionCandidata.PENDIENTE, estado)
        assertEquals("PENDING", saved.syncStatus)
        assertNull(saved.serverId)
    }

    @Test
    fun rechazoHttpAlEditarRestauraLosDatosAnteriores() = runBlocking {
        db.candidataDao().insertar(candidata(correo = "ana@example.com", serverId = 44L, syncStatus = "SYNCED"))
        val body = """{"status":409,"message":"El correo ya pertenece a otra candidata."}"""
            .toResponseBody("application/json".toMediaType())
        coEvery { api.actualizar(44L, any()) } throws HttpException(Response.error<CandidataResponseDto>(409, body))

        assertThrows(CorreoCandidataDuplicadoException::class.java) {
            runBlocking {
                repo.actualizarDatos(
                    1L,
                    db.candidataDao().obtenerPorId(1L)!!.copy(correo = "ocupado@example.com")
                )
            }
        }

        val saved = db.candidataDao().obtenerPorId(1L)!!
        assertEquals("ana@example.com", saved.correo)
        assertEquals("SYNCED", saved.syncStatus)
        assertEquals(44L, saved.serverId)
        assertFalse(saved.correo == "ocupado@example.com")
    }

    @Test
    fun eliminaEnServidorAntesDeBorrarRoom() = runBlocking {
        db.candidataDao().insertar(candidata(correo = "ana@example.com", serverId = 44L, syncStatus = "SYNCED"))
        coEvery { api.eliminar(44L) } returns Unit

        repo.eliminar(1L)

        assertNull(db.candidataDao().obtenerPorId(1L))
        assertTrue(db.historialDao().observarTodo().first().any { it.accion == "CANDIDATA_ELIMINADA" })
        io.mockk.coVerify(exactly = 1) { api.eliminar(44L) }
    }

    @Test
    fun errorDeRedAlEliminarConservaLaFilaLocal() = runBlocking {
        db.candidataDao().insertar(candidata(correo = "ana@example.com", serverId = 44L, syncStatus = "SYNCED"))
        coEvery { api.eliminar(44L) } throws IOException("sin conexión")

        assertThrows(IOException::class.java) {
            runBlocking { repo.eliminar(1L) }
        }
        assertNotNull(db.candidataDao().obtenerPorId(1L))
    }

    @Test
    fun rechazoHttpNoSePresentaComoRegistroExitoso() = runBlocking {
        val body = """{"status":500,"message":"No fue posible guardar en el servidor."}"""
            .toResponseBody("application/json".toMediaType())
        coEvery { api.crear(any()) } throws HttpException(Response.error<CandidataResponseDto>(500, body))

        val error = assertThrows(CandidataApiException::class.java) {
            runBlocking { repo.registrar(candidata(correo = "ana@example.com")) }
        }

        assertTrue(error.message.orEmpty().contains("No fue posible guardar"))
        assertEquals(0, db.candidataDao().cantidad())
    }

    @Test
    fun conflictoHttpQueNoMencionaCorreoNoSeClasificaComoDuplicado() = runBlocking {
        val body = """{"status":409,"message":"La operación viola una restricción de integridad."}"""
            .toResponseBody("application/json".toMediaType())
        coEvery { api.crear(any()) } throws HttpException(Response.error<CandidataResponseDto>(409, body))

        val error = assertThrows(CandidataApiException::class.java) {
            runBlocking { repo.registrar(candidata(correo = "ana@example.com")) }
        }

        assertFalse(error is CorreoCandidataDuplicadoException)
        assertEquals(0, db.candidataDao().cantidad())
    }

    private fun candidata(
        correo: String,
        serverId: Long? = null,
        syncStatus: String = "LOCAL"
    ) = CandidataEntity(
        nombre = "Ana Pérez",
        correo = correo,
        telefono = "+56 9 1234 5678",
        area = "Tecnología",
        aniosExperiencia = 3,
        resumen = "Resumen de prueba suficientemente largo para el registro.",
        linkedin = "https://linkedin.com/in/ana",
        cvUri = "content://cv",
        registradaPor = "Ingrid",
        serverId = serverId,
        syncStatus = syncStatus
    )

    private fun response(id: Long, correo: String) = CandidataResponseDto(
        id = id,
        nombre = "Ana Pérez",
        correo = correo,
        telefono = "+56 9 1234 5678",
        area = "Tecnología",
        aniosExperiencia = 3,
        resumen = "Resumen de prueba suficientemente largo.",
        linkedin = "https://linkedin.com/in/ana",
        estado = "Postulada",
        registradaPor = "Ingrid",
        fechaRegistro = "2026-11-30T10:00:00"
    )
}
