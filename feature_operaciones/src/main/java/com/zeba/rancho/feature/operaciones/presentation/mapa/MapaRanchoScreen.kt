package com.zeba.rancho.feature.operaciones.presentation.mapa

import android.annotation.SuppressLint
import android.util.Log
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.zeba.rancho.core.location.DeviceLocationProvider
import com.zeba.rancho.core.location.DeviceLocationResult
import com.zeba.rancho.core.model.Resource
import com.zeba.rancho.core.ui.components.RanchoButton
import com.zeba.rancho.core.ui.components.RanchoOutlinedButton
import com.zeba.rancho.core.ui.theme.RanchGreen
import com.zeba.rancho.core.ui.theme.RanchRed
import com.zeba.rancho.feature.operaciones.data.CoordenadaDto
import com.zeba.rancho.feature.operaciones.data.LoteSiembraResponse
import com.zeba.rancho.feature.operaciones.data.RanchoConfigRequest
import com.zeba.rancho.feature.operaciones.presentation.OperacionesViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

private class RanchMapJsBridge(
    private val onMapReady: () -> Unit,
    private val onPolygonUpdated: (vertices: List<CoordenadaDto>, areaHa: Double) -> Unit
) {
    @JavascriptInterface
    fun onReady() {
        onMapReady()
    }

    @JavascriptInterface
    fun onPolygonChanged(jsonVertices: String, areaHa: Double) {
        val parsed = mutableListOf<CoordenadaDto>()
        runCatching {
            val arr = JSONArray(jsonVertices)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                parsed.add(CoordenadaDto(lat = obj.getDouble("lat"), lon = obj.getDouble("lon")))
            }
        }
        onPolygonUpdated(parsed, areaHa)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MapaRanchoScreen(
    viewModel: OperacionesViewModel,
    isOwner: Boolean,
    deviceLocationProvider: DeviceLocationProvider,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val ranchoState by viewModel.ranchoState.collectAsState()
    val lotesState by viewModel.lotesState.collectAsState()
    val geoSearchState by viewModel.geoSearchState.collectAsState()

    val rancho = (ranchoState as? Resource.Success)?.data
    val lotes = (lotesState as? Resource.Success)?.data.orEmpty()

    var mapReady by remember { mutableStateOf(false) }
    var isSatellite by remember { mutableStateOf(true) }
    var isEditingPolygon by remember { mutableStateOf(false) }
    var draftVertices by remember { mutableStateOf<List<CoordenadaDto>>(emptyList()) }
    var draftAreaHa by remember { mutableDoubleStateOf(0.0) }
    var isSavingPolygon by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    var hasFittedOnce by remember { mutableStateOf(false) }

    val mapHtml = remember(context) {
        runCatching {
            val template = context.assets.open("ranch_map.html").bufferedReader().use { it.readText() }
            val leafletCss = context.assets.open("leaflet/leaflet.css").bufferedReader().use { it.readText() }
            val leafletJs = context.assets.open("leaflet/leaflet.js").bufferedReader().use { it.readText() }
            template
                .replace("/*__LEAFLET_CSS__*/", leafletCss)
                .replace("/*__LEAFLET_JS__*/", leafletJs)
        }.getOrDefault("<html><body><p>Mapa no disponible</p></body></html>")
    }

    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    fun pushStateToMap(fitBounds: Boolean) {
        val wv = webViewRef ?: return
        if (!mapReady) return
        val payload = buildMapStateJson(
            poligono = rancho?.poligono.orEmpty(),
            centerLat = rancho?.centroLatitud,
            centerLon = rancho?.centroLongitud,
            lotes = lotes
        )
        wv.evaluateJavascript("window.ranchMap && window.ranchMap.setState($payload, $fitBounds);", null)
    }

    LaunchedEffect(mapReady, rancho, lotes) {
        if (mapReady && !isEditingPolygon) {
            pushStateToMap(fitBounds = !hasFittedOnce)
            hasFittedOnce = true
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.limpiarBusquedaGeo()
            webViewRef?.apply {
                removeJavascriptInterface("RanchMapBridge")
                destroy()
            }
            webViewRef = null
        }
    }

    val lotesDentroCount = lotes.count { it.dentroDelRancho == true }
    val lotesFueraCount = lotes.count { it.dentroDelRancho == false }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    webChromeClient = object : WebChromeClient() {
                        override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                            consoleMessage?.let {
                                Log.d("RanchMapJS", "${it.message()} (line ${it.lineNumber()})")
                            }
                            return super.onConsoleMessage(consoleMessage)
                        }
                    }
                    webViewClient = object : WebViewClient() {
                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?
                        ) {
                            Log.w("RanchMapWeb", "Error ${error?.errorCode}: ${error?.description} on ${request?.url}")
                        }

                        override fun onReceivedHttpError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            errorResponse: WebResourceResponse?
                        ) {
                            Log.w("RanchMapWeb", "HTTP ${errorResponse?.statusCode} on ${request?.url}")
                        }
                    }
                    addJavascriptInterface(
                        RanchMapJsBridge(
                            onMapReady = {
                                scope.launch(Dispatchers.Main) { mapReady = true }
                            },
                            onPolygonUpdated = { vertices, areaHa ->
                                scope.launch(Dispatchers.Main) {
                                    draftVertices = vertices
                                    draftAreaHa = areaHa
                                }
                            }
                        ),
                        "RanchMapBridge"
                    )
                    loadDataWithBaseURL(
                        "https://ranchcount.local/",
                        mapHtml,
                        "text/html",
                        "UTF-8",
                        null
                    )
                    webViewRef = this
                }
            }
        )

        // Barra superior de búsqueda Nominatim
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 6.dp,
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        placeholder = {
                            Text(
                                "Buscar municipio o localidad...",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        trailingIcon = {
                            if (searchText.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        searchText = ""
                                        viewModel.limpiarBusquedaGeo()
                                    }
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Limpiar")
                                }
                            }
                        }
                    )
                    IconButton(
                        onClick = { viewModel.buscarUbicacion(searchText) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Buscar ubicación",
                            tint = RanchGreen
                        )
                    }
                }
            }

            when (val res = geoSearchState) {
                is Resource.Loading -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        shadowElevation = 4.dp,
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text("Buscando en OpenStreetMap Nominatim...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                is Resource.Success -> {
                    if (res.data.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            shadowElevation = 6.dp,
                            color = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                        ) {
                            Column {
                                res.data.forEachIndexed { idx, lugar ->
                                    if (idx > 0) HorizontalDivider(color = Color(0xFFE2E8F0))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                webViewRef?.evaluateJavascript(
                                                    "window.ranchMap && window.ranchMap.flyTo(${lugar.latitud}, ${lugar.longitud}, 14);",
                                                    null
                                                )
                                                viewModel.limpiarBusquedaGeo()
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Place,
                                            contentDescription = null,
                                            tint = RanchRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = lugar.ubicacionCorta ?: lugar.nombreMostrar,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = lugar.nombreMostrar,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                is Resource.Error -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFEE2E2),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    ) {
                        Text(
                            text = res.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF991B1B),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                null -> Unit
            }
        }

        // Controles flotantes laterales (Satélite/OSM + Mi GPS)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SmallFloatingActionButton(
                onClick = {
                    isSatellite = !isSatellite
                    webViewRef?.evaluateJavascript(
                        "window.ranchMap && window.ranchMap.setSatellite($isSatellite);",
                        null
                    )
                },
                containerColor = Color.White,
                contentColor = Color(0xFF1E293B),
                shape = CircleShape
            ) {
                Icon(Icons.Default.Layers, contentDescription = "Cambiar capa satélite/mapa")
            }

            SmallFloatingActionButton(
                onClick = {
                    scope.launch {
                        val loc = deviceLocationProvider.getCurrentLocation()
                        if (loc is DeviceLocationResult.Success) {
                            webViewRef?.evaluateJavascript(
                                "window.ranchMap && window.ranchMap.flyTo(${loc.latitude}, ${loc.longitude}, 16);",
                                null
                            )
                        }
                    }
                },
                containerColor = Color.White,
                contentColor = RanchGreen,
                shape = CircleShape
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = "Centrar en mi GPS")
            }

            if (isOwner && !isEditingPolygon) {
                FloatingActionButton(
                    onClick = {
                        isEditingPolygon = true
                        webViewRef?.evaluateJavascript(
                            "window.ranchMap && window.ranchMap.setDrawMode(true);",
                            null
                        )
                    },
                    containerColor = RanchGreen,
                    contentColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar perímetro del rancho")
                }
            }
        }

        // Panel inferior: resumen o editor de polígono
        Surface(
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            shadowElevation = 10.dp,
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                if (isEditingPolygon) {
                    Text(
                        text = "Toca las esquinas del rancho en el mapa",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Vértices: ${draftVertices.size}  •  Área estimada: ${String.format(Locale.US, "%.2f", draftAreaHa)} ha",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RanchoOutlinedButton(
                            text = "Deshacer",
                            icon = Icons.AutoMirrored.Filled.Undo,
                            onClick = {
                                webViewRef?.evaluateJavascript(
                                    "window.ranchMap && window.ranchMap.undoVertex();",
                                    null
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                        RanchoOutlinedButton(
                            text = "Limpiar",
                            icon = Icons.Default.Delete,
                            color = RanchRed,
                            onClick = {
                                webViewRef?.evaluateJavascript(
                                    "window.ranchMap && window.ranchMap.clearPolygon();",
                                    null
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RanchoOutlinedButton(
                            text = "Cancelar",
                            onClick = {
                                isEditingPolygon = false
                                webViewRef?.evaluateJavascript(
                                    "window.ranchMap && window.ranchMap.setDrawMode(false);",
                                    null
                                )
                                pushStateToMap(fitBounds = false)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        RanchoButton(
                            text = if (isSavingPolygon) "Guardando..." else "Guardar polígono",
                            icon = Icons.Default.Check,
                            enabled = !isSavingPolygon && (draftVertices.isEmpty() || draftVertices.size >= 3),
                            onClick = {
                                val currentRancho = rancho ?: return@RanchoButton
                                isSavingPolygon = true
                                val saveBlock: (String?) -> Unit = { autoUbicacion ->
                                    viewModel.actualizarRancho(
                                        RanchoConfigRequest(
                                            nombreRancho = currentRancho.nombreRancho,
                                            proposito = currentRancho.proposito,
                                            hectareasTotales = currentRancho.hectareasTotales,
                                            ubicacionTexto = autoUbicacion ?: currentRancho.ubicacionTexto,
                                            poligono = draftVertices
                                        )
                                    ) {
                                        isSavingPolygon = false
                                        isEditingPolygon = false
                                        webViewRef?.evaluateJavascript(
                                            "window.ranchMap && window.ranchMap.setDrawMode(false);",
                                            null
                                        )
                                    }
                                }
                                if (currentRancho.ubicacionTexto.isNullOrBlank() && draftVertices.size >= 3) {
                                    val avgLat = draftVertices.map { it.lat }.average()
                                    val avgLon = draftVertices.map { it.lon }.average()
                                    viewModel.reverseGeocode(avgLat, avgLon) { geo ->
                                        saveBlock(geo?.ubicacionCorta)
                                    }
                                } else {
                                    saveBlock(null)
                                }
                            },
                            modifier = Modifier.weight(1.3f)
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rancho?.nombreRancho ?: "Mapa Satelital del Rancho",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            val polyCount = rancho?.poligono?.size ?: 0
                            val haCalc = rancho?.hectareasCalculadasPoligono
                            Text(
                                text = if (polyCount >= 3 && haCalc != null) {
                                    "Perímetro GPS: ${String.format(Locale.US, "%.2f", haCalc)} ha ($polyCount vértices)"
                                } else {
                                    "Sin perímetro delimitado (toca el lápiz para trazar)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegendDot(color = Color(0xFF16A34A), label = "Dentro ($lotesDentroCount)")
                        LegendDot(color = Color(0xFFD97706), label = "Fuera ($lotesFueraCount)")
                        LegendDot(color = Color(0xFF2563EB), label = "Total GPS (${lotes.count { it.latitud != null }})")
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF334155),
            fontWeight = FontWeight.Medium
        )
    }
}

private fun buildMapStateJson(
    poligono: List<CoordenadaDto>,
    centerLat: Double?,
    centerLon: Double?,
    lotes: List<LoteSiembraResponse>
): String {
    val root = JSONObject()
    val polyArr = JSONArray()
    poligono.forEach { pt ->
        polyArr.put(JSONObject().apply {
            put("lat", pt.lat)
            put("lon", pt.lon)
        })
    }
    root.put("poligono", polyArr)
    if (centerLat != null && centerLon != null) {
        root.put("centerLat", centerLat)
        root.put("centerLon", centerLon)
    }
    val lotesArr = JSONArray()
    lotes.forEach { l ->
        if (l.latitud != null && l.longitud != null) {
            lotesArr.put(JSONObject().apply {
                put("id", l.id)
                put("codigoLote", l.codigoLote)
                put("nombre", l.nombre)
                put("tipoCultivo", l.tipoCultivo)
                put("hectareas", l.hectareas)
                put("lat", l.latitud)
                put("lon", l.longitud)
                if (l.dentroDelRancho != null) put("dentroDelRancho", l.dentroDelRancho)
                if (l.distanciaAlCentroKm != null) put("distanciaAlCentroKm", l.distanciaAlCentroKm)
            })
        }
    }
    root.put("lotes", lotesArr)
    return root.toString()
}
