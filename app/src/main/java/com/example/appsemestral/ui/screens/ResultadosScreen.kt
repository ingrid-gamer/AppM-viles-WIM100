package com.example.appsemestral.ui.screens

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appsemestral.di.AppContainer
import com.example.appsemestral.nativo.ShareHelper
import com.example.appsemestral.ui.components.EstadoChip
import com.example.appsemestral.viewmodel.ResultadosViewModel

@Composable
fun ResultadosScreen(container: AppContainer) {
    val vm: ResultadosViewModel = viewModel(factory = container.viewModelFactory)
    val ranking        by vm.ranking.collectAsStateWithLifecycle()
    val estadoServidor by vm.estadoServidor.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        // ── Encabezado ─────────────────────────────────────────────────────
        Spacer(Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Ranking WIM 100", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Promedio de evaluaciones registradas", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = {
                val texto = ranking.mapIndexed { i, fila ->
                    "${i + 1}. ${fila.candidata.nombre} · ${"%.2f".format(fila.promedio)} pts · ${fila.candidata.estado.etiqueta}"
                }.joinToString("\n").ifBlank { "Aún no hay resultados." }
                ShareHelper.compartirTexto(context, "Ranking WIM 100", "Ranking WIM 100\n$texto")
            }) { Text("Compartir") }
        }
        Spacer(Modifier.height(4.dp))
        Text(estadoServidor, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))

        if (ranking.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                itemsIndexed(ranking, key = { _, item -> item.candidata.id }) { index, fila ->
                    val progreso by animateFloatAsState(
                        targetValue = (fila.promedio / 100.0).toFloat().coerceIn(0f, 1f),
                        label = "barraRanking",
                    )
                    val valorColor = (fila.promedio / 100.0).toFloat().coerceIn(0f, 1f)
                    val colorBarra = if (valorColor <= 0.5f)
                        lerp(Color(0xFFE53935), Color(0xFFFBC02D), valorColor * 2f)
                    else lerp(Color(0xFFFBC02D), Color(0xFF4CAF50), (valorColor - 0.5f) * 2f)

                    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                ) {
                                    Text(
                                        "#${index + 1}",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(fila.candidata.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(fila.candidata.area, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text("${"%.1f".format(fila.promedio)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            LinearProgressIndicator(
                                progress = { progreso },
                                modifier = Modifier.fillMaxWidth().height(6.dp),
                                color = colorBarra,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            )
                            EstadoChip(fila.candidata.estado)
                        }
                    }
                }
            }
        }
    }
}
