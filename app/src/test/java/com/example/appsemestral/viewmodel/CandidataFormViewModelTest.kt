
package com.example.appsemestral.viewmodel

import android.content.Context
import com.example.appsemestral.data.repository.CandidataRepository
import com.example.appsemestral.rules.MainDispatcherRule
import io.mockk.mockk
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class CandidataFormViewModelTest {
 @get:Rule val main=MainDispatcherRule()
 @Test fun actualizaCamposYBloqueaFormularioInvalido(){
  val vm=CandidataFormViewModel(mockk<Context>(relaxed=true),mockk<CandidataRepository>(relaxed=true))
  vm.cambiarNombre("Ana")
  vm.cambiarCorreo("correo-invalido")
  assertEquals("Ana",vm.estado.value.nombre.valor)
  assertNotNull(vm.estado.value.correo.error)
  vm.guardar("Ingrid")
  assertFalse(vm.guardado.value)
  assertTrue(vm.mensaje.value.isNotBlank())
 }
}
