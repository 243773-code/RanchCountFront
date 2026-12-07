package com.zeba.rancho.feature.gestion.presentation.perfil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zeba.rancho.core.model.ProfileResponse
import com.zeba.rancho.core.model.Resource
import com.zeba.rancho.core.model.Rol
import com.zeba.rancho.core.model.UserSession
import com.zeba.rancho.core.repository.AuthRepository
import com.zeba.rancho.core.ui.components.ErrorState
import com.zeba.rancho.core.ui.components.KeyValueRow
import com.zeba.rancho.core.ui.components.RanchoCard
import com.zeba.rancho.core.ui.components.RanchoOutlinedButton
import com.zeba.rancho.core.ui.components.UserAvatar
import com.zeba.rancho.core.ui.theme.RanchGreen
import com.zeba.rancho.core.ui.theme.RanchRed
import com.zeba.rancho.core.ui.theme.RanchoTheme
import com.zeba.rancho.core.util.Formatters
import com.zeba.rancho.feature.gestion.data.UsuarioResponse
import com.zeba.rancho.feature.gestion.presentation.GestionViewModel
import com.zeba.rancho.feature.gestion.presentation.usuarios.CambiarPasswordSheet
import com.zeba.rancho.feature.gestion.presentation.usuarios.EditarUsuarioSheet
import kotlinx.coroutines.launch

/**
 * Pantalla "Mi cuenta" conectada directamente a GET /api/v1/auth/me
 * y, para el propietario, a PUT /api/v1/usuarios/{id} y PATCH /api/v1/usuarios/{id}/password.
 */
@Composable
fun MiCuentaScreen(
    session: UserSession,
    authRepository: AuthRepository,
    gestionViewModel: GestionViewModel?,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var profileState by remember { mutableStateOf<Resource<ProfileResponse>>(Resource.Loading) }
    var showEditarSheet by remember { mutableStateOf(false) }
    var showPasswordSheet by remember { mutableStateOf(false) }

    fun reload() {
        scope.launch {
            profileState = Resource.Loading
            profileState = authRepository.fetchProfile()
        }
    }

    LaunchedEffect(session.usuarioId) {
        reload()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                when (val state = profileState) {
                    is Resource.Loading -> {
                        RanchoCard(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier.fillMaxWidth().height(120.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is Resource.Error -> {
                        ErrorState(message = state.message, onRetry = { reload() })
                    }
                    is Resource.Success -> {
                        val p = state.data
                        RanchoCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    UserAvatar(name = p.nombreCompleto, size = 56.dp)
                                    Spacer(Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = p.nombreCompleto,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "@${p.username} • ${p.rol.displayName}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(onClick = { reload() }) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Actualizar perfil")
                                }
                            }

                            Spacer(Modifier.height(16.dp))
                            HorizontalDivider(color = RanchoTheme.extras.outlineSoft)
                            Spacer(Modifier.height(14.dp))

                            KeyValueRow(label = "ID de usuario", value = "#${p.id}")
                            Spacer(Modifier.height(8.dp))
                            KeyValueRow(
                                label = "Estado de cuenta",
                                value = if (p.activo) "Activa" else "Inactiva",
                                valueColor = if (p.activo) RanchGreen else RanchRed
                            )
                            Spacer(Modifier.height(8.dp))
                            KeyValueRow(
                                label = "Teléfono WhatsApp",
                                value = p.telefonoWhatsapp ?: "No registrado"
                            )
                            Spacer(Modifier.height(8.dp))
                            KeyValueRow(
                                label = "Miembro desde",
                                value = Formatters.shortDate(p.creadoAt)
                            )
                        }
                    }
                }
            }

            if (session.rol == Rol.ROLE_OWNER && gestionViewModel != null) {
                val p = (profileState as? Resource.Success)?.data
                if (p != null) {
                    item {
                        RanchoOutlinedButton(
                            text = "Editar mis datos",
                            onClick = { showEditarSheet = true },
                            icon = Icons.Default.Edit
                        )
                    }
                    item {
                        RanchoOutlinedButton(
                            text = "Cambiar mi contraseña",
                            onClick = { showPasswordSheet = true },
                            icon = Icons.Default.Key
                        )
                    }
                }
            }

            item {
                RanchoOutlinedButton(
                    text = "Cerrar sesión",
                    onClick = onLogout,
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    color = RanchRed
                )
            }
        }
    }

    val loaded = (profileState as? Resource.Success)?.data
    if (showEditarSheet && loaded != null && gestionViewModel != null) {
        EditarUsuarioSheet(
            usuario = UsuarioResponse(
                id = loaded.id,
                nombreCompleto = loaded.nombreCompleto,
                username = loaded.username,
                telefonoWhatsapp = loaded.telefonoWhatsapp,
                rol = loaded.rol,
                activo = loaded.activo,
                creadoAt = loaded.creadoAt
            ),
            onDismiss = { showEditarSheet = false },
            onSubmit = { req ->
                gestionViewModel.actualizarUsuario(loaded.id, req) {
                    showEditarSheet = false
                    reload()
                }
            }
        )
    }

    if (showPasswordSheet && loaded != null && gestionViewModel != null) {
        CambiarPasswordSheet(
            username = loaded.username,
            onDismiss = { showPasswordSheet = false },
            onSubmit = { req ->
                gestionViewModel.cambiarPassword(loaded.id, req) {
                    showPasswordSheet = false
                }
            }
        )
    }
}
