package com.example.appsemestral.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appsemestral.data.local.CandidataEntity
import com.example.appsemestral.data.repository.CandidataRepository
import com.example.appsemestral.data.repository.EvaluacionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class FilaRanking(val candidata: CandidataEntity, val promedio: Double, val cantidadEvaluaciones: Int, val categoria: String)
class ResultadosViewModel(candidatas: CandidataRepository, evaluaciones: EvaluacionRepository) : ViewModel() {
    private val _ranking = MutableStateFlow<List<FilaRanking>>(emptyList())
    val ranking: StateFlow<List<FilaRanking>> = _ranking
    private val _estadoServidor = MutableStateFlow("Ranking local")
    val estadoServidor: StateFlow<String> = _estadoServidor
    private val _rankingRemoto = MutableStateFlow<List<com.example.appsemestral.data.remote.dto.RankingResponseDto>>(emptyList())
    init {
        viewModelScope.launch {
            runCatching { evaluaciones.consultarRankingRemoto() }
                .onSuccess {
                    _rankingRemoto.value = it
                    _estadoServidor.value = if (it.isNotEmpty()) "Ranking sincronizado con ms-evaluaciones" else "Sin resultados remotos; se muestra el ranking local"
                }
                .onFailure { _estadoServidor.value = "Servidor no disponible; se muestra el ranking local" }
        }
        viewModelScope.launch {
            combine(candidatas.observarTodas(), evaluaciones.observarTodas(), _rankingRemoto) { lista, evaluacionesLista, rankingServidor ->
                val remotoPorCandidata = rankingServidor.associateBy { it.candidataId }
                lista.map { candidata ->
                    val remoto = candidata.serverId?.let(remotoPorCandidata::get)
                    val evaluacionesCandidata = evaluacionesLista.filter { it.candidataId == candidata.id }
                    val promedioLocal = evaluacionesCandidata.map { it.puntajeTotal }.average().takeIf { it.isFinite() } ?: 0.0
                    val categoriaLocal = evaluacionesCandidata.maxByOrNull { it.fecha }?.categoria ?: "Pendiente"
                    FilaRanking(
                        candidata = candidata,
                        promedio = remoto?.promedio ?: promedioLocal,
                        cantidadEvaluaciones = remoto?.cantidadEvaluaciones ?: evaluacionesCandidata.size,
                        categoria = remoto?.categoria ?: categoriaLocal
                    )
                }.sortedWith(compareByDescending<FilaRanking> { it.promedio }.thenBy { it.candidata.nombre })
            }.collect { _ranking.value = it }
        }
    }
}
