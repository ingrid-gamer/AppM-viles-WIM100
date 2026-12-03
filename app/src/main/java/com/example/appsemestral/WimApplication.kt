package com.example.appsemestral

import android.app.Application
import com.example.appsemestral.data.local.DatosSemilla
import com.example.appsemestral.di.AppContainer
import com.example.appsemestral.nativo.NotificacionHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class WimApplication : Application() {
    lateinit var container: AppContainer
        private set
    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificacionHelper.crearCanal(this)
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching { DatosSemilla.cargarSiNecesario(this@WimApplication, container.database) }
            // Cada operación remota es independiente: una API caída no debe impedir
            // que las demás sincronizaciones se intenten ni afectar el arranque local.
            runCatching { container.candidataRepository.refrescarDesdeServidor() }
            runCatching { container.candidataRepository.sincronizarPendientes() }
            runCatching { container.evaluacionRepository.refrescarTodasDesdeServidor() }
            runCatching { container.evaluacionRepository.sincronizarPendientes() }
            runCatching { container.historialRepository.refrescarDesdeServidor() }
            runCatching { container.historialRepository.sincronizarPendientes() }
        }
    }
}
