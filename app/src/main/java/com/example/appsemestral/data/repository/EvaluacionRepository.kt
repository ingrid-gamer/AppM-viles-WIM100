package com.example.appsemestral.data.repository

import android.database.sqlite.SQLiteConstraintException
import androidx.room.withTransaction
import com.example.appsemestral.data.local.CandidataDao
import com.example.appsemestral.data.local.CriterioDao
import com.example.appsemestral.data.local.EvaluacionDao
import com.example.appsemestral.data.local.EvaluacionEntity
import com.example.appsemestral.data.local.PuntajeCriterioEntity
import com.example.appsemestral.data.local.WimDatabase
import com.example.appsemestral.data.remote.evaluaciones.EvaluacionApi
import com.example.appsemestral.data.remote.candidatas.CandidataApi
import com.example.appsemestral.data.remote.dto.EstadoCandidataRequestDto
import com.example.appsemestral.data.remote.dto.RankingResponseDto
import com.example.appsemestral.data.remote.mapper.toRequestDto
import com.example.appsemestral.domain.calculation.CalculadoraPuntaje
import com.example.appsemestral.domain.calculation.ComparadorEvaluacion
import com.example.appsemestral.domain.model.CriterioPuntuacion
import com.example.appsemestral.domain.model.EstadoCandidata
import com.example.appsemestral.domain.model.EvaluacionCargada
import com.example.appsemestral.domain.model.EvaluacionInput
import com.example.appsemestral.domain.model.NotaCriterio
import com.example.appsemestral.domain.model.ResultadoEdicion
import com.example.appsemestral.domain.model.ResultadoPuntaje
import com.example.appsemestral.domain.validation.EvaluacionValidator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException

/** Estado real de persistencia/sincronización de una evaluación en Room y el backend. */
enum class EstadoSincronizacionEvaluacion {
    SINCRONIZADA,
    PENDIENTE,
    ERROR
}

