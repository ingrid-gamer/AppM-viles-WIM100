package com.example.appsemestral.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appsemestral.data.remote.dto.FeriadoDto
import com.example.appsemestral.data.repository.FeriadosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Estado del próximo feriado calculado en el ViewModel. */
data class ProximoFeriado(
    val nombre: String,
    val fecha: String,       // "yyyy-MM-dd"
    val diasRestantes: Long,
)

class FeriadosViewModel(private val repository: FeriadosRepository) : ViewModel() {

    private val _feriados = MutableStateFlow<List<FeriadoDto>>(emptyList())
    val feriados: StateFlow<List<FeriadoDto>> = _feriados

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando

    private val _error = MutableStateFlow("")
    val error: StateFlow<String> = _error

    /** Próximo feriado >= hoy, con los días restantes calculados. Null mientras carga o hay error. */
    private val _proximoFeriado = MutableStateFlow<ProximoFeriado?>(null)
    val proximoFeriado: StateFlow<ProximoFeriado?> = _proximoFeriado

    fun cargar(year: Int = LocalDate.now().year) {
        if (_cargando.value) return
        viewModelScope.launch {
            _cargando.value = true
            _error.value = ""
            runCatching { repository.obtenerFeriadosChile(year) }
                .onSuccess { lista ->
                    _feriados.value = lista
                    calcularProximoFeriado(lista)
                }
                .onFailure { _error.value = it.message ?: "No se pudieron cargar los feriados." }
            _cargando.value = false
        }
    }

    private fun calcularProximoFeriado(lista: List<FeriadoDto>) {
        val hoy = LocalDate.now()
        val proximo = lista
            .mapNotNull { dto ->
                runCatching { LocalDate.parse(dto.date) }.getOrNull()
                    ?.let { fecha -> if (fecha >= hoy) dto to fecha else null }
            }
            .minByOrNull { (_, fecha) -> fecha }

        _proximoFeriado.value = proximo?.let { (dto, fecha) ->
            ProximoFeriado(
                nombre        = dto.name,
                fecha         = dto.date,
                diasRestantes = ChronoUnit.DAYS.between(hoy, fecha),
            )
        }
    }
}
