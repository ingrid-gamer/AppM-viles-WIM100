package com.example.appsemestral.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.appsemestral.R
import com.example.appsemestral.nativo.BiometricHelper
import com.example.appsemestral.nativo.NotificacionHelper
import com.example.appsemestral.nativo.ShareHelper
import com.example.appsemestral.viewmodel.FeriadosViewModel
import com.example.appsemestral.viewmodel.SesionActiva
import com.example.appsemestral.viewmodel.SesionViewModel

@Composable
fun PerfilScreen(
    sesion: SesionActiva,
    sesionViewModel: SesionViewModel,
    activity: FragmentActivity,
    feriadosViewModel: FeriadosViewModel,
) {
    val context = activity
    var aviso by remember { mutableStateOf("") }

    val feriados        by feriadosViewModel.feriados.collectAsStateWithLifecycle()
    val feriadosCargando by feriadosViewModel.cargando.collectAsStateWithLifecycle()
    val feriadosError   by feriadosViewModel.error.collectAsStateWithLifecycle()
    val proximoFeriado  by feriadosViewModel.proximoFeriado.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { feriadosViewModel.cargar() }

    val permisoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        aviso = if (concedido) "Permiso de notificaciones concedido."
                else "Notificaciones no autorizadas. Puedes cambiarlo en Ajustes."
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // ── Encabezado ──────────────────────────────────────────────────────
        Text("Perfil", style = MaterialTheme.typography.headlineMedium)

        // ── Tarjeta de sesión ────────────────────────────────────────────────
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(sesion.nombre, style = MaterialTheme.typography.titleLarge)
                Text("Rol activo: ${sesion.rol.etiqueta}", color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Clave de sesión: ${sesion.clave}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // ── Tarjeta de feriados ──────────────────────────────────────────────
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Feriados de Chile · API externa", style = MaterialTheme.typography.titleMedium)
                }

                when {
                    feriadosCargando -> CircularProgressIndicator(modifier = Modifier.size(24.dp).align(Alignment.CenterHorizontally), strokeWidth = 2.dp)
                    feriadosError.isNotBlank() -> {
                        Text(
                            "No fue posible consultar Nager.Date: $feriadosError",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        TextButton(onClick = { feriadosViewModel.cargar() }) { Text("Reintentar") }
                    }
                    feriados.isEmpty() -> Text("No hay feriados disponibles para el año actual.", style = MaterialTheme.typography.bodySmall)
                    else -> {
                        // ── Contador del próximo feriado ─────────────────────
                        AnimatedVisibility(visible = proximoFeriado != null, enter = fadeIn(), exit = fadeOut()) {
                            proximoFeriado?.let { pf ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Column(
                                        Modifier.padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(Icons.Default.Celebration, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        if (pf.diasRestantes == 0L) {
                                            Text(
                                                "¡Hoy es feriado!",
                                                style = MaterialTheme.typography.headlineSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                            Text(pf.nombre, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                        } else {
                                            Text(
                                                "Faltan",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            )
                                            Text(
                                                "${pf.diasRestantes} días",
                                                style = MaterialTheme.typography.headlineMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                            Text(
                                                "para: ${pf.nombre}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            )
                                            Text(
                                                pf.fecha,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // ── Lista de los siguientes feriados ─────────────────
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        feriados.take(5).forEach { item ->
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(item.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.width(8.dp))
                                Text(item.date, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }

        // ── Tarjeta de funcionalidades nativas ────────────────────────────────
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Funcionalidades nativas", style = MaterialTheme.typography.titleMedium)
                }
                Text("Biometría / bloqueo: ${if (BiometricHelper.puedeAutenticar(activity)) "Disponible" else "Sin configurar o no disponible"}")
                Text("Notificaciones: ${if (NotificacionHelper.permisoConcedido(context)) "Permitidas" else "Sin permiso"}")
                OutlinedButton(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= 33) permisoLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        else aviso = "En esta versión no se necesita permiso de notificaciones en tiempo de ejecución."
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Solicitar permiso de notificaciones") }
                OutlinedButton(
                    onClick = { ShareHelper.abrirAjustesAplicacion(context) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Abrir ajustes de la aplicación")
                }
                OutlinedButton(
                    onClick = { ShareHelper.compartirTexto(context, "Prueba WIM 100", "Prueba de compartir texto desde WIM 100 · ${sesion.nombre}") },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Probar compartir texto") }
                AnimatedVisibility(visible = aviso.isNotBlank()) {
                    Text(aviso, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }

        // ── Logo ──────────────────────────────────────────────────────────────
        Image(
            painter = painterResource(R.drawable.wim100_logo),
            contentDescription = "Logo WIM 100",
            modifier = Modifier.align(Alignment.CenterHorizontally).size(96.dp),
        )

        // ── Cerrar sesión ─────────────────────────────────────────────────────
        Button(
            onClick = { sesionViewModel.cerrarSesion() },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
        ) { Text("Cerrar sesión", fontWeight = FontWeight.SemiBold) }
    }
}