class EvaluacionRepository(
    private val db: WimDatabase,
    private val candidataDao: CandidataDao,
    private val criterioDao: CriterioDao,
    private val evaluacionDao: EvaluacionDao,
    private val historial: HistorialRepository,
    private val api: EvaluacionApi? = null,
    private val candidataApi: CandidataApi? = null
) {
    fun observarTodas(): Flow<List<EvaluacionEntity>> = evaluacionDao.observarTodas()
    fun observarPorCandidata(id: Long): Flow<List<EvaluacionEntity>> = evaluacionDao.observarPorCandidata(id)
    suspend fun criterios() = criterioDao.listarTodos()

    suspend fun estadoSincronizacion(candidataId: Long, evaluadoraClave: String): EstadoSincronizacionEvaluacion =
        when (evaluacionDao.buscarEvaluacion(candidataId, evaluadoraClave.trim().lowercase())?.syncStatus) {
            "SYNCED" -> EstadoSincronizacionEvaluacion.SINCRONIZADA
            "ERROR" -> EstadoSincronizacionEvaluacion.ERROR
            else -> EstadoSincronizacionEvaluacion.PENDIENTE
        }

    suspend fun marcarEnEvaluacion(candidataId: Long, evaluadoraNombre: String) {
        val cambio = db.withTransaction {
            val candidata = candidataDao.obtenerPorId(candidataId) ?: throw IllegalArgumentException("La candidata ya no existe.")
            require(candidata.estado != EstadoCandidata.Seleccionada && candidata.estado != EstadoCandidata.NoSeleccionada) {
                "La candidatura ya tiene una resolución final."
            }
            if (candidata.estado == EstadoCandidata.Postulada) {
                candidataDao.actualizar(candidata.copy(estado = EstadoCandidata.EnEvaluacion, syncStatus = if (candidata.serverId != null) "PENDING" else candidata.syncStatus))
                historial.registrar(evaluadoraNombre, "EVALUACION_INICIADA", "Se inició la evaluación de ${candidata.nombre}.")
                true
            } else false
        }
        if (cambio) sincronizarEstadoCandidata(candidataId, EstadoCandidata.EnEvaluacion)
        historial.sincronizarPendientes()
    }

    suspend fun guardar(candidataId: Long, evaluadoraClave: String, evaluadoraNombre: String, input: EvaluacionInput): ResultadoPuntaje {
        validar(input)
        val clave = evaluadoraClave.trim().lowercase()
        val resultado = try {
            db.withTransaction {
                if (evaluacionDao.buscarEvaluacion(candidataId, clave) != null) {
                    throw EvaluacionDuplicadaException("Esta evaluadora ya calificó a la candidata. El duplicado quedó registrado.")
                }
                val candidata = candidataDao.obtenerPorId(candidataId) ?: throw IllegalArgumentException("La candidata ya no existe.")
                require(candidata.estado != EstadoCandidata.Seleccionada && candidata.estado != EstadoCandidata.NoSeleccionada) {
                    "No se puede evaluar una candidatura con resolución final."
                }
                val criterios = criterioDao.listarTodos()
                val calculado = CalculadoraPuntaje.calcular(input.notas, criterios.map { CriterioPuntuacion(it.id, it.peso) })
                val id = evaluacionDao.insertar(EvaluacionEntity(
                    candidataId = candidataId, evaluadoraClave = clave, evaluadoraNombre = evaluadoraNombre,
                    puntajeTotal = calculado.total, categoria = calculado.categoria,
                    observacionGeneral = input.observacionGeneral.trim(), syncStatus = "PENDING"
                ))
                evaluacionDao.insertarPuntajes(input.notas.map {
                    PuntajeCriterioEntity(evaluacionId = id, criterioId = it.criterioId, puntaje = it.puntaje, observacion = it.observacion.trim())
                })
                candidataDao.actualizar(candidata.copy(estado = EstadoCandidata.Evaluada, syncStatus = if (candidata.serverId != null) "PENDING" else candidata.syncStatus))
                historial.registrar(evaluadoraNombre, "EVALUACION_GUARDADA", "Evaluación #$id guardada para ${candidata.nombre}: ${"%.2f".format(calculado.total)} puntos.")
                calculado
            }
        } catch (e: EvaluacionDuplicadaException) {
            historial.registrar(evaluadoraNombre, "INTENTO_DUPLICADO", "Se bloqueó una segunda evaluación para candidata #$candidataId.")
            throw e
        } catch (e: SQLiteConstraintException) {
            historial.registrar(evaluadoraNombre, "INTENTO_DUPLICADO", "La restricción única bloqueó una evaluación concurrente para candidata #$candidataId.")
            throw EvaluacionDuplicadaException("La base de datos bloqueó una evaluación duplicada.")
        }
        sincronizarUna(candidataId, clave)
        sincronizarEstadoCandidata(candidataId, EstadoCandidata.Evaluada)
        historial.sincronizarPendientes()
        return resultado
    }

    suspend fun cargarExistente(candidataId: Long, evaluadoraClave: String): EvaluacionCargada? {
        val evaluacion = evaluacionDao.buscarEvaluacion(candidataId, evaluadoraClave.trim().lowercase()) ?: return null
        val notas = evaluacionDao.listarPuntajes(evaluacion.id).map { NotaCriterio(it.criterioId, it.puntaje, it.observacion) }
        return EvaluacionCargada(evaluacion.observacionGeneral, notas, evaluacion.puntajeTotal, evaluacion.categoria, evaluacion.ultimoEditorNombre)
    }

    suspend fun actualizar(candidataId: Long, evaluadoraClave: String, editorNombre: String, input: EvaluacionInput): ResultadoEdicion {
        validar(input)
        val clave = evaluadoraClave.trim().lowercase()
        val salida = db.withTransaction {
            val existente = evaluacionDao.buscarEvaluacion(candidataId, clave)
                ?: throw IllegalArgumentException("No existe una evaluación previa que editar.")
            val candidata = candidataDao.obtenerPorId(candidataId) ?: throw IllegalArgumentException("La candidata ya no existe.")
            require(candidata.estado != EstadoCandidata.Seleccionada && candidata.estado != EstadoCandidata.NoSeleccionada) {
                "No se puede modificar una evaluación con resolución final."
            }
            val criterios = criterioDao.listarTodos()
            val resultado = CalculadoraPuntaje.calcular(input.notas, criterios.map { CriterioPuntuacion(it.id, it.peso) })
            val anterior = EvaluacionInput(
                notas = evaluacionDao.listarPuntajes(existente.id).map { NotaCriterio(it.criterioId, it.puntaje, it.observacion) },
                observacionGeneral = existente.observacionGeneral
            )
            val cambios = ComparadorEvaluacion.comparar(criterios.map { it.id to it.nombre }, anterior, input)
            val editor = editorNombre.trim()
            val resumen = ResultadoEdicion(resultado.total, resultado.categoria, existente.puntajeTotal, candidata.nombre, editor, cambios)
            if (cambios.isEmpty()) return@withTransaction resumen
            evaluacionDao.actualizar(existente.copy(
                puntajeTotal = resultado.total, categoria = resultado.categoria,
                observacionGeneral = input.observacionGeneral.trim(), ultimoEditorNombre = editor,
                syncStatus = if (existente.serverId != null) "PENDING" else "LOCAL"
            ))
            evaluacionDao.eliminarPuntajes(existente.id)
            evaluacionDao.insertarPuntajes(input.notas.map {
                PuntajeCriterioEntity(evaluacionId = existente.id, criterioId = it.criterioId, puntaje = it.puntaje, observacion = it.observacion.trim())
            })
            historial.registrar(editor, "EVALUACION_MODIFICADA", "Evaluación #${existente.id} de ${candidata.nombre} modificada por $editor. " +
                ComparadorEvaluacion.resumen(candidata.nombre, editor, cambios, existente.puntajeTotal, resultado.total, limiteTexto = 60)
                    .substringAfter("Cambios realizados:").trim().replace("\n", " | "))
            resumen
        }
        if (salida.huboCambios) sincronizarUna(candidataId, clave)
        historial.sincronizarPendientes()
        return salida
    }

    suspend fun refrescarPorCandidata(localCandidateId: Long) {
        val service = api ?: return
        val candidata = candidataDao.obtenerPorId(localCandidateId) ?: return
        val remoteCandidateId = candidata.serverId ?: return
        val remotas = service.listarPorCandidata(remoteCandidateId)
        remotas.forEach { remote ->
            val local = evaluacionDao.obtenerPorServerId(remote.id)
                ?: evaluacionDao.buscarEvaluacion(localCandidateId, remote.evaluadoraClave)
            db.withTransaction {
                val localId = local?.id ?: evaluacionDao.insertar(EvaluacionEntity(
                    candidataId = localCandidateId,
                    evaluadoraClave = remote.evaluadoraClave,
                    evaluadoraNombre = remote.evaluadoraNombre,
                    puntajeTotal = remote.puntajeTotal,
                    categoria = remote.categoria,
                    observacionGeneral = remote.observacionGeneral,
                    fecha = runCatching { java.time.LocalDateTime.parse(remote.fecha).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli() }.getOrDefault(System.currentTimeMillis()),
                    ultimoEditorNombre = remote.ultimoEditorNombre,
                    serverId = remote.id,
                    syncStatus = "SYNCED"
                ))
                if (local == null) {
                    val puntajes = remote.puntajes.map { PuntajeCriterioEntity(evaluacionId = localId, criterioId = it.criterioId, puntaje = it.puntaje, observacion = it.observacion) }
                    if (puntajes.isNotEmpty()) evaluacionDao.insertarPuntajes(puntajes)
                } else if (local.syncStatus == "SYNCED") {
                    evaluacionDao.actualizar(local.copy(
                        evaluadoraNombre = remote.evaluadoraNombre,
                        puntajeTotal = remote.puntajeTotal,
                        categoria = remote.categoria,
                        observacionGeneral = remote.observacionGeneral,
                        ultimoEditorNombre = remote.ultimoEditorNombre,
                        serverId = remote.id,
                        syncStatus = "SYNCED"
                    ))
                    evaluacionDao.eliminarPuntajes(localId)
                    val puntajes = remote.puntajes.map { PuntajeCriterioEntity(evaluacionId = localId, criterioId = it.criterioId, puntaje = it.puntaje, observacion = it.observacion) }
                    if (puntajes.isNotEmpty()) evaluacionDao.insertarPuntajes(puntajes)
                } else if (local.serverId == null) {
                    // Ya existía una evaluación remota con la misma evaluadora: enlazar y hacer PUT
                    // con la versión local evita un POST duplicado al recuperar la conectividad.
                    evaluacionDao.actualizar(local.copy(serverId = remote.id, syncStatus = "PENDING"))
                }
            }
            if (local != null && local.syncStatus != "SYNCED" && local.serverId == null) {
                sincronizarUna(localCandidateId, remote.evaluadoraClave)
            }
        }
    }

    suspend fun refrescarTodasDesdeServidor() {
        candidataDao.listarTodasOnce().forEach { candidata ->
            if (candidata.serverId != null) {
                try {
                    refrescarPorCandidata(candidata.id)
                } catch (cancelacion: CancellationException) {
                    throw cancelacion
                } catch (_: Exception) {
                    // Un fallo individual no bloquea las demás candidatas.
                }
            }
        }
    }

    suspend fun consultarRankingRemoto(): List<RankingResponseDto> = api?.ranking() ?: emptyList()

    suspend fun sincronizarPendientes() {
        if (api == null) return
        evaluacionDao.listarPendientesSync().forEach { sincronizarUna(it.candidataId, it.evaluadoraClave) }
    }


    private suspend fun sincronizarEstadoCandidata(localId: Long, estado: EstadoCandidata) {
        val servicio = candidataApi ?: return
        val candidata = candidataDao.obtenerPorId(localId) ?: return
        val remoteId = candidata.serverId ?: return // Se sincroniza al completar el alta remota.
        try {
            servicio.cambiarEstado(remoteId, EstadoCandidataRequestDto(estado.name))
            candidataDao.actualizar(candidata.copy(syncStatus = "SYNCED"))
        } catch (cancelacion: CancellationException) {
            throw cancelacion
        } catch (_: IOException) {
            candidataDao.actualizar(candidata.copy(syncStatus = "PENDING"))
        } catch (_: Exception) {
            // El estado queda visible como error; un reintento posterior enviará el cambio completo.
            candidataDao.actualizar(candidata.copy(syncStatus = "ERROR"))
        }
    }

    private fun validar(input: EvaluacionInput) {
        val errores = EvaluacionValidator.validar(input)
        require(errores.isEmpty()) { errores.values.firstOrNull() ?: "La evaluación contiene errores." }
    }

    private suspend fun sincronizarUna(candidataId: Long, clave: String) {
        val servicio = api ?: return
        val candidata = candidataDao.obtenerPorId(candidataId) ?: return
        val candidataServerId = candidata.serverId ?: return
        val evaluacion = evaluacionDao.buscarEvaluacion(candidataId, clave) ?: return
        val request = evaluacion.toRequestDto(candidataServerId, evaluacionDao.listarPuntajes(evaluacion.id))
        try {
            val respuesta = if (evaluacion.serverId == null) servicio.crear(request)
            else servicio.actualizar(evaluacion.serverId, request)
            evaluacionDao.actualizar(evaluacion.copy(serverId = respuesta.id, syncStatus = "SYNCED"))
        } catch (cancelacion: CancellationException) {
            throw cancelacion
        } catch (_: IOException) {
            // Una desconexión temporal conserva la operación en cola para reintentarla.
            evaluacionDao.actualizar(evaluacion.copy(syncStatus = "PENDING"))
        } catch (_: HttpException) {
            // El backend rechazó la solicitud; queda visible para revisión, no como sincronizada.
            evaluacionDao.actualizar(evaluacion.copy(syncStatus = "ERROR"))
        } catch (_: Exception) {
            evaluacionDao.actualizar(evaluacion.copy(syncStatus = "ERROR"))
        }
    }
}

class EvaluacionDuplicadaException(message: String) : IllegalStateException(message)
