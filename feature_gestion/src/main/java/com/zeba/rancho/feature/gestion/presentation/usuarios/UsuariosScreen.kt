package com.zeba.rancho.feature.gestion.presentation.usuarios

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.zeba.rancho.core.model.Resource
import com.zeba.rancho.core.model.Rol
import com.zeba.rancho.core.ui.components.DropdownField
import com.zeba.rancho.core.ui.components.ErrorState
import com.zeba.rancho.core.ui.components.FormSheet
import com.zeba.rancho.core.ui.components.KeyValueRow
import com.zeba.rancho.core.ui.components.RanchEmptyState
import com.zeba.rancho.core.ui.components.RanchoButton
import com.zeba.rancho.core.ui.components.RanchoCard
import com.zeba.rancho.core.ui.components.RanchoOutlinedButton
import com.zeba.rancho.core.ui.components.RanchoTextField
import com.zeba.rancho.core.ui.components.UserAvatar
import com.zeba.rancho.core.ui.theme.RanchRed
import com.zeba.rancho.core.ui.theme.RanchoTheme
import com.zeba.rancho.core.util.Formatters
import com.zeba.rancho.core.util.Validators
import com.zeba.rancho.feature.gestion.data.CambiarPasswordRequest
import com.zeba.rancho.feature.gestion.data.UsuarioCreateRequest
import com.zeba.rancho.feature.gestion.data.UsuarioResponse
import com.zeba.rancho.feature.gestion.data.UsuarioUpdateRequest
import com.zeba.rancho.feature.gestion.presentation.GestionViewModel

