
package com.example.appsemestral.viewmodel

import com.example.appsemestral.data.local.CandidataEntity
import com.example.appsemestral.data.repository.CandidataRepository
import com.example.appsemestral.domain.model.EstadoCandidata
import com.example.appsemestral.rules.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CandidatasViewModelTest {
 @get:Rule val main=MainDispatcherRule()
 private val repo=mockk<CandidataRepository>(relaxed=true)
 private val candidata=CandidataEntity(nombre="Ana Pérez",correo="ana@gmail.com",telefono="+56 9 1234 5678",area="Tecnología",aniosExperiencia=3,resumen="Resumen profesional suficientemente largo para la candidata.",linkedin="https://linkedin.com/in/ana",cvUri="content://cv",registradaPor="Ingrid")
 @Test fun observaCandidatasYResuelveEstado(){
  every { repo.observarTodas() } returns flowOf(listOf(candidata))
  coEvery { repo.refrescarDesdeServidor() } returns Unit
  coEvery { repo.sincronizarPendientes() } returns Unit
  val vm=CandidatasViewModel(repo)
  vm.resolver(1,EstadoCandidata.Seleccionada,"Ingrid")
  main.advanceUntilIdle()
  assertEquals(1,vm.candidatas.value.size)
  coVerify { repo.resolver(1,EstadoCandidata.Seleccionada,"Ingrid") }
 }
 @Test fun muestraErrorAlEliminar(){
  every { repo.observarTodas() } returns flowOf(emptyList())
  coEvery { repo.eliminar(99) } throws IllegalArgumentException("No existe")
  val vm=CandidatasViewModel(repo)
  vm.eliminar(99);main.advanceUntilIdle()
  assertTrue(vm.mensaje.value.contains("No existe"))
 }
}
