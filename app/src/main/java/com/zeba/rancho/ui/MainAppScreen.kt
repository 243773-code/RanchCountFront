package com.zeba.rancho.ui

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Cabin
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zeba.rancho.core.location.DeviceLocationProvider
import com.zeba.rancho.core.location.DeviceLocationResult
import com.zeba.rancho.core.model.EstadoBovino
import com.zeba.rancho.core.model.Resource
import com.zeba.rancho.core.model.Rol
import com.zeba.rancho.core.model.Sexo
import com.zeba.rancho.core.model.UserSession
import com.zeba.rancho.core.prefs.RanchConfig
import com.zeba.rancho.core.prefs.RanchPreferences
import com.zeba.rancho.core.repository.AuthRepository
import com.zeba.rancho.core.ui.components.EmptyState
import com.zeba.rancho.core.ui.components.FeedbackBanner
import com.zeba.rancho.core.ui.components.FeedbackKind
import com.zeba.rancho.core.ui.components.FormSheet
import com.zeba.rancho.core.ui.components.NavTab
import com.zeba.rancho.core.ui.components.ProfileSyncStrip
import com.zeba.rancho.core.ui.components.RanchBottomBar
import com.zeba.rancho.core.ui.components.RanchTopBar
import com.zeba.rancho.core.ui.components.RanchoCard
import com.zeba.rancho.core.ui.components.SearchField
import com.zeba.rancho.core.ui.components.StatusBadge
import com.zeba.rancho.core.ui.theme.RanchGreen
import com.zeba.rancho.core.ui.theme.RanchRed
import com.zeba.rancho.core.ui.theme.RanchoTheme
import com.zeba.rancho.feature.gestion.data.TipoTransaccion
import com.zeba.rancho.feature.gestion.presentation.EditarRanchoSheet
import com.zeba.rancho.feature.gestion.presentation.GestionEvent
import com.zeba.rancho.feature.gestion.presentation.GestionViewModel
import com.zeba.rancho.feature.gestion.presentation.OwnerDashboardScreen
import com.zeba.rancho.feature.gestion.presentation.alertas.AlertasTelegramScreen
import com.zeba.rancho.feature.gestion.presentation.finanzas.FinanzasScreen
import com.zeba.rancho.feature.gestion.presentation.finanzas.TransaccionFormSheet
import com.zeba.rancho.feature.gestion.presentation.perfil.MiCuentaScreen
import com.zeba.rancho.feature.gestion.presentation.usuarios.NuevoUsuarioSheet
import com.zeba.rancho.feature.gestion.presentation.usuarios.UsuariosScreen
import com.zeba.rancho.feature.operaciones.data.BovinoResponse
import com.zeba.rancho.feature.operaciones.data.RanchoConfigRequest
import com.zeba.rancho.feature.operaciones.presentation.OperacionEvent
import com.zeba.rancho.feature.operaciones.presentation.OperacionesViewModel
import com.zeba.rancho.feature.operaciones.presentation.bovinos.BovinoCreateMode
import com.zeba.rancho.feature.operaciones.presentation.bovinos.BovinoFormSheet
import com.zeba.rancho.feature.operaciones.presentation.bovinos.BovinosScreen
import com.zeba.rancho.feature.operaciones.presentation.bovinos.RegistrarMontaSheet
import com.zeba.rancho.feature.operaciones.presentation.bovinos.ReportarPartoSheet
import com.zeba.rancho.feature.operaciones.presentation.lotes.LoteFormSheet
import com.zeba.rancho.feature.operaciones.presentation.lotes.LotesScreen
import com.zeba.rancho.feature.operaciones.presentation.mapa.MapaRanchoScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

private enum class AppRoute {
    RANCHO,
    ANIMALES,
    FINANZAS,
    LOTES,
    MAPA,
    TRABAJADORES,
    ALERTAS,
    MI_CUENTA
}

