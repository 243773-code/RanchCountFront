package com.zeba.rancho.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.zeba.rancho.core.ui.theme.RanchGreen
import com.zeba.rancho.core.ui.theme.RanchRed

enum class QuickActionType {
    REGISTRAR_HEMBRA,
    REGISTRAR_MACHO,
    REGISTRAR_BOVINO,
    REGISTRAR_MONTA,
    REPORTAR_PARTO,
    REGISTRAR_INGRESO,
    REGISTRAR_GASTO,
    NUEVO_LOTE,
    NUEVO_TRABAJADOR,
    ALERTAS_TELEGRAM,
    PROXIMOS_PARTOS,
    CONSULTAR_LOTES,
    ACTUALIZAR_CLIMA
}

private data class QuickActionItem(
    val type: QuickActionType,
    val title: String,
    val icon: ImageVector,
    val iconTint: Color,
    val badgeBg: Color
)

/**
 * Hub de acciones rápidas a pantalla completa verde rancho ("¿Qué quieres hacer hoy?"):
 * Fitts's Law: tarjetas grandes en cuadrícula 2xN con jerarquía clara y solo acciones reales del backend.
 */
@Composable
fun QuickActionsHubDialog(
    isOwner: Boolean,
    onDismiss: () -> Unit,
    onActionSelected: (QuickActionType) -> Unit
) {
    val actions = remember(isOwner) {
        if (isOwner) {
            listOf(
                QuickActionItem(QuickActionType.REGISTRAR_HEMBRA, "Registrar hembra", Icons.Default.Female, Color(0xFF9333EA), Color(0xFFF3E8FF)),
                QuickActionItem(QuickActionType.REGISTRAR_MACHO, "Registrar macho", Icons.Default.Male, Color(0xFF0284C7), Color(0xFFE0F2FE)),
                QuickActionItem(QuickActionType.REGISTRAR_MONTA, "Registrar monta", Icons.Default.CalendarToday, Color(0xFF0F766E), Color(0xFFCCFBF1)),
                QuickActionItem(QuickActionType.REPORTAR_PARTO, "Reportar parto", Icons.Default.Favorite, RanchRed, Color(0xFFFEE2E2)),
                QuickActionItem(QuickActionType.REGISTRAR_INGRESO, "Registrar ingreso", Icons.Default.ArrowUpward, Color(0xFF059669), Color(0xFFD1FAE5)),
                QuickActionItem(QuickActionType.REGISTRAR_GASTO, "Registrar gasto", Icons.Default.ArrowDownward, Color(0xFFDC2626), Color(0xFFFEE2E2)),
                QuickActionItem(QuickActionType.NUEVO_LOTE, "Nuevo lote", Icons.Default.Agriculture, Color(0xFFB45309), Color(0xFFFEF3C7)),
                QuickActionItem(QuickActionType.NUEVO_TRABAJADOR, "Nuevo trabajador", Icons.Default.PersonAdd, Color(0xFF4F46E5), Color(0xFFE0E7FF)),
                QuickActionItem(QuickActionType.ALERTAS_TELEGRAM, "Alertas Telegram", Icons.AutoMirrored.Filled.Send, Color(0xFF0284C7), Color(0xFFE0F2FE)),
                QuickActionItem(QuickActionType.ACTUALIZAR_CLIMA, "Actualizar clima GPS", Icons.Default.WbSunny, Color(0xFFEA580C), Color(0xFFFFEDD5))
            )
        } else {
            listOf(
                QuickActionItem(QuickActionType.REGISTRAR_HEMBRA, "Registrar hembra", Icons.Default.Female, Color(0xFF9333EA), Color(0xFFF3E8FF)),
                QuickActionItem(QuickActionType.REGISTRAR_MACHO, "Registrar macho", Icons.Default.Male, Color(0xFF0284C7), Color(0xFFE0F2FE)),
                QuickActionItem(QuickActionType.REGISTRAR_BOVINO, "Registrar bovino", Icons.Default.Pets, Color(0xFF1F632E), Color(0xFFDCFCE7)),
                QuickActionItem(QuickActionType.REGISTRAR_MONTA, "Registrar monta", Icons.Default.CalendarToday, Color(0xFF0F766E), Color(0xFFCCFBF1)),
                QuickActionItem(QuickActionType.REPORTAR_PARTO, "Reportar parto", Icons.Default.Favorite, RanchRed, Color(0xFFFEE2E2)),
                QuickActionItem(QuickActionType.PROXIMOS_PARTOS, "Próximos partos", Icons.Default.NotificationsActive, Color(0xFFD97706), Color(0xFFFEF3C7)),
                QuickActionItem(QuickActionType.CONSULTAR_LOTES, "Consultar lotes", Icons.Default.Agriculture, Color(0xFF2563EB), Color(0xFFDBEAFE)),
                QuickActionItem(QuickActionType.ACTUALIZAR_CLIMA, "Actualizar clima GPS", Icons.Default.WbSunny, Color(0xFFEA580C), Color(0xFFFFEDD5))
            )
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(RanchGreen)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "¿Qué quieres hacer hoy?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            Spacer(Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 152.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(actions, key = { it.type }) { item ->
                    Card(
                        onClick = { onActionSelected(item.type) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(144.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(item.badgeBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = item.iconTint,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF111A14),
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }
    }
}
