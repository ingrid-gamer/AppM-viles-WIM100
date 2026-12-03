
package com.example.appsemestral.viewmodel

import com.example.appsemestral.data.local.CandidataEntity
import com.example.appsemestral.data.local.EvaluacionEntity
import com.example.appsemestral.data.repository.CandidataRepository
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
class ResultadosViewModelTest {
 @get:Rule val main=MainDispatcherRule()
 @Test fun calculaRankingLocalOrdenado(){
  val cRepo=mockk<CandidataRepository>()
  val eRepo=mockk<EvaluacionRepository>()
  val c=CandidataEntity(id=1,nombre="Ana Pérez",correo="ana@gmail.com",telefono="+56 9 1234 5678",area="Tech",aniosExperiencia=3,resumen="Resumen profesional válido de al menos treinta caracteres.",linkedin="https://linkedin.com/in/ana",cvUri="content://cv",registradaPor="Ingrid")
  val e=EvaluacionEntity(id=2,candidataId=1,evaluadoraClave="eva1",evaluadoraNombre="Evaluadora",puntajeTotal=82.0,categoria="Sólida",observacionGeneral="Buen desempeño demostrado en los cinco criterios.")
  every { cRepo.observarTodas() } returns flowOf(listOf(c))
  every { eRepo.observarTodas() } returns flowOf(listOf(e))
  coEvery { eRepo.consultarRankingRemoto() } returns emptyList()
  val vm=ResultadosViewModel(cRepo,eRepo);main.advanceUntilIdle()
  assertEquals(82.0,vm.ranking.value.single().promedio,0.01)
  assertEquals(1,vm.ranking.value.single().cantidadEvaluaciones)
 }
}
