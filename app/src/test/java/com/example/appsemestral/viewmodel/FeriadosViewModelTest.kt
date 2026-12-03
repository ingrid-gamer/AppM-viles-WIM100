
package com.example.appsemestral.viewmodel

import com.example.appsemestral.data.repository.FeriadosRepository
import com.example.appsemestral.rules.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FeriadosViewModelTest {
 @get:Rule val main=MainDispatcherRule()
 @Test fun capturaErrorDeApiExterna(){
  val repo=mockk<FeriadosRepository>()
  coEvery { repo.obtenerFeriadosChile(any()) } throws IllegalStateException("offline")
  val vm=FeriadosViewModel(repo);vm.cargar(2026);main.advanceUntilIdle()
  assertTrue(vm.error.value.contains("offline"))
  assertFalse(vm.cargando.value)
 }
}
