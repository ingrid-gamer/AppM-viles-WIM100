
package com.example.appsemestral.viewmodel

import com.example.appsemestral.data.repository.HistorialRepository
import com.example.appsemestral.domain.model.RolUsuario
import com.example.appsemestral.rules.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SesionViewModelTest {
 @get:Rule val main = MainDispatcherRule()
 private val history = mockk<HistorialRepository>(relaxed = true)
 @Test fun rechazaCamposVaciosYCuentaIntentos(){
  val vm=SesionViewModel(history)
  assertNull(vm.autenticarCredenciales("", "", RolUsuario.Evaluadora))
  assertEquals(1,vm.intentosFallidos.value)
  assertTrue(vm.mensaje.value.isNotBlank())
 }
 @Test fun preparaSesionYLaCierra(){
  val vm=SesionViewModel(history)
  val cuenta=vm.prepararCuentaBiometrica("Ingrid",RolUsuario.Evaluadora)!!
  vm.iniciarSesionAutorizada(cuenta)
  assertEquals("Ingrid",vm.sesion.value?.nombre)
  vm.cerrarSesion()
  main.advanceUntilIdle()
  assertNull(vm.sesion.value)
 }
}