@Composable
fun MainAppScreen(
    session: UserSession,
    authRepository: AuthRepository,
    ranchPreferences: RanchPreferences,
    deviceLocationProvider: DeviceLocationProvider,
    operacionesViewModel: OperacionesViewModel,
    gestionViewModel: GestionViewModel?,
    onLogout: () -> Unit
) {
    val isOwner = session.rol == Rol.ROLE_OWNER
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)

    val ranchConfig by ranchPreferences.config.collectAsState()
    val ranchoState by operacionesViewModel.ranchoState.collectAsState()
    val hatoGlobalState by operacionesViewModel.hatoGlobalState.collectAsState()
    val lotesState by operacionesViewModel.lotesState.collectAsState()
    val opSyncing by operacionesViewModel.isSyncing.collectAsState()
    val gestSyncing = gestionViewModel?.isSyncing?.collectAsState()?.value ?: false
    val isSyncing = opSyncing || gestSyncing

    val bovinosList = (hatoGlobalState as? Resource.Success)?.data.orEmpty()
    val lotesList = (lotesState as? Resource.Success)?.data.orEmpty()

    var currentRoute by rememberSaveable { mutableStateOf(AppRoute.RANCHO) }
    var showSearchBar by rememberSaveable { mutableStateOf(false) }
    var animalesInitialTab by rememberSaveable { mutableIntStateOf(0) }
    var gpsStatusLabel by rememberSaveable { mutableStateOf<String?>(null) }

    // Triggers y modales desde el QuickActionsHub ("¿Qué quieres hacer hoy?")
    var showQuickHub by rememberSaveable { mutableStateOf(false) }
    var showEditRanchSheet by rememberSaveable { mutableStateOf(false) }
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }
    var hubCreateBovinoMode by rememberSaveable { mutableStateOf<BovinoCreateMode?>(null) }
    var hubCreateLote by rememberSaveable { mutableStateOf(false) }
    var hubCreateUsuario by rememberSaveable { mutableStateOf(false) }
    var hubTransaccionTipo by rememberSaveable { mutableStateOf<TipoTransaccion?>(null) }
    var hubVacaPickerMode by rememberSaveable { mutableStateOf<String?>(null) } // "MONTA" | "PARTO"
    var hubVacaParaMonta by remember { mutableStateOf<BovinoResponse?>(null) }
    var hubVacaParaParto by remember { mutableStateOf<BovinoResponse?>(null) }

    BackHandler(enabled = drawerState.isOpen || currentRoute != AppRoute.RANCHO) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            currentRoute = AppRoute.RANCHO
        }
    }

    // Banners de feedback
    var bannerSuccessMessage by remember { mutableStateOf<String?>(null) }
    var bannerErrorMessage by remember { mutableStateOf<String?>(null) }

    fun requestDeviceLocationAndWeather(networkOnly: Boolean = false) {
        scope.launch {
            gpsStatusLabel = if (networkOnly) {
                "Ubicando dispositivo por red..."
            } else {
                "Obteniendo ubicación del dispositivo..."
            }
            val result = if (networkOnly) {
                deviceLocationProvider.getNetworkLocation()
            } else {
                deviceLocationProvider.getCurrentLocation()
            }
            when (result) {
                is DeviceLocationResult.Success -> {
                    gpsStatusLabel = result.sourceLabel
                    operacionesViewModel.cargarClima(result.latitude, result.longitude)
                }
                DeviceLocationResult.Unavailable -> {
                    gpsStatusLabel = "Sin señal GPS/red • ubicación del servidor"
                    operacionesViewModel.cargarClima(null, null)
                }
                DeviceLocationResult.PermissionDenied -> {
                    gpsStatusLabel = "Permiso GPS denegado • ubicación del servidor"
                    operacionesViewModel.cargarClima(null, null)
                }
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        requestDeviceLocationAndWeather(networkOnly = !granted)
    }

    fun fetchClimaWithDeviceGps(requestPermissionIfNeeded: Boolean) {
        if (deviceLocationProvider.hasLocationPermission()) {
            requestDeviceLocationAndWeather(networkOnly = false)
        } else if (requestPermissionIfNeeded) {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            requestDeviceLocationAndWeather(networkOnly = true)
        }
    }

    LaunchedEffect(ranchoState) {
        val loaded = (ranchoState as? Resource.Success)?.data ?: return@LaunchedEffect
        ranchPreferences.update(
            nombreRancho = loaded.nombreRancho,
            proposito = loaded.proposito,
            hectareasRancho = loaded.hectareasTotales,
            ubicacionTexto = loaded.ubicacionTexto,
            hectareasPoligono = loaded.hectareasCalculadasPoligono,
            verticesPoligono = loaded.poligono.size,
            centroLatitud = loaded.centroLatitud,
            centroLongitud = loaded.centroLongitud
        )
    }

    fun autocompletarUbicacionConGps(onDetected: (String) -> Unit) {
        scope.launch {
            val loc = deviceLocationProvider.getCurrentLocation()
            if (loc is DeviceLocationResult.Success) {
                operacionesViewModel.reverseGeocode(loc.latitude, loc.longitude) { geo ->
                    val label = geo?.ubicacionCorta ?: geo?.nombreMostrar
                    if (!label.isNullOrBlank()) {
                        onDetected(label)
                    }
                }
            } else {
                bannerErrorMessage = "No se pudo obtener la señal GPS para detectar el municipio."
            }
        }
    }

    LaunchedEffect(Unit) {
        if (operacionesViewModel.climaState.value !is Resource.Success) {
            fetchClimaWithDeviceGps(requestPermissionIfNeeded = true)
        }
    }

    LaunchedEffect(operacionesViewModel) {
        operacionesViewModel.eventFlow.collectLatest { event ->
            when (event) {
                is OperacionEvent.Success -> {
                    bannerSuccessMessage = event.message
                    delay(4000)
                    bannerSuccessMessage = null
                }
                is OperacionEvent.Error -> {
                    bannerErrorMessage = event.message
                    delay(5000)
                    bannerErrorMessage = null
                }
            }
        }
    }

    if (gestionViewModel != null) {
        LaunchedEffect(gestionViewModel) {
            gestionViewModel.eventFlow.collectLatest { event ->
                when (event) {
                    is GestionEvent.Success -> {
                        bannerSuccessMessage = event.message
                        delay(4000)
                        bannerSuccessMessage = null
                    }
                    is GestionEvent.Error -> {
                        bannerErrorMessage = event.message
                        delay(5000)
                        bannerErrorMessage = null
                    }
                }
            }
        }
    }

    val bottomTabs = remember(isOwner) {
        if (isOwner) {
            listOf(
                NavTab(label = "Rancho", icon = Icons.Default.Home),
                NavTab(label = "Animales", icon = Icons.Default.Pets),
                NavTab(label = "Finanzas", icon = Icons.Default.Assessment),
                NavTab(label = "Alertas", icon = Icons.Default.Notifications)
            )
        } else {
            listOf(
                NavTab(label = "Rancho", icon = Icons.Default.Home),
                NavTab(label = "Animales", icon = Icons.Default.Pets),
                NavTab(label = "Lotes", icon = Icons.Default.Agriculture)
            )
        }
    }

    val selectedBottomIndex = remember(currentRoute, isOwner) {
        if (isOwner) {
            when (currentRoute) {
                AppRoute.RANCHO -> 0
                AppRoute.ANIMALES -> 1
                AppRoute.FINANZAS -> 2
                AppRoute.ALERTAS -> 3
                else -> -1
            }
        } else {
            when (currentRoute) {
                AppRoute.RANCHO -> 0
                AppRoute.ANIMALES -> 1
                AppRoute.LOTES -> 2
                else -> -1
            }
        }
    }

    val topTitle = when (currentRoute) {
        AppRoute.RANCHO -> ranchConfig.nombreRancho
        AppRoute.ANIMALES -> "Animales"
        AppRoute.FINANZAS -> "Finanzas y Caja"
        AppRoute.LOTES -> "Lotes Agrícolas"
        AppRoute.MAPA -> "Mapa Satelital"
        AppRoute.TRABAJADORES -> "Trabajadores"
        AppRoute.ALERTAS -> "Alertas"
        AppRoute.MI_CUENTA -> "Mi cuenta"
    }

    fun syncAll() {
        operacionesViewModel.refreshAll(includeClima = false)
        fetchClimaWithDeviceGps(requestPermissionIfNeeded = false)
        gestionViewModel?.refreshAll()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            RanchDrawerContent(
                isOwner = isOwner,
                ranchConfig = ranchConfig,
                currentRoute = currentRoute,
                onSelectRoute = { route ->
                    if (route == AppRoute.ANIMALES) animalesInitialTab = 0
                    currentRoute = route
                    scope.launch { drawerState.close() }
                },
                onEditRanch = {
                    scope.launch { drawerState.close() }
                    showEditRanchSheet = true
                },
                onLogoutClick = {
                    scope.launch { drawerState.close() }
                    showLogoutDialog = true
                }
            )
        }
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Column {
                    RanchTopBar(
                        title = topTitle,
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onSyncClick = { syncAll() },
                        showSearch = currentRoute == AppRoute.ANIMALES ||
                            currentRoute == AppRoute.LOTES ||
                            currentRoute == AppRoute.RANCHO,
                        onSearchClick = {
                            if (currentRoute == AppRoute.RANCHO) {
                                animalesInitialTab = 0
                                currentRoute = AppRoute.ANIMALES
                                showSearchBar = true
                            } else {
                                showSearchBar = !showSearchBar
                            }
                        },
                        showWeekStrip = currentRoute == AppRoute.RANCHO,
                        isSyncing = isSyncing
                    )
                    ProfileSyncStrip(
                        roleLabel = session.rol.displayName,
                        isSyncing = isSyncing,
                        onSyncClick = { syncAll() }
                    )
                }
            },
            bottomBar = {
                RanchBottomBar(
                    tabs = bottomTabs,
                    selectedIndex = selectedBottomIndex,
                    onSelect = { idx ->
                        currentRoute = if (isOwner) {
                            when (idx) {
                                0 -> AppRoute.RANCHO
                                1 -> {
                                    animalesInitialTab = 0
                                    AppRoute.ANIMALES
                                }
                                2 -> AppRoute.FINANZAS
                                else -> AppRoute.ALERTAS
                            }
                        } else {
                            when (idx) {
                                0 -> AppRoute.RANCHO
                                1 -> {
                                    animalesInitialTab = 0
                                    AppRoute.ANIMALES
                                }
                                else -> AppRoute.LOTES
                            }
                        }
                    }
                )
            },
            floatingActionButton = {
                // Solo en "El rancho" va el FAB rojo que abre "¿Qué quieres hacer hoy?"
                // Las pantallas de listado muestran su propio FAB rojo de creación sin duplicados.
                if (currentRoute == AppRoute.RANCHO) {
                    FloatingActionButton(
                        onClick = { showQuickHub = true },
                        containerColor = RanchRed,
                        contentColor = Color.White,
                        shape = CircleShape
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Acciones rápidas")
                    }
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                AnimatedContent(
                    targetState = currentRoute,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "ranch_route"
                ) { route ->
                    when (route) {
                        AppRoute.RANCHO -> OwnerDashboardScreen(
                            isOwner = isOwner,
                            ranchConfig = ranchConfig,
                            onUpdateRanchConfig = { nombre, proposito, hectareas, ubicacion, onDone ->
                                operacionesViewModel.actualizarRancho(
                                    RanchoConfigRequest(
                                        nombreRancho = nombre,
                                        proposito = proposito.ifBlank { null },
                                        hectareasTotales = hectareas,
                                        ubicacionTexto = ubicacion
                                    ),
                                    onDone = onDone
                                )
                            },
                            gestionViewModel = gestionViewModel,
                            operacionesViewModel = operacionesViewModel,
                            gpsStatusLabel = gpsStatusLabel,
                            onRefreshClimaGps = {
                                fetchClimaWithDeviceGps(requestPermissionIfNeeded = true)
                            },
                            onNavigateToGanado = {
                                animalesInitialTab = 0
                                currentRoute = AppRoute.ANIMALES
                            },
                            onNavigateToFinanzas = {
                                if (isOwner) currentRoute = AppRoute.FINANZAS
                            },
                            onNavigateToLotes = { currentRoute = AppRoute.LOTES },
                            onNavigateToMapa = { currentRoute = AppRoute.MAPA },
                            onAutocompletarUbicacionGps = { onDetected -> autocompletarUbicacionConGps(onDetected) },
                            onNavigateToAlertas = {
                                if (isOwner) {
                                    currentRoute = AppRoute.ALERTAS
                                } else {
                                    animalesInitialTab = 1
                                    currentRoute = AppRoute.ANIMALES
                                }
                            }
                        )

                        AppRoute.ANIMALES -> BovinosScreen(
                            viewModel = operacionesViewModel,
                            isOwner = isOwner,
                            showSearchBar = showSearchBar,
                            initialTab = animalesInitialTab
                        )

                        AppRoute.FINANZAS -> gestionViewModel?.let { gVm ->
                            FinanzasScreen(
                                viewModel = gVm,
                                bovinos = bovinosList,
                                lotes = lotesList
                            )
                        }

                        AppRoute.LOTES -> LotesScreen(
                            viewModel = operacionesViewModel,
                            isOwner = isOwner,
                            showSearchBar = showSearchBar,
                            deviceLocationProvider = deviceLocationProvider,
                            onOpenMap = { currentRoute = AppRoute.MAPA }
                        )

                        AppRoute.MAPA -> MapaRanchoScreen(
                            viewModel = operacionesViewModel,
                            isOwner = isOwner,
                            deviceLocationProvider = deviceLocationProvider
                        )

                        AppRoute.TRABAJADORES -> gestionViewModel?.let { gVm ->
                            UsuariosScreen(
                                viewModel = gVm,
                                currentUsername = session.username
                            )
                        }

                        AppRoute.ALERTAS -> AlertasTelegramScreen(
                            gestionViewModel = gestionViewModel,
                            operacionesViewModel = operacionesViewModel,
                            isOwner = isOwner
                        )

                        AppRoute.MI_CUENTA -> MiCuentaScreen(
                            session = session,
                            authRepository = authRepository,
                            gestionViewModel = gestionViewModel,
                            onLogout = { showLogoutDialog = true }
                        )
                    }
                }

                bannerSuccessMessage?.let { msg ->
                    FeedbackBanner(
                        message = msg,
                        kind = FeedbackKind.Success,
                        onDismiss = { bannerSuccessMessage = null },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(16.dp)
                    )
                }

                bannerErrorMessage?.let { msg ->
                    FeedbackBanner(
                        message = msg,
                        kind = FeedbackKind.Error,
                        onDismiss = { bannerErrorMessage = null },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(16.dp)
                    )
                }
            }
        }
    }

    // Hub verde "¿Qué quieres hacer hoy?" (Captura 2)
    if (showQuickHub) {
        QuickActionsHubDialog(
            isOwner = isOwner,
            onDismiss = { showQuickHub = false },
            onActionSelected = { action ->
                showQuickHub = false
                when (action) {
                    QuickActionType.REGISTRAR_HEMBRA -> hubCreateBovinoMode = BovinoCreateMode.HEMBRA
                    QuickActionType.REGISTRAR_MACHO -> hubCreateBovinoMode = BovinoCreateMode.MACHO
                    QuickActionType.REGISTRAR_BOVINO -> hubCreateBovinoMode = BovinoCreateMode.GENERAL
                    QuickActionType.REGISTRAR_MONTA -> hubVacaPickerMode = "MONTA"
                    QuickActionType.REPORTAR_PARTO -> hubVacaPickerMode = "PARTO"
                    QuickActionType.REGISTRAR_INGRESO -> hubTransaccionTipo = TipoTransaccion.INGRESO
                    QuickActionType.REGISTRAR_GASTO -> hubTransaccionTipo = TipoTransaccion.EGRESO
                    QuickActionType.NUEVO_LOTE -> hubCreateLote = true
                    QuickActionType.NUEVO_TRABAJADOR -> hubCreateUsuario = true
                    QuickActionType.ALERTAS_TELEGRAM -> currentRoute = AppRoute.ALERTAS
                    QuickActionType.PROXIMOS_PARTOS -> {
                        animalesInitialTab = 1
                        currentRoute = AppRoute.ANIMALES
                    }
                    QuickActionType.CONSULTAR_LOTES -> currentRoute = AppRoute.LOTES
                    QuickActionType.ACTUALIZAR_CLIMA -> {
                        fetchClimaWithDeviceGps(requestPermissionIfNeeded = true)
                    }
                }
            }
        )
    }

    // Modales directos lanzados desde el Hub o Drawer
    hubCreateBovinoMode?.let { mode ->
        BovinoFormSheet(
            initialCreateMode = mode,
            onDismiss = { hubCreateBovinoMode = null },
            onSubmitCreate = { req ->
                operacionesViewModel.crearBovino(req) { hubCreateBovinoMode = null }
            },
            onSubmitCreateHembra = { req ->
                operacionesViewModel.crearHembra(req) { hubCreateBovinoMode = null }
            },
            onSubmitCreateMacho = { req ->
                operacionesViewModel.crearMacho(req) { hubCreateBovinoMode = null }
            },
            onSubmitUpdate = { _, _ -> }
        )
    }

    if (hubCreateLote) {
        LoteFormSheet(
            deviceLocationProvider = deviceLocationProvider,
            onDismiss = { hubCreateLote = false },
            onSubmit = { req ->
                operacionesViewModel.crearLote(req) { hubCreateLote = false }
            }
        )
    }

    if (hubCreateUsuario && gestionViewModel != null) {
        NuevoUsuarioSheet(
            onDismiss = { hubCreateUsuario = false },
            onSubmit = { req ->
                gestionViewModel.crearUsuario(req) { hubCreateUsuario = false }
            }
        )
    }

    hubTransaccionTipo?.let { tipo ->
        if (gestionViewModel != null) {
            TransaccionFormSheet(
                initialTipo = tipo,
                bovinos = bovinosList,
                lotes = lotesList,
                onDismiss = { hubTransaccionTipo = null },
                onSubmit = { req ->
                    gestionViewModel.crearTransaccion(req) { hubTransaccionTipo = null }
                }
            )
        }
    }

    hubVacaPickerMode?.let { mode ->
        val isMonta = mode == "MONTA"
        val eligible = remember(bovinosList, mode) {
            if (isMonta) {
                bovinosList.filter { it.sexo == Sexo.HEMBRA && it.estado != EstadoBovino.CARGADA && it.estado.isActivo }
            } else {
                bovinosList.filter { it.estado == EstadoBovino.CARGADA }
            }
        }
        var query by remember { mutableStateOf("") }
        val filtered = eligible.filter {
            query.isBlank() ||
                it.areteCodigo.contains(query, ignoreCase = true) ||
                (it.nombre?.contains(query, ignoreCase = true) == true)
        }

        FormSheet(
            title = if (isMonta) "Selecciona Vaca para Monta" else "Selecciona Vaca que Parió",
            subtitle = if (isMonta) "Hembras activas elegibles" else "Hembras en estado CARGADA",
            onDismiss = { hubVacaPickerMode = null }
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SearchField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = "Buscar por arete o nombre..."
                )
                if (filtered.isEmpty()) {
                    EmptyState(
                        icon = Icons.Default.Pets,
                        title = "Sin vacas disponibles",
                        message = if (isMonta) {
                            "No hay hembras activas disponibles para registrar monta."
                        } else {
                            "No hay hembras en estado CARGADA para reportar parto."
                        }
                    )
                } else {
                    filtered.forEach { vaca ->
                        RanchoCard(
                            onClick = {
                                hubVacaPickerMode = null
                                if (isMonta) hubVacaParaMonta = vaca else hubVacaParaParto = vaca
                            },
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = vaca.areteCodigo,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${vaca.nombre ?: "Sin nombre"} • ${vaca.raza ?: ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusBadge(estado = vaca.estado)
                            }
                        }
                    }
                }
            }
        }
    }

    hubVacaParaMonta?.let { vaca ->
        RegistrarMontaSheet(
            areteCodigo = vaca.areteCodigo,
            fechaNacimiento = vaca.fechaNacimiento,
            onDismiss = { hubVacaParaMonta = null },
            onConfirm = { req ->
                operacionesViewModel.registrarMonta(vaca.id, req) { hubVacaParaMonta = null }
            }
        )
    }

    hubVacaParaParto?.let { vaca ->
        ReportarPartoSheet(
            areteCodigo = vaca.areteCodigo,
            fechaMontaMadre = vaca.fechaMonta,
            onDismiss = { hubVacaParaParto = null },
            onConfirm = { req ->
                operacionesViewModel.registrarParto(vaca.id, req) { hubVacaParaParto = null }
            }
        )
    }

    if (showEditRanchSheet && isOwner) {
        EditarRanchoSheet(
            current = ranchConfig,
            onDismiss = { showEditRanchSheet = false },
            onAutocompletarUbicacion = { onDetected -> autocompletarUbicacionConGps(onDetected) },
            onSave = { nombre, proposito, hectareas, ubicacion ->
                operacionesViewModel.actualizarRancho(
                    RanchoConfigRequest(
                        nombreRancho = nombre,
                        proposito = proposito.ifBlank { null },
                        hectareasTotales = hectareas,
                        ubicacionTexto = ubicacion
                    )
                ) {
                    showEditRanchSheet = false
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Cerrar sesión", fontWeight = FontWeight.Bold) },
            text = { Text("¿Deseas salir de RanchCount?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text("Cerrar sesión", color = RanchRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun RanchDrawerContent(
    isOwner: Boolean,
    ranchConfig: RanchConfig,
    currentRoute: AppRoute,
    onSelectRoute: (AppRoute) -> Unit,
    onEditRanch: () -> Unit,
    onLogoutClick: () -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier.width(300.dp),
        drawerContainerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Cabecera del Drawer (similar a Captura 4: Tarjeta del rancho + tarjeta Personalizar)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(2.dp, RanchGreen),
                        color = Color(0xFFF0FDF4),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(92.dp)
                            .clickable { onSelectRoute(AppRoute.RANCHO) }
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Icon(
                                imageVector = Icons.Default.Cabin,
                                contentDescription = null,
                                tint = RanchGreen,
                                modifier = Modifier
                                    .size(44.dp)
                                    .align(Alignment.Center)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.65f))
                                    .padding(vertical = 3.dp)
                                    .align(Alignment.TopCenter),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isOwner) "Propietario" else "Operador",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = ranchConfig.nombreRancho,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isOwner) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF1F5F9),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(92.dp)
                                .clickable(onClick = onEditRanch)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Personalizar rancho",
                                    tint = Color(0xFF475569),
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Personalizar",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }

            HorizontalDivider(color = RanchoTheme.extras.outlineSoft)
            Spacer(Modifier.height(8.dp))

            DrawerNavItem(
                label = "El rancho",
                icon = Icons.Default.Home,
                selected = currentRoute == AppRoute.RANCHO,
                onClick = { onSelectRoute(AppRoute.RANCHO) }
            )
            DrawerNavItem(
                label = "Animales",
                icon = Icons.Default.Pets,
                selected = currentRoute == AppRoute.ANIMALES,
                onClick = { onSelectRoute(AppRoute.ANIMALES) }
            )
            DrawerNavItem(
                label = "Lotes de siembra",
                icon = Icons.Default.Agriculture,
                selected = currentRoute == AppRoute.LOTES,
                onClick = { onSelectRoute(AppRoute.LOTES) }
            )
            DrawerNavItem(
                label = "Mapa satelital",
                icon = Icons.Default.Map,
                selected = currentRoute == AppRoute.MAPA,
                onClick = { onSelectRoute(AppRoute.MAPA) }
            )
            if (isOwner) {
                DrawerNavItem(
                    label = "Finanzas y caja",
                    icon = Icons.Default.Assessment,
                    selected = currentRoute == AppRoute.FINANZAS,
                    onClick = { onSelectRoute(AppRoute.FINANZAS) }
                )
                DrawerNavItem(
                    label = "Trabajadores",
                    icon = Icons.Default.People,
                    selected = currentRoute == AppRoute.TRABAJADORES,
                    onClick = { onSelectRoute(AppRoute.TRABAJADORES) }
                )
            }
            DrawerNavItem(
                label = "Alertas",
                icon = Icons.Default.Notifications,
                selected = currentRoute == AppRoute.ALERTAS,
                onClick = { onSelectRoute(AppRoute.ALERTAS) }
            )
            DrawerNavItem(
                label = "Mi cuenta",
                icon = Icons.Default.AccountCircle,
                selected = currentRoute == AppRoute.MI_CUENTA,
                onClick = { onSelectRoute(AppRoute.MI_CUENTA) }
            )
            DrawerNavItem(
                label = "Cerrar sesión",
                icon = Icons.AutoMirrored.Filled.ExitToApp,
                selected = false,
                onClick = onLogoutClick
            )

            Spacer(Modifier.weight(1f))

            // Footer curvo verde estilo RanchCount (Captura 4)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val path = Path().apply {
                        moveTo(0f, size.height * 0.28f)
                        quadraticTo(size.width * 0.5f, -size.height * 0.14f, size.width, size.height * 0.28f)
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(path = path, color = RanchGreen)
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.Bottom,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = com.zeba.rancho.core.R.drawable.ranchcount_logo),
                            contentDescription = "Logo RanchCount",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "RanchCount",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Control Ganadero y Agrícola",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        },
        icon = {
            Icon(imageVector = icon, contentDescription = null)
        },
        selected = selected,
        onClick = onClick,
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = Color.Transparent,
            unselectedContainerColor = Color.Transparent,
            selectedIconColor = RanchRed,
            selectedTextColor = RanchRed,
            unselectedIconColor = Color(0xFF1E293B),
            unselectedTextColor = Color(0xFF1E293B)
        ),
        modifier = Modifier.padding(horizontal = 8.dp)
    )
}
