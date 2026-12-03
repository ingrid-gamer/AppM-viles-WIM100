package com.example.appsemestral.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appsemestral.data.local.CandidataEntity
import com.example.appsemestral.data.repository.CandidataRepository
import com.example.appsemestral.data.repository.EstadoSincronizacionCandidata
import com.example.appsemestral.domain.model.EstadoCandidata
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CandidatasViewModel(private val repository: CandidataRepository) : ViewModel() {
    private val _candidatas = MutableStateFlow<List<CandidataEntity>>(emptyList())
    val candidatas: StateFlow<List<CandidataEntity>> = _candidatas
    private val _mensaje = MutableStateFlow("")
    val mensaje: StateFlow<String> = _mensaje
    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando

    init {
        viewModelScope.launch {
            runCatching { repository.refrescarDesdeServidor() }
            repository.sincronizarPendientes()
        }
        viewModelScope.launch { repository.observarTodas().collect { _candidatas.value = it } }
    }

    fun resolver(id: Long, estado: EstadoCandidata, usuario: String) {
        viewModelScope.launch {
            _cargando.value = true
            runCatching { repository.resolver(id, estado, usuario) }
                .onSuccess { resultado ->
                    _mensaje.value = when (resultado) {
                        EstadoSincronizacionCandidata.SINCRONIZADA -> "Resolución guardada y sincronizada con el servidor."
                        EstadoSincronizacionCandidata.PENDIENTE -> "Resolución guardada en este dispositivo; sincronización pendiente."
                    }
                }
                .onFailure { _mensaje.value = it.message ?: "No se pudo actualizar el estado." }
            _cargando.value = false
        }
    }

    fun cargarDetalleRemoto(id: Long) {
        viewModelScope.launch {
            runCatching { repository.refrescarDetalle(id) }
                .onFailure { _mensaje.value = "Se muestra la copia local: ${it.message ?: "servidor no disponible"}" }
        }
    }

    fun eliminar(id: Long, alEliminar: () -> Unit = {}) {
        viewModelScope.launch {
            _cargando.value = true
            runCatching { repository.eliminar(id) }
                .onSuccess { _mensaje.value = "Candidata eliminada."; alEliminar() }
                .onFailure { _mensaje.value = it.message ?: "No se pudo eliminar la candidata del servidor." }
            _cargando.value = false
        }
    }

    fun limpiarMensaje() { _mensaje.value = "" }
}
