package com.zeba.rancho.feature.gestion.presentation.alertas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.zeba.rancho.core.model.Resource
import com.zeba.rancho.core.ui.components.ErrorState
import com.zeba.rancho.core.ui.components.FilterChipRow
import com.zeba.rancho.core.ui.components.RanchEmptyState
import com.zeba.rancho.core.ui.components.SectionTitle
import com.zeba.rancho.feature.gestion.presentation.GestionViewModel
import com.zeba.rancho.feature.operaciones.data.BovinoResponse
import com.zeba.rancho.feature.operaciones.presentation.OperacionesViewModel
import com.zeba.rancho.feature.operaciones.presentation.bovinos.BovinoDetailSheet
import com.zeba.rancho.feature.operaciones.presentation.bovinos.BovinoPartoCardItem
import com.zeba.rancho.feature.operaciones.presentation.bovinos.ReportarPartoSheet

@Composable
fun AlertasTelegramScreen(
    gestionViewModel: GestionViewModel?,
    operacionesViewModel: OperacionesViewModel,
    isOwner: Boolean,
    modifier: Modifier = Modifier
) {
    val alertaState = gestionViewModel?.alertaState?.collectAsState()?.value
    val proximosPartosState by operacionesViewModel.proximosPartosState.collectAsState()
    val diasVentana by operacionesViewModel.proximosPartosDias.collectAsState()

    var bovinoSeleccionado by remember { mutableStateOf<BovinoResponse?>(null) }
    var bovinoParaParto by remember { mutableStateOf<BovinoResponse?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isOwner && gestionViewModel != null) {
                item {
                    SectionTitle(title = "Alertas Automáticas Telegram")
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "El servidor revisa diariamente a las 07:00 AM los partos <= 7 días. Aquí puedes ejecutar una verificación manual.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    TelegramAlertasCard(
                        alertaState = alertaState,
                        onVerificar = { forzar -> gestionViewModel.verificarPartosTelegram(forzar) }
                    )
                }
            }

            item {
                SectionTitle(title = "Próximos Partos en Ventana")
                Spacer(Modifier.height(8.dp))
                FilterChipRow(
                    items = listOf(7, 14, 30),
                    selectedItem = diasVentana,
                    onSelect = { operacionesViewModel.setProximosPartosDias(it ?: 7) },
                    label = { "$it días" },
                    allLabel = null
                )
            }

            when (val state = proximosPartosState) {
                is Resource.Loading -> {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(100.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is Resource.Error -> {
                    item {
                        ErrorState(
                            message = state.message,
                            onRetry = { operacionesViewModel.cargarProximosPartos() }
                        )
                    }
                }
                is Resource.Success -> {
                    if (state.data.isEmpty()) {
                        item {
                            RanchEmptyState(
                                icon = Icons.Default.NotificationsNone,
                                title = "Sin alertas de parto pendientes",
                                subtitle = "No hay vacas cargadas con parto programado en los próximos $diasVentana días."
                            )
                        }
                    } else {
                        items(state.data, key = { it.id }) { bovino ->
                            BovinoPartoCardItem(
                                bovino = bovino,
                                onClick = { bovinoSeleccionado = bovino },
                                onReportarParto = { bovinoParaParto = bovino }
                            )
                        }
                    }
                }
            }
        }
    }

    bovinoSeleccionado?.let { b ->
        BovinoDetailSheet(
            bovino = b,
            isOwner = isOwner,
            onDismiss = { bovinoSeleccionado = null },
            onRegistrarMonta = {},
            onReportarParto = {
                bovinoSeleccionado = null
                bovinoParaParto = b
            },
            onEditar = {},
            onEliminar = {
                operacionesViewModel.eliminarBovino(b.id) { bovinoSeleccionado = null }
            }
        )
    }

    bovinoParaParto?.let { b ->
        ReportarPartoSheet(
            areteCodigo = b.areteCodigo,
            fechaMontaMadre = b.fechaMonta,
            onDismiss = { bovinoParaParto = null },
            onConfirm = { req ->
                operacionesViewModel.registrarParto(b.id, req) { bovinoParaParto = null }
            }
        )
    }
}
