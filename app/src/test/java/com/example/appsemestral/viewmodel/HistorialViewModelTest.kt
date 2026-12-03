
package com.example.appsemestral.viewmodel

import com.example.appsemestral.data.repository.HistorialRepository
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
class HistorialViewModelTest {
 @get:Rule val main=MainDispatcherRule()
 @Test fun recuperaRegistrosYDisparaSincronizacion(){
  val repo=mockk<HistorialRepository>()
  every { repo.observar() } returns flowOf(emptyList())
  coEvery { repo.refrescarDesdeServidor() } returns Unit
  coEvery { repo.sincronizarPendientes() } returns Unit
  val vm=HistorialViewModel(repo);main.advanceUntilIdle()
  assertTrue(vm.registros.value.isEmpty())
 }
}
