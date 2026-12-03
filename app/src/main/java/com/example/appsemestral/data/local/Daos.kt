package com.example.appsemestral.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao interface CandidataDao {
    @Query("SELECT * FROM candidatas ORDER BY fechaRegistro DESC") fun observarTodas(): Flow<List<CandidataEntity>>
    @Query("SELECT * FROM candidatas ORDER BY fechaRegistro DESC") suspend fun listarTodasOnce(): List<CandidataEntity>
    @Query("SELECT * FROM candidatas WHERE id = :id LIMIT 1") fun observarPorId(id: Long): Flow<CandidataEntity?>
    @Query("SELECT * FROM candidatas WHERE id = :id LIMIT 1") suspend fun obtenerPorId(id: Long): CandidataEntity?
    @Query("SELECT * FROM candidatas WHERE serverId = :serverId LIMIT 1") suspend fun obtenerPorServerId(serverId: Long): CandidataEntity?
    @Query("SELECT * FROM candidatas WHERE syncStatus != 'SYNCED'") suspend fun listarPendientesSync(): List<CandidataEntity>
    @Query("DELETE FROM candidatas WHERE id = :id") suspend fun eliminarPorId(id: Long)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun guardarRemota(candidata: CandidataEntity): Long
    @Query("SELECT * FROM candidatas WHERE lower(trim(correo)) = lower(trim(:correo)) LIMIT 1") suspend fun buscarPorCorreo(correo: String): CandidataEntity?
    @Query("SELECT * FROM candidatas WHERE lower(trim(correo)) = lower(trim(:correo)) AND id != :idExcluido LIMIT 1")
    suspend fun buscarPorCorreoExcluyendo(correo: String, idExcluido: Long): CandidataEntity?
    @Query("SELECT COUNT(*) FROM candidatas") suspend fun cantidad(): Int
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insertar(candidata: CandidataEntity): Long
    @Update suspend fun actualizar(candidata: CandidataEntity)
}
@Dao interface CriterioDao {
    @Query("SELECT * FROM criterios ORDER BY orden ASC") fun observarTodos(): Flow<List<CriterioEntity>>
    @Query("SELECT * FROM criterios ORDER BY orden ASC") suspend fun listarTodos(): List<CriterioEntity>
    @Query("SELECT COUNT(*) FROM criterios") suspend fun cantidad(): Int
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insertar(criterio: CriterioEntity): Long
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insertarVarios(criterios: List<CriterioEntity>): List<Long>
}
@Dao interface EvaluacionDao {
    @Query("SELECT * FROM evaluaciones ORDER BY puntajeTotal DESC, fecha ASC") fun observarTodas(): Flow<List<EvaluacionEntity>>
    @Query("SELECT * FROM evaluaciones ORDER BY puntajeTotal DESC, fecha ASC") suspend fun listarTodas(): List<EvaluacionEntity>
    @Query("SELECT * FROM evaluaciones WHERE candidataId = :candidataId ORDER BY fecha DESC") fun observarPorCandidata(candidataId: Long): Flow<List<EvaluacionEntity>>
    @Query("SELECT * FROM evaluaciones WHERE candidataId = :candidataId AND evaluadoraClave = :clave LIMIT 1") suspend fun buscarEvaluacion(candidataId: Long, clave: String): EvaluacionEntity?
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insertar(evaluacion: EvaluacionEntity): Long
    @Query("SELECT * FROM evaluaciones WHERE id = :id LIMIT 1") suspend fun obtenerPorId(id: Long): EvaluacionEntity?
    @Query("SELECT * FROM evaluaciones WHERE serverId = :serverId LIMIT 1") suspend fun obtenerPorServerId(serverId: Long): EvaluacionEntity?
    @Query("SELECT * FROM evaluaciones WHERE syncStatus != 'SYNCED'") suspend fun listarPendientesSync(): List<EvaluacionEntity>
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insertarPuntajes(puntajes: List<PuntajeCriterioEntity>)
    @Update suspend fun actualizar(evaluacion: EvaluacionEntity)
    @Query("SELECT * FROM puntajes_criterio WHERE evaluacionId = :evaluacionId ORDER BY id ASC") suspend fun listarPuntajes(evaluacionId: Long): List<PuntajeCriterioEntity>
    @Query("DELETE FROM puntajes_criterio WHERE evaluacionId = :evaluacionId") suspend fun eliminarPuntajes(evaluacionId: Long)
    @Query("DELETE FROM evaluaciones WHERE id = :id") suspend fun eliminarPorId(id: Long)
}
@Dao interface PuntajeCriterioDao {
    @Query("SELECT * FROM puntajes_criterio WHERE evaluacionId = :evaluacionId ORDER BY id ASC") fun observarPorEvaluacion(evaluacionId: Long): Flow<List<PuntajeCriterioEntity>>
    @Query("SELECT * FROM puntajes_criterio WHERE evaluacionId = :evaluacionId ORDER BY id ASC") suspend fun listarPorEvaluacion(evaluacionId: Long): List<PuntajeCriterioEntity>
}
@Dao interface HistorialDao {
    @Query("SELECT * FROM registro_historial ORDER BY fecha DESC") fun observarTodo(): Flow<List<RegistroHistorialEntity>>
    @Insert suspend fun insertar(registro: RegistroHistorialEntity): Long
    @Query("SELECT * FROM registro_historial WHERE syncStatus != 'SYNCED' ORDER BY fecha ASC") suspend fun listarPendientesSync(): List<RegistroHistorialEntity>
    @Query("UPDATE registro_historial SET serverId = :serverId, syncStatus = :syncStatus WHERE id = :id") suspend fun actualizarSync(id: Long, serverId: Long?, syncStatus: String)
    @Query("SELECT * FROM registro_historial WHERE serverId = :serverId LIMIT 1") suspend fun obtenerPorServerId(serverId: Long): RegistroHistorialEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun guardarRemoto(registro: RegistroHistorialEntity): Long
}
