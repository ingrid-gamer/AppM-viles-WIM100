
package com.example.appsemestral.viewmodel

import android.content.Context
import com.example.appsemestral.data.local.CriterioEntity
import com.example.appsemestral.data.repository.EvaluacionRepository
import com.example.appsemestral.data.repository.EstadoSincronizacionEvaluacion
import com.example.appsemestral.domain.model.ResultadoPuntaje
import com.example.appsemestral.nativo.NotificacionHelper
import com.example.appsemestral.rules.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.Runs
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EvaluacionViewModelTest {
 @get:Rule val main=MainDispatcherRule()
 @Test fun iniciaCargaCriteriosYValidaAntesDeGuardar(){
  val repo=mockk<EvaluacionRepository>(relaxed=true)
  coEvery { repo.criterios() } returns emptyList()
  coEvery { repo.cargarExistente(any(),any()) } returns null
  val vm=EvaluacionViewModel(repo,mockk<Context>(relaxed=true))
  vm.iniciar(10,"eva1","Evaluadora")
  main.advanceUntilIdle()
  vm.guardar()
  assertTrue(vm.intentosInvalidos.value > 0)
  assertFalse(vm.guardado.value)
 }
 @Test fun muestraQueLaEvaluacionQuedoPendienteCuandoNoHayServidorDisponible() {
  val repo=mockk<EvaluacionRepository>(relaxed=true)
  val criterios=listOf(
   CriterioEntity(id=1,nombre="Experiencia técnica",descripcion="Técnica",peso=25,orden=1),
   CriterioEntity(id=2,nombre="Liderazgo",descripcion="Liderazgo",peso=25,orden=2),
   CriterioEntity(id=3,nombre="Impacto",descripcion="Impacto",peso=20,orden=3),
   CriterioEntity(id=4,nombre="Innovación",descripcion="Innovación",peso=15,orden=4),
   CriterioEntity(id=5,nombre="Proyección",descripcion="Proyección",peso=15,orden=5)
  )
  coEvery { repo.criterios() } returns criterios
  coEvery { repo.cargarExistente(any(),any()) } returns null
  coEvery { repo.guardar(any(),any(),any(),any()) } returns ResultadoPuntaje(100.0,"Sobresaliente")
  coEvery { repo.estadoSincronizacion(any(),any()) } returns EstadoSincronizacionEvaluacion.PENDIENTE
  mockkObject(NotificacionHelper)
  every { NotificacionHelper.mostrarEvaluacion(any(), any()) } just Runs

  try {
   val vm=EvaluacionViewModel(repo,mockk<Context>(relaxed=true))
   vm.iniciar(10,"eva1","Evaluadora")
   main.advanceUntilIdle()
   criterios.forEach { vm.cambiarPuntaje(it.id,5) }
   vm.cambiarObservacionGeneral("La candidata demuestra un desempeño sobresaliente y consistente.")
   vm.guardar()
   main.advanceUntilIdle()

   assertTrue(vm.guardado.value)
   assertTrue(vm.mensaje.value.contains("sincronización pendiente", ignoreCase=true))
   assertFalse(vm.mensaje.value.contains("Sincronizada con el servidor", ignoreCase=true))
  } finally {
   unmockkObject(NotificacionHelper)
  }
 }

}
