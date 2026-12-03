package com.example.appsemestral.data.repository

import com.example.appsemestral.data.local.HistorialDao
import com.example.appsemestral.data.local.RegistroHistorialEntity
import com.example.appsemestral.data.remote.evaluaciones.EvaluacionApi
import com.example.appsemestral.data.remote.dto.RegistroHistorialRequestDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow

class HistorialRepository(private val dao: HistorialDao, private val api: EvaluacionApi? = null) {
    fun observar(): Flow<List<RegistroHistorialEntity>> = dao.observarTodo()

    suspend fun registrar(usuario: String, accion: String, detalle: String) {
        dao.insertar(RegistroHistorialEntity(usuario = usuario.ifBlank { "Sistema" }, accion = accion, detalle = detalle, syncStatus = "PENDING"))
    }

    suspend fun refrescarDesdeServidor() {
        val servicio = api ?: return
        val remotos = servicio.historial()
        remotos.forEach { remoto ->
            if (dao.obtenerPorServerId(remoto.id) == null) {
                val fecha = runCatching { java.time.LocalDateTime.parse(remoto.fecha).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli() }.getOrDefault(System.currentTimeMillis())
                dao.guardarRemoto(RegistroHistorialEntity(usuario = remoto.usuario, accion = remoto.accion, detalle = remoto.detalle, fecha = fecha, serverId = remoto.id, syncStatus = "SYNCED"))
            }
        }
    }

    suspend fun sincronizarPendientes() {
        val servicio = api ?: return
        dao.listarPendientesSync().forEach { registro ->
            try {
                val respuesta = servicio.registrarHistorial(
                    RegistroHistorialRequestDto(registro.usuario, registro.accion, registro.detalle)
                )
                dao.actualizarSync(registro.id, respuesta.id, "SYNCED")
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                // Permanece pendiente para un nuevo intento al abrir la sección Historial.
            }
        }
    }
}
