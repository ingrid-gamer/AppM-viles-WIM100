package com.example.appsemestral.data.repository

import android.database.sqlite.SQLiteConstraintException
import androidx.room.withTransaction
import com.example.appsemestral.data.local.CandidataDao
import com.example.appsemestral.data.local.CandidataEntity
import com.example.appsemestral.data.local.WimDatabase
import com.example.appsemestral.data.remote.candidatas.CandidataApi
import com.example.appsemestral.data.remote.dto.EstadoCandidataRequestDto
import com.example.appsemestral.data.remote.mapper.toEntity
import com.example.appsemestral.data.remote.mapper.toRequestDto
import com.example.appsemestral.domain.model.EstadoCandidata
import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException
import java.util.Locale

/** Resultado de una operación local/remota de candidata. */
enum class EstadoSincronizacionCandidata {
    SINCRONIZADA,
    PENDIENTE
}

/** Error HTTP del microservicio o de sincronización. */
open class CandidataApiException(message: String) : IllegalStateException(message)

/** Se usa tanto para duplicados detectados en Room como para respuestas HTTP 409. */
class CorreoCandidataDuplicadoException(
    message: String = "Ya existe una candidata con ese correo."
) : CandidataApiException(message)

class CandidataRepository(
    private val db: WimDatabase,
    private val dao: CandidataDao,
    private val historial: HistorialRepository,
    private val api: CandidataApi? = null
) {
    fun observarTodas(): Flow<List<CandidataEntity>> = dao.observarTodas()
    fun observarPorId(id: Long): Flow<CandidataEntity?> = dao.observarPorId(id)
    suspend fun obtenerPorId(id: Long): CandidataEntity? = dao.obtenerPorId(id)

    /**
     * Guarda primero en Room para permitir trabajo sin conexión. Una caída de red deja
     * la candidata pendiente; un rechazo HTTP del backend revierte el alta local para
     * no dejar un correo bloqueado que MySQL nunca aceptó.
     */
    suspend fun registrar(candidata: CandidataEntity): EstadoSincronizacionCandidata {
        val correo = normalizarCorreo(candidata.correo)
        require(correo.isNotBlank() && candidata.nombre.isNotBlank()) { "Nombre y correo son obligatorios." }
        val id = try {
            db.withTransaction {
                if (dao.buscarPorCorreo(correo) != null) {
                    throw CorreoCandidataDuplicadoException()
                }
                dao.insertar(
                    candidata.copy(
                        correo = correo,
                        syncStatus = "PENDING"
                    )
                )
            }
        } catch (e: SQLiteConstraintException) {
            if (esRestriccionCorreoLocal(e)) throw CorreoCandidataDuplicadoException()
            throw e
        }

        val estado = try {
            sincronizarUna(id, propagarRechazoHttp = true)
        } catch (e: CandidataApiException) {
            db.withTransaction {
                dao.eliminarPorId(id)
                historial.registrar(
                    candidata.registradaPor,
                    "CANDIDATA_REGISTRO_RECHAZADO",
                    "El servidor rechazó el registro de ${candidata.nombre}: ${e.message}"
                )
            }
            historial.sincronizarPendientes()
            throw e
        }

        db.withTransaction {
            historial.registrar(
                candidata.registradaPor,
                if (estado == EstadoSincronizacionCandidata.SINCRONIZADA) "CANDIDATA_CREADA" else "CANDIDATA_CREADA_PENDIENTE",
                "Candidata #$id registrada: ${candidata.nombre}." +
                    if (estado == EstadoSincronizacionCandidata.PENDIENTE) " Pendiente de sincronización con el servidor." else ""
            )
        }
        historial.sincronizarPendientes()
        return estado
    }

    suspend fun resolver(id: Long, estado: EstadoCandidata, usuario: String): EstadoSincronizacionCandidata {
        require(estado == EstadoCandidata.Seleccionada || estado == EstadoCandidata.NoSeleccionada) { "Resolución no permitida." }
        val actualizada = db.withTransaction {
            val candidata = dao.obtenerPorId(id) ?: throw IllegalArgumentException("No se encontró la candidata.")
            candidata.copy(estado = estado, syncStatus = if (candidata.serverId != null) "PENDING" else candidata.syncStatus).also {
                dao.actualizar(it)
                historial.registrar(usuario, "RESOLUCION_FINAL", "${candidata.nombre}: ${estado.etiqueta}.")
            }
        }
        val servicio = api
        val resultado = if (servicio != null && actualizada.serverId != null) {
            try {
                val respuesta = servicio.cambiarEstado(actualizada.serverId, EstadoCandidataRequestDto(estado.name))
                dao.actualizar(actualizada.copy(serverId = respuesta.id, syncStatus = "SYNCED"))
                EstadoSincronizacionCandidata.SINCRONIZADA
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: IOException) {
                dao.actualizar(actualizada.copy(syncStatus = "PENDING"))
                EstadoSincronizacionCandidata.PENDIENTE
            } catch (error: HttpException) {
                dao.actualizar(actualizada.copy(syncStatus = "ERROR"))
                throw traducirErrorHttp(error)
            } catch (error: Exception) {
                dao.actualizar(actualizada.copy(syncStatus = "ERROR"))
                throw CandidataApiException(error.message ?: "No se pudo actualizar el estado en el servidor.")
            }
        } else {
            sincronizarUna(actualizada.id)
        }
        historial.sincronizarPendientes()
        return resultado
    }

    suspend fun refrescarDetalle(localId: Long) {
        val servicio = api ?: return
        val local = dao.obtenerPorId(localId) ?: return
        val remoteId = local.serverId ?: return
        val remoto = servicio.obtener(remoteId)
        if (local.syncStatus == "SYNCED") dao.actualizar(remoto.toEntity(localId = local.id, cvUri = local.cvUri))
    }

    /**
     * Conserva el correo propio al editar y bloquea el correo que pertenece a otra fila.
     * Si el backend rechaza la modificación, se restaura el registro local anterior.
     */
    suspend fun actualizarDatos(id: Long, modificada: CandidataEntity): EstadoSincronizacionCandidata {
        val original = dao.obtenerPorId(id) ?: throw IllegalArgumentException("No se encontró la candidata.")
        val correo = normalizarCorreo(modificada.correo)
        require(correo.isNotBlank() && modificada.nombre.isNotBlank()) { "Nombre y correo son obligatorios." }
        val guardada = modificada.copy(
            id = id,
            correo = correo,
            serverId = original.serverId,
            registradaPor = original.registradaPor,
            fechaRegistro = original.fechaRegistro,
            syncStatus = "PENDING"
        )

        try {
            db.withTransaction {
                if (dao.buscarPorCorreoExcluyendo(correo, id) != null) {
                    throw CorreoCandidataDuplicadoException("El correo ya pertenece a otra candidata.")
                }
                dao.actualizar(guardada)
            }
        } catch (e: SQLiteConstraintException) {
            if (esRestriccionCorreoLocal(e)) {
                throw CorreoCandidataDuplicadoException("El correo ya pertenece a otra candidata.")
            }
            throw e
        }

        val estado = try {
            sincronizarUna(id, propagarRechazoHttp = true)
        } catch (e: CandidataApiException) {
            db.withTransaction {
                dao.actualizar(original)
                historial.registrar(
                    original.registradaPor,
                    "CANDIDATA_MODIFICACION_RECHAZADA",
                    "El servidor rechazó la modificación de ${original.nombre}: ${e.message}"
                )
            }
            historial.sincronizarPendientes()
            throw e
        }

        db.withTransaction {
            historial.registrar(
                original.registradaPor,
                if (estado == EstadoSincronizacionCandidata.SINCRONIZADA) "CANDIDATA_MODIFICADA" else "CANDIDATA_MODIFICADA_PENDIENTE",
                "Datos de ${original.nombre} actualizados." +
                    if (estado == EstadoSincronizacionCandidata.PENDIENTE) " Pendiente de sincronización con el servidor." else ""
            )
        }
        historial.sincronizarPendientes()
        return estado
    }

    /** Para borrar primero se confirma el borrado remoto. Si la red falla, el registro local se conserva. */
    suspend fun eliminar(id: Long) {
        val candidata = dao.obtenerPorId(id) ?: throw IllegalArgumentException("No se encontró la candidata.")
        if (candidata.serverId != null && api != null) api.eliminar(candidata.serverId)
        db.withTransaction {
            dao.eliminarPorId(id)
            historial.registrar(candidata.registradaPor, "CANDIDATA_ELIMINADA", "Candidata ${candidata.nombre} eliminada.")
        }
        historial.sincronizarPendientes()
    }

    suspend fun refrescarDesdeServidor() {
        val servicio = api ?: return
        val remotas = servicio.listar()
        val enlazarYActualizar = mutableSetOf<Long>()
        remotas.forEach { remota ->
            val local = dao.obtenerPorServerId(remota.id) ?: dao.buscarPorCorreo(remota.correo)
            when {
                local == null -> dao.guardarRemota(remota.toEntity())
                local.serverId == null -> {
                    // Vincula registros anteriores de Room que ya existan en el servidor por correo.
                    dao.actualizar(local.copy(serverId = remota.id, syncStatus = if (local.syncStatus == "SYNCED") "SYNCED" else "PENDING"))
                    if (local.syncStatus != "SYNCED") enlazarYActualizar += local.id
                }
                local.syncStatus == "SYNCED" -> dao.actualizar(remota.toEntity(localId = local.id, cvUri = local.cvUri))
                // Si hay cambios locales pendientes, nunca se sustituyen por la copia remota.
            }
        }
        enlazarYActualizar.forEach { sincronizarUna(it) }
    }

    suspend fun sincronizarPendientes() {
        if (api == null) return
        dao.listarPendientesSync().forEach { local ->
            try {
                sincronizarUna(local.id)
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                // Un elemento con error no bloquea el reintento de las demás candidatas.
            }
        }
    }

    private suspend fun sincronizarUna(
        localId: Long,
        propagarRechazoHttp: Boolean = false
    ): EstadoSincronizacionCandidata {
        val servicio = api ?: return EstadoSincronizacionCandidata.PENDIENTE
        val local = dao.obtenerPorId(localId) ?: return EstadoSincronizacionCandidata.PENDIENTE
        return try {
            val remoto = if (local.serverId == null) servicio.crear(local.toRequestDto())
            else servicio.actualizar(local.serverId, local.toRequestDto())
            dao.actualizar(local.copy(serverId = remoto.id, syncStatus = "SYNCED"))
            EstadoSincronizacionCandidata.SINCRONIZADA
        } catch (cancelacion: CancellationException) {
            throw cancelacion
        } catch (e: HttpException) {
            dao.actualizar(local.copy(syncStatus = "ERROR"))
            if (propagarRechazoHttp) throw traducirErrorHttp(e)
            EstadoSincronizacionCandidata.PENDIENTE
        } catch (_: IOException) {
            // La operación local se conserva en cola; no se confunde una red caída con un rechazo.
            dao.actualizar(local.copy(syncStatus = "PENDING"))
            EstadoSincronizacionCandidata.PENDIENTE
        } catch (e: Exception) {
            dao.actualizar(local.copy(syncStatus = "ERROR"))
            if (propagarRechazoHttp) throw CandidataApiException(
                e.message?.takeIf { it.isNotBlank() } ?: "No se pudo sincronizar la candidata con el servidor."
            )
            EstadoSincronizacionCandidata.PENDIENTE
        }
    }

    private fun traducirErrorHttp(error: HttpException): CandidataApiException {
        val detalle = runCatching {
            val body = error.response()?.errorBody()?.string().orEmpty()
            JsonParser.parseString(body).asJsonObject.get("message")?.asString
        }.getOrNull()?.takeIf { it.isNotBlank() }
        val detalleIndicaCorreoDuplicado = detalle?.lowercase(Locale.ROOT)?.let {
            "correo" in it && ("existe" in it || "duplic" in it || "registrad" in it || "pertenece" in it)
        } == true
        if (error.code() == 409 && detalleIndicaCorreoDuplicado) {
            return CorreoCandidataDuplicadoException(detalle)
        }
        return CandidataApiException(
            detalle ?: "El servidor rechazó la operación (HTTP ${error.code()})."
        )
    }

    private fun esRestriccionCorreoLocal(error: SQLiteConstraintException): Boolean =
        error.message.orEmpty().lowercase(Locale.ROOT).let { detalle ->
            "candidatas.correo" in detalle || "index_candidatas_correo" in detalle
        }

    private fun normalizarCorreo(correo: String): String = correo.trim().lowercase(Locale.ROOT)
}
