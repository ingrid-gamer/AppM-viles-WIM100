
package com.example.appsemestral.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.appsemestral.data.local.WimDatabase
import com.example.appsemestral.data.remote.evaluaciones.EvaluacionApi
import com.example.appsemestral.data.remote.dto.RegistroHistorialResponseDto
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class HistorialRepositoryTest {
 private lateinit var db: WimDatabase
 private lateinit var repo: HistorialRepository
 private lateinit var api: EvaluacionApi
 @Before fun setUp(){val context=ApplicationProvider.getApplicationContext<Context>();db=Room.inMemoryDatabaseBuilder(context,WimDatabase::class.java).allowMainThreadQueries().build();api=mockk();repo=HistorialRepository(db.historialDao(),api)}
 @After fun tearDown(){db.close()}
 @Test fun registraEventoLocalYSincroniza()= runBlocking {
  coEvery { api.registrarHistorial(any()) } returns RegistroHistorialResponseDto(12,"Ingrid","LOGIN","Inicio de sesión","2026-11-30T10:00:00")
  repo.registrar("Ingrid","LOGIN","Inicio de sesión")
  repo.sincronizarPendientes()
  val saved=db.historialDao().listarPendientesSync()
  assertTrue(saved.isEmpty())
  val all=db.historialDao().observarTodo()
  assertNotNull(all)
 }
}
