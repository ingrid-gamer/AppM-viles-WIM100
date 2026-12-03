
package com.example.appsemestral.data.repository

import android.content.Context
import androidx.room.Room
import androidx.room.withTransaction
import androidx.test.core.app.ApplicationProvider
import com.example.appsemestral.data.local.*
import com.example.appsemestral.data.remote.dto.EvaluacionResponseDto
import com.example.appsemestral.data.remote.evaluaciones.EvaluacionApi
import com.example.appsemestral.domain.model.EvaluacionInput
import com.example.appsemestral.domain.model.NotaCriterio
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class EvaluacionRepositoryTest {
 private lateinit var db: WimDatabase
 private lateinit var repo: EvaluacionRepository
 private lateinit var api: EvaluacionApi
 @Before fun setUp()= runBlocking {
  val context=ApplicationProvider.getApplicationContext<Context>()
  db=Room.inMemoryDatabaseBuilder(context,WimDatabase::class.java).allowMainThreadQueries().build()
  api=mockk()
  db.withTransaction {
   db.candidataDao().insertar(CandidataEntity(nombre="Ana Pérez",correo="ana@example.com",telefono="+56 9 1234 5678",area="Tech",aniosExperiencia=3,resumen="Resumen profesional con longitud suficiente para pruebas.",linkedin="https://linkedin.com/in/ana",cvUri="content://cv",registradaPor="Ingrid",serverId=77,syncStatus="SYNCED"))
   db.criterioDao().insertarVarios(listOf(
    CriterioEntity(nombre="Experiencia técnica",descripcion="Técnica",peso=25,orden=1),CriterioEntity(nombre="Liderazgo",descripcion="Liderazgo",peso=25,orden=2),
    CriterioEntity(nombre="Impacto",descripcion="Impacto",peso=20,orden=3),CriterioEntity(nombre="Innovación",descripcion="Innovación",peso=15,orden=4),CriterioEntity(nombre="Proyección",descripcion="Proyección",peso=15,orden=5)
   ))
  }
  val history=HistorialRepository(db.historialDao())
  repo=EvaluacionRepository(db,db.candidataDao(),db.criterioDao(),db.evaluacionDao(),history,api)
 }
 @After fun tearDown(){db.close()}
 @Test fun creaEvaluacionYConservaUnicidad() {
  runBlocking {
   coEvery { api.crear(any()) } returns EvaluacionResponseDto(90,77,"eva1","Ingrid",75.0,"Sólida","Observación general suficientemente extensa para validar.","2026-11-30T10:00:00","",emptyList())
   val input=EvaluacionInput((1L..5L).map { NotaCriterio(it,4,"Observación válida") },"La candidata demuestra experiencia y capacidad de colaboración.")
   val result=repo.guardar(1,"eva1","Ingrid",input)
   assertEquals(75.0,result.total,0.01)
   assertEquals(90L,db.evaluacionDao().listarTodas().single().serverId)
   org.junit.Assert.assertThrows(EvaluacionDuplicadaException::class.java) { runBlocking { repo.guardar(1,"eva1","Ingrid",input) } }
   kotlin.Unit
  }
 }
 @Test fun errorDeConexionDejaLaEvaluacionPendienteYNoLaPresentaComoSincronizada() = runBlocking {
  coEvery { api.crear(any()) } throws IOException("sin conexión")
  val input=EvaluacionInput((1L..5L).map { NotaCriterio(it,4,"Observación válida") },"La candidata demuestra experiencia y capacidad de colaboración.")
  repo.guardar(1,"eva2","Ingrid",input)
  val estado=repo.estadoSincronizacion(1,"eva2")
  assertEquals(EstadoSincronizacionEvaluacion.PENDIENTE,estado)
  assertEquals("PENDING",db.evaluacionDao().listarTodas().single().syncStatus)
 }

}
