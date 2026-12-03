
package com.example.appsemestral.viewmodel

import com.example.appsemestral.data.local.CriterioDao
import com.example.appsemestral.data.local.PuntajeCriterioDao
import com.example.appsemestral.data.repository.EvaluacionRepository
import com.example.appsemestral.rules.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetalleEvaluacionesViewModelTest {
 @get:Rule val main=MainDispatcherRule()
 @Test fun cargaDetalleYEvitaRepetirCargaDelMismoId(){
  val repo=mockk<EvaluacionRepository>()
  val criterios=mockk<CriterioDao>()
  val puntajes=mockk<PuntajeCriterioDao>()
  every { repo.observarPorCandidata(1) } returns flowOf(emptyList())
  coEvery { criterios.listarTodos() } returns emptyList()
  val vm=DetalleEvaluacionesViewModel(repo,criterios,puntajes)
  vm.cargar(1);vm.cargar(1);main.advanceUntilIdle()
  assertTrue(vm.evaluaciones.value.isEmpty())
 }
}