@Composable
fun UsuariosScreen(
    viewModel: GestionViewModel,
    currentUsername: String = "",
    openCreateTrigger: Int = 0,
    modifier: Modifier = Modifier
) {
    val usuariosState by viewModel.usuariosState.collectAsState()
    val usuarioDetalle by viewModel.selectedUsuario.collectAsState()

    var buscarIdText by rememberSaveable { mutableStateOf("") }
    var showNuevoUsuarioSheet by rememberSaveable { mutableStateOf(false) }
    var usuarioParaEditar by remember { mutableStateOf<UsuarioResponse?>(null) }
    var usuarioParaPassword by remember { mutableStateOf<UsuarioResponse?>(null) }

    val parsedUserId = buscarIdText.trim().toLongOrNull()?.takeIf { it > 0L }

    LaunchedEffect(openCreateTrigger) {
        if (openCreateTrigger > 0) {
            showNuevoUsuarioSheet = true
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNuevoUsuarioSheet = true },
                containerColor = RanchRed,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo Colaborador")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RanchoTextField(
                    value = buscarIdText,
                    onValueChange = { input -> buscarIdText = input.filter { it.isDigit() } },
                    label = "Buscar trabajador por ID",
                    placeholder = "Ej. 1",
                    leadingIcon = Icons.Default.Numbers,
                    trailing = if (buscarIdText.isNotEmpty()) {
                        {
                            IconButton(onClick = { buscarIdText = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar ID")
                            }
                        }
                    } else null,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            parsedUserId?.let { viewModel.cargarUsuarioDetalle(it) }
                        }
                    ),
                    modifier = Modifier.weight(1f)
                )
                RanchoButton(
                    text = "Buscar",
                    onClick = {
                        parsedUserId?.let { viewModel.cargarUsuarioDetalle(it) }
                    },
                    enabled = parsedUserId != null,
                    icon = Icons.Default.Search,
                    height = 52.dp,
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .width(122.dp)
                )
            }

            when (val state = usuariosState) {
                is Resource.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is Resource.Error -> {
                    ErrorState(message = state.message, onRetry = { viewModel.cargarUsuarios() })
                }
                is Resource.Success -> {
                    if (state.data.isEmpty()) {
                        RanchEmptyState(
                            icon = Icons.Default.Person,
                            title = "Sin colaboradores registrados",
                            subtitle = "Da de alta a tus trabajadores u operadores de campo.",
                            actionLabel = "Registrar operador",
                            onAction = { showNuevoUsuarioSheet = true }
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(state.data, key = { it.id }) { u ->
                                UsuarioCardItem(
                                    usuario = u,
                                    isCurrentUser = currentUsername.isNotBlank() &&
                                        u.username.equals(currentUsername, ignoreCase = true),
                                    onClick = {
                                        viewModel.selectedUsuario.value = u
                                        viewModel.cargarUsuarioDetalle(u.id)
                                    },
                                    onToggleActivo = { nuevoEstado ->
                                        viewModel.toggleEstadoUsuario(u.id, nuevoEstado)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    usuarioDetalle?.let { u ->
        UsuarioDetailSheet(
            usuario = u,
            onDismiss = { viewModel.selectedUsuario.value = null },
            onEditar = {
                viewModel.selectedUsuario.value = null
                usuarioParaEditar = u
            },
            onCambiarPassword = {
                viewModel.selectedUsuario.value = null
                usuarioParaPassword = u
            }
        )
    }

    if (showNuevoUsuarioSheet) {
        NuevoUsuarioSheet(
            onDismiss = { showNuevoUsuarioSheet = false },
            onSubmit = { req ->
                viewModel.crearUsuario(req) { showNuevoUsuarioSheet = false }
            }
        )
    }

    usuarioParaEditar?.let { u ->
        EditarUsuarioSheet(
            usuario = u,
            onDismiss = { usuarioParaEditar = null },
            onSubmit = { req ->
                viewModel.actualizarUsuario(u.id, req) { usuarioParaEditar = null }
            }
        )
    }

    usuarioParaPassword?.let { u ->
        CambiarPasswordSheet(
            username = u.username,
            onDismiss = { usuarioParaPassword = null },
            onSubmit = { req ->
                viewModel.cambiarPassword(u.id, req) { usuarioParaPassword = null }
            }
        )
    }
}

@Composable
fun UsuarioCardItem(
    usuario: UsuarioResponse,
    isCurrentUser: Boolean = false,
    onClick: () -> Unit = {},
    onToggleActivo: (Boolean) -> Unit
) {
    RanchoCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                UserAvatar(name = usuario.nombreCompleto, size = 42.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = usuario.nombreCompleto,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "#${usuario.id} • @${usuario.username} • ${usuario.rol.displayName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!usuario.telefonoWhatsapp.isNullOrBlank()) {
                        Text(
                            text = "WhatsApp: ${usuario.telefonoWhatsapp}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Switch(
                    checked = usuario.activo,
                    enabled = !isCurrentUser,
                    onCheckedChange = onToggleActivo
                )
                Text(
                    text = when {
                        isCurrentUser -> "Tu cuenta"
                        usuario.activo -> "Activo"
                        else -> "Bloqueado"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (usuario.activo) Color(0xFF10B981) else MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun UsuarioDetailSheet(
    usuario: UsuarioResponse,
    onDismiss: () -> Unit,
    onEditar: () -> Unit,
    onCambiarPassword: () -> Unit
) {
    FormSheet(
        title = usuario.nombreCompleto,
        subtitle = "@${usuario.username} • ${usuario.rol.displayName}",
        onDismiss = onDismiss
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            RanchoCard(modifier = Modifier.fillMaxWidth()) {
                KeyValueRow(
                    label = "ID de trabajador",
                    value = "#${usuario.id}"
                )
                Spacer(Modifier.height(8.dp))
                KeyValueRow(
                    label = "Estado de acceso",
                    value = if (usuario.activo) "Activo" else "Bloqueado",
                    valueColor = if (usuario.activo) Color(0xFF10B981) else RanchRed
                )
                Spacer(Modifier.height(8.dp))
                KeyValueRow(
                    label = "WhatsApp",
                    value = usuario.telefonoWhatsapp ?: "No registrado"
                )
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = RanchoTheme.extras.outlineSoft)
                Spacer(Modifier.height(8.dp))
                KeyValueRow(label = "Alta en sistema", value = Formatters.shortDate(usuario.creadoAt))
            }

            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RanchoOutlinedButton(
                    text = "Editar datos",
                    onClick = onEditar,
                    icon = Icons.Default.Edit,
                    modifier = Modifier.weight(1f)
                )
                RanchoOutlinedButton(
                    text = "Contraseña",
                    onClick = onCambiarPassword,
                    icon = Icons.Default.Key,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun EditarUsuarioSheet(
    usuario: UsuarioResponse,
    onDismiss: () -> Unit,
    onSubmit: (UsuarioUpdateRequest) -> Unit
) {
    var nombreCompleto by rememberSaveable(usuario.id) { mutableStateOf(usuario.nombreCompleto) }
    var telefonoWhatsapp by rememberSaveable(usuario.id) { mutableStateOf(usuario.telefonoWhatsapp ?: "") }
    var attemptedSubmit by rememberSaveable(usuario.id) { mutableStateOf(false) }

    val nombreError = when {
        nombreCompleto.isBlank() -> if (attemptedSubmit) "El nombre completo es obligatorio" else null
        nombreCompleto.trim().length > 120 -> "Máximo 120 caracteres"
        else -> null
    }
    val phoneError = Validators.validatePhone(telefonoWhatsapp)
    val valid = nombreCompleto.isNotBlank() && nombreError == null && phoneError == null

    FormSheet(
        title = "Editar Colaborador",
        subtitle = "@${usuario.username}  •  * Campos obligatorios",
        onDismiss = onDismiss
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            RanchoTextField(
                value = nombreCompleto,
                onValueChange = { nombreCompleto = it },
                label = "Nombre Completo *",
                leadingIcon = Icons.Default.Person,
                error = nombreError
            )
            Spacer(Modifier.height(12.dp))
            RanchoTextField(
                value = telefonoWhatsapp,
                onValueChange = { telefonoWhatsapp = it },
                label = "Teléfono WhatsApp (Opcional)",
                placeholder = "+5213312345678",
                leadingIcon = Icons.Default.Phone,
                error = phoneError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )
            Spacer(Modifier.height(24.dp))
            RanchoButton(
                text = "Guardar Cambios",
                onClick = {
                    attemptedSubmit = true
                    if (!valid) return@RanchoButton
                    onSubmit(
                        UsuarioUpdateRequest(
                            nombreCompleto = nombreCompleto.trim(),
                            telefonoWhatsapp = telefonoWhatsapp.trim().ifBlank { null }
                        )
                    )
                }
            )
        }
    }
}

@Composable
fun CambiarPasswordSheet(
    username: String,
    onDismiss: () -> Unit,
    onSubmit: (CambiarPasswordRequest) -> Unit
) {
    var actual by rememberSaveable(username) { mutableStateOf("") }
    var nueva by rememberSaveable(username) { mutableStateOf("") }
    var confirmacion by rememberSaveable(username) { mutableStateOf("") }
    var attemptedSubmit by rememberSaveable(username) { mutableStateOf(false) }

    val actualError = if (actual.isBlank() && attemptedSubmit) "La contraseña actual es obligatoria" else null
    val nuevaError = if (attemptedSubmit || nueva.isNotEmpty()) Validators.validateNewPassword(nueva) else null
    val confirmError = when {
        confirmacion.isBlank() -> if (attemptedSubmit) "Confirma la nueva contraseña" else null
        confirmacion != nueva -> "Las contraseñas no coinciden"
        else -> null
    }
    val valid = actual.isNotBlank() && Validators.validateNewPassword(nueva) == null && confirmacion == nueva

    FormSheet(
        title = "Cambiar Contraseña",
        subtitle = "Cuenta: @$username  •  * Campos obligatorios",
        onDismiss = onDismiss
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            RanchoTextField(
                value = actual,
                onValueChange = { actual = it },
                label = "Contraseña Actual *",
                isPassword = true,
                leadingIcon = Icons.Default.Lock,
                error = actualError
            )
            Spacer(Modifier.height(12.dp))
            RanchoTextField(
                value = nueva,
                onValueChange = { nueva = it },
                label = "Nueva Contraseña (mínimo 8 caracteres) *",
                isPassword = true,
                leadingIcon = Icons.Default.Key,
                error = nuevaError
            )
            Spacer(Modifier.height(12.dp))
            RanchoTextField(
                value = confirmacion,
                onValueChange = { confirmacion = it },
                label = "Confirmar Nueva Contraseña *",
                isPassword = true,
                leadingIcon = Icons.Default.Key,
                error = confirmError
            )
            Spacer(Modifier.height(24.dp))
            RanchoButton(
                text = "Actualizar Contraseña",
                onClick = {
                    attemptedSubmit = true
                    if (!valid) return@RanchoButton
                    onSubmit(
                        CambiarPasswordRequest(
                            passwordActual = actual,
                            passwordNueva = nueva,
                            passwordConfirmacion = confirmacion
                        )
                    )
                }
            )
        }
    }
}

@Composable
fun NuevoUsuarioSheet(
    onDismiss: () -> Unit,
    onSubmit: (UsuarioCreateRequest) -> Unit
) {
    var nombreCompleto by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var telefonoWhatsapp by rememberSaveable { mutableStateOf("") }
    var rol by rememberSaveable { mutableStateOf(Rol.ROLE_OPERATOR) }
    var attemptedSubmit by rememberSaveable { mutableStateOf(false) }

    val nombreError = when {
        nombreCompleto.isBlank() -> if (attemptedSubmit) "El nombre completo es obligatorio" else null
        nombreCompleto.trim().length > 120 -> "Máximo 120 caracteres"
        else -> null
    }
    val usernameError = if (attemptedSubmit || username.isNotEmpty()) Validators.validateUsername(username) else null
    val passwordError = if (attemptedSubmit || password.isNotEmpty()) Validators.validateNewPassword(password) else null
    val phoneError = Validators.validatePhone(telefonoWhatsapp)

    val formValid = nombreCompleto.isNotBlank() && nombreError == null &&
        Validators.validateUsername(username) == null &&
        Validators.validateNewPassword(password) == null &&
        phoneError == null

    FormSheet(
        title = "Nuevo Colaborador",
        subtitle = "Crea credenciales para acceso móvil  •  * Campos obligatorios",
        onDismiss = onDismiss
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            RanchoTextField(
                value = nombreCompleto,
                onValueChange = { nombreCompleto = it },
                label = "Nombre Completo *",
                placeholder = "Ej. Pedro Ramírez",
                leadingIcon = Icons.Default.Person,
                error = nombreError
            )

            Spacer(Modifier.height(12.dp))

            RanchoTextField(
                value = username,
                onValueChange = { username = it },
                label = "Nombre de Usuario (Login) *",
                placeholder = "Ej. pedro_rancho",
                error = usernameError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii)
            )

            Spacer(Modifier.height(12.dp))

            RanchoTextField(
                value = password,
                onValueChange = { password = it },
                label = "Contraseña Inicial (mínimo 8 caracteres) *",
                placeholder = "••••••••",
                isPassword = true,
                leadingIcon = Icons.Default.Lock,
                error = passwordError
            )

            Spacer(Modifier.height(12.dp))

            RanchoTextField(
                value = telefonoWhatsapp,
                onValueChange = { telefonoWhatsapp = it },
                label = "Teléfono WhatsApp (Opcional)",
                placeholder = "+5213312345678",
                leadingIcon = Icons.Default.Phone,
                error = phoneError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )

            Spacer(Modifier.height(12.dp))

            DropdownField(
                label = "Rol de Seguridad *",
                options = listOf(Rol.ROLE_OPERATOR, Rol.ROLE_OWNER),
                selected = rol,
                onSelected = { rol = it },
                optionLabel = { it.displayName }
            )

            Spacer(Modifier.height(24.dp))

            RanchoButton(
                text = "Crear Cuenta de Acceso",
                onClick = {
                    attemptedSubmit = true
                    if (!formValid) return@RanchoButton
                    onSubmit(
                        UsuarioCreateRequest(
                            nombreCompleto = nombreCompleto.trim(),
                            username = username.trim().lowercase(),
                            password = password,
                            telefonoWhatsapp = telefonoWhatsapp.trim().ifBlank { null },
                            rol = rol
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
