package com.zeba.rancho.core.ui.login

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zeba.rancho.core.R
import com.zeba.rancho.core.ui.components.FeedbackBanner
import com.zeba.rancho.core.ui.components.FeedbackKind
import com.zeba.rancho.core.ui.components.RanchoButton
import com.zeba.rancho.core.ui.components.RanchoTextField
import com.zeba.rancho.core.ui.theme.Moss400
import com.zeba.rancho.core.ui.theme.Moss500
import com.zeba.rancho.core.ui.theme.Moss800
import com.zeba.rancho.core.ui.theme.Moss950
import com.zeba.rancho.core.ui.theme.Sun500

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    serverLabel: String,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    var appeared by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Moss950, Color(0xFF0E3322), Moss800)))
    ) {
        FloatingOrbs()

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            val isLandscape = maxWidth >= 600.dp

            if (isLandscape) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        LoginBrandHeader()
                        Spacer(Modifier.height(20.dp))
                        LoginConnectionFooter(
                            state = state,
                            serverLabel = serverLabel,
                            onRetry = viewModel::checkServerConnection
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1.1f)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        AnimatedVisibility(
                            visible = appeared,
                            enter = fadeIn(tween(600)) + slideInVertically(tween(600)) { it / 6 }
                        ) {
                            LoginFormCard(
                                state = state,
                                viewModel = viewModel,
                                modifier = Modifier.widthIn(max = 460.dp)
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    LoginBrandHeader()
                    Spacer(Modifier.height(28.dp))

                    AnimatedVisibility(
                        visible = appeared,
                        enter = fadeIn(tween(600)) + slideInVertically(tween(600)) { it / 6 }
                    ) {
                        LoginFormCard(
                            state = state,
                            viewModel = viewModel,
                            modifier = Modifier.widthIn(max = 460.dp)
                        )
                    }

                    Spacer(Modifier.height(18.dp))
                    LoginConnectionFooter(
                        state = state,
                        serverLabel = serverLabel,
                        onRetry = viewModel::checkServerConnection
                    )
                }
            }
        }
    }
}

@Composable
private fun LoginBrandHeader() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(id = R.drawable.ranchcount_logo),
            contentDescription = "Logo RanchCount",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(98.dp)
                .clip(RoundedCornerShape(24.dp))
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "RanchCount",
            style = MaterialTheme.typography.displaySmall,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Gestión ganadera, agrícola y financiera",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.72f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LoginFormCard(
    state: LoginUiState,
    viewModel: LoginViewModel,
    modifier: Modifier = Modifier
) {
    val focus = LocalFocusManager.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(text = "Iniciar sesión", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "Entra con tu cuenta del rancho  •  * Campos obligatorios",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        FeedbackBanner(message = state.errorMessage, kind = FeedbackKind.Error)

        RanchoTextField(
            value = state.username,
            onValueChange = viewModel::onUsernameChange,
            label = "Usuario *",
            leadingIcon = Icons.Default.Person,
            error = state.usernameError,
            enabled = !state.isLoading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Ascii,
                imeAction = ImeAction.Next
            )
        )

        RanchoTextField(
            value = state.password,
            onValueChange = viewModel::onPasswordChange,
            label = "Contraseña *",
            leadingIcon = Icons.Default.Lock,
            error = state.passwordError,
            enabled = !state.isLoading,
            visualTransformation = if (state.passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailing = {
                IconButton(onClick = viewModel::togglePasswordVisibility) {
                    Icon(
                        imageVector = if (state.passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (state.passwordVisible) "Ocultar contraseña" else "Mostrar contraseña"
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = {
                focus.clearFocus()
                viewModel.submit()
            })
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Recordar sesión",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Switch(checked = state.rememberMe, onCheckedChange = viewModel::onRememberChange)
        }

        RanchoButton(
            text = "Entrar al rancho",
            icon = Icons.AutoMirrored.Filled.Login,
            isLoading = state.isLoading,
            onClick = {
                focus.clearFocus()
                viewModel.submit()
            }
        )
    }
}

@Composable
private fun LoginConnectionFooter(
    state: LoginUiState,
    serverLabel: String,
    onRetry: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ConnectionStatusPill(
            status = state.connectionStatus,
            detail = state.connectionDetail,
            onRetry = onRetry
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Servidor: $serverLabel",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.45f),
            fontSize = 11.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ConnectionStatusPill(
    status: ConnectionStatus,
    detail: String?,
    onRetry: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.12f))
                .clickable(enabled = status != ConnectionStatus.Checking, onClick = onRetry)
                .padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (status) {
                ConnectionStatus.Checking -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(12.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Verificando conexión con el backend...",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
                ConnectionStatus.Connected -> {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF34D399))
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Backend conectado",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFA7F3D0)
                    )
                }
                ConnectionStatus.Disconnected -> {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF87171))
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Backend sin conexión — Toca para reintentar",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFECACA)
                    )
                }
            }
        }
        if (status == ConnectionStatus.Disconnected && !detail.isNullOrBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFFECACA).copy(alpha = 0.85f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
    }
}

/** Esferas de luz animadas de fondo (decorativas). */
@Composable
private fun FloatingOrbs() {
    val transition = rememberInfiniteTransition(label = "orbs")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Reverse),
        label = "orb-phase"
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
            brush = Brush.radialGradient(listOf(Moss400.copy(alpha = 0.35f), Color.Transparent)),
            radius = size.width * 0.7f,
            center = Offset(size.width * (0.15f + 0.1f * phase), size.height * (0.12f + 0.04f * phase))
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(Sun500.copy(alpha = 0.18f), Color.Transparent)),
            radius = size.width * 0.6f,
            center = Offset(size.width * (0.95f - 0.1f * phase), size.height * (0.9f - 0.05f * phase))
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(Moss500.copy(alpha = 0.18f), Color.Transparent)),
            radius = size.width * 0.5f,
            center = Offset(size.width * 0.9f, size.height * (0.35f + 0.05f * phase))
        )
    }
}
