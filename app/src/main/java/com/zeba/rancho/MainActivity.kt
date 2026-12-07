package com.zeba.rancho

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.zeba.rancho.core.model.Rol
import com.zeba.rancho.core.network.SessionEvents
import com.zeba.rancho.core.ui.login.LoginScreen
import com.zeba.rancho.core.ui.login.LoginViewModel
import com.zeba.rancho.core.ui.theme.RanchoTheme
import com.zeba.rancho.di.AppContainer
import com.zeba.rancho.feature.gestion.presentation.GestionViewModel
import com.zeba.rancho.feature.operaciones.presentation.OperacionesViewModel
import com.zeba.rancho.ui.MainAppScreen
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {

    private lateinit var container: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        container = AppContainer(this)

        setContent {
            RanchoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val session by container.authRepository.session.collectAsState()

                    // Escucha expiración global de sesión (401)
                    LaunchedEffect(Unit) {
                        SessionEvents.expired.collectLatest {
                            container.authRepository.logout()
                        }
                    }

                    val currentSession = session
                    if (currentSession == null) {
                        val loginViewModel: LoginViewModel = viewModel(
                            key = "login",
                            factory = viewModelFactory {
                                initializer { LoginViewModel(container.authRepository) }
                            }
                        )
                        LoginScreen(
                            viewModel = loginViewModel,
                            serverLabel = BuildConfig.API_BASE_URL
                        )
                    } else {
                        val operacionesViewModel: OperacionesViewModel = viewModel(
                            key = "op_${currentSession.usuarioId}",
                            factory = viewModelFactory {
                                initializer { OperacionesViewModel(container.operacionesRepository) }
                            }
                        )
                        val gestionViewModel: GestionViewModel? = if (currentSession.rol == Rol.ROLE_OWNER) {
                            viewModel(
                                key = "gest_${currentSession.usuarioId}_${currentSession.rol}",
                                factory = viewModelFactory {
                                    initializer { GestionViewModel(container.gestionRepository) }
                                }
                            )
                        } else {
                            null
                        }

                        MainAppScreen(
                            session = currentSession,
                            authRepository = container.authRepository,
                            ranchPreferences = container.ranchPreferences,
                            deviceLocationProvider = container.deviceLocationProvider,
                            operacionesViewModel = operacionesViewModel,
                            gestionViewModel = gestionViewModel,
                            onLogout = { container.authRepository.logout() }
                        )
                    }
                }
            }
        }
    }
}
