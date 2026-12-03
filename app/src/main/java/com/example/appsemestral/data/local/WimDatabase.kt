package com.example.appsemestral.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [CandidataEntity::class, CriterioEntity::class, EvaluacionEntity::class, PuntajeCriterioEntity::class, RegistroHistorialEntity::class], version = 3, exportSchema = true)
@TypeConverters(WimConverters::class)
abstract class WimDatabase : RoomDatabase() {
    abstract fun candidataDao(): CandidataDao
    abstract fun criterioDao(): CriterioDao
    abstract fun evaluacionDao(): EvaluacionDao
    abstract fun puntajeCriterioDao(): PuntajeCriterioDao
    abstract fun historialDao(): HistorialDao
    companion object {
        /** v1 → v2: agrega el último editor de cada evaluación sin perder los registros existentes. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE evaluaciones ADD COLUMN ultimoEditorNombre TEXT NOT NULL DEFAULT ''")
            }
        }

        /** v2 → v3: agrega identificadores remotos y estado de sincronización sin eliminar datos locales. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE candidatas ADD COLUMN serverId INTEGER")
                db.execSQL("ALTER TABLE candidatas ADD COLUMN syncStatus TEXT NOT NULL DEFAULT 'LOCAL'")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_candidatas_serverId ON candidatas(serverId)")
                db.execSQL("ALTER TABLE evaluaciones ADD COLUMN serverId INTEGER")
                db.execSQL("ALTER TABLE evaluaciones ADD COLUMN syncStatus TEXT NOT NULL DEFAULT 'LOCAL'")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_evaluaciones_serverId ON evaluaciones(serverId)")
                db.execSQL("ALTER TABLE registro_historial ADD COLUMN serverId INTEGER")
                db.execSQL("ALTER TABLE registro_historial ADD COLUMN syncStatus TEXT NOT NULL DEFAULT 'LOCAL'")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_registro_historial_serverId ON registro_historial(serverId)")
            }
        }

        @Volatile private var INSTANCE: WimDatabase? = null
        fun obtener(context: Context): WimDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, WimDatabase::class.java, "wim100.db")
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .build().also { INSTANCE = it }
        }
    }
}
