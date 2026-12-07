package com.zeba.rancho.core.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

sealed interface DeviceLocationResult {
    data class Success(
        val latitude: Double,
        val longitude: Double,
        val sourceLabel: String
    ) : DeviceLocationResult

    data object PermissionDenied : DeviceLocationResult
    data object Unavailable : DeviceLocationResult
}

/**
 * Obtiene la ubicación real del dispositivo en 3 niveles (cero mocks):
 * 1) Proveedores Android en paralelo (Fused / Network / GPS) y última ubicación conocida.
 * 2) Geolocalización real por red/IP (ipwho.is -> geojs.io -> ip-api.com).
 * 3) Unavailable solo si no hay GPS ni conectividad de red.
 */
class DeviceLocationProvider(context: Context) {

    private val appContext = context.applicationContext

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build()
    }

    fun hasLocationPermission(): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fineGranted || coarseGranted
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(timeoutMs: Long = 6_000L): DeviceLocationResult {
        if (!hasLocationPermission()) {
            Log.d(TAG, "Permiso GPS no concedido; intentando geolocalización por red")
            return when (val netResult = getNetworkLocation()) {
                is DeviceLocationResult.Success -> netResult
                else -> DeviceLocationResult.PermissionDenied
            }
        }

        val locationManager = appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (locationManager != null) {
            val candidateProviders = buildList {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    add(LocationManager.FUSED_PROVIDER)
                }
                add(LocationManager.NETWORK_PROVIDER)
                add(LocationManager.GPS_PROVIDER)
            }

            val enabledProviders = candidateProviders.filter { provider ->
                runCatching { locationManager.isProviderEnabled(provider) }.getOrDefault(false)
            }
            Log.d(TAG, "Proveedores Android habilitados: $enabledProviders")

            val freshLocation = if (enabledProviders.isNotEmpty()) {
                requestFirstFixAcrossProviders(locationManager, enabledProviders, timeoutMs)
            } else {
                null
            }

            val androidLocation = freshLocation ?: findMostRecentLastKnown(locationManager)
            if (androidLocation != null && isValidCoordinate(androidLocation.latitude, androidLocation.longitude)) {
                Log.d(
                    TAG,
                    "Ubicación Android (${androidLocation.provider}): ${androidLocation.latitude}, ${androidLocation.longitude}"
                )
                return DeviceLocationResult.Success(
                    latitude = androidLocation.latitude,
                    longitude = androidLocation.longitude,
                    sourceLabel = "GPS del dispositivo"
                )
            }
            Log.d(TAG, "Sin fix de LocationManager en ${timeoutMs}ms y sin lastKnownLocation; usando red/IP")
        }

        return getNetworkLocation()
    }

    /**
     * Consulta la geolocalización real por red/IP (ipwho.is -> geojs.io -> ip-api.com).
     */
    suspend fun getNetworkLocation(): DeviceLocationResult = withContext(Dispatchers.IO) {
        fetchFromIpWhoIs()
            ?: fetchFromGeoJs()
            ?: fetchFromIpApi()
            ?: DeviceLocationResult.Unavailable
    }

    private fun buildGeoRequest(url: String): Request = Request.Builder()
        .url(url)
        .header("User-Agent", "RanchCount/1.0 (Android)")
        .header("Accept", "application/json")
        .get()
        .build()

    private fun fetchFromIpWhoIs(): DeviceLocationResult.Success? = runCatching {
        httpClient.newCall(buildGeoRequest("https://ipwho.is/")).execute().use { response ->
            if (!response.isSuccessful) {
                Log.w(TAG, "ipwho.is HTTP ${response.code}")
                return@use null
            }
            val body = response.body?.string() ?: return@use null
            val json = JSONObject(body)
            if (!json.optBoolean("success", true)) {
                Log.w(TAG, "ipwho.is success=false: ${json.optString("message")}")
                return@use null
            }
            val lat = json.optDouble("latitude", Double.NaN)
            val lon = json.optDouble("longitude", Double.NaN)
            if (!isValidCoordinate(lat, lon)) return@use null
            val city = json.optString("city").trim()
            val label = if (city.isNotEmpty()) "Ubicación de red ($city)" else "Ubicación de red"
            Log.d(TAG, "ipwho.is OK: $lat, $lon ($city)")
            DeviceLocationResult.Success(latitude = lat, longitude = lon, sourceLabel = label)
        }
    }.onFailure { err ->
        Log.w(TAG, "ipwho.is error: ${err.message}")
    }.getOrNull()

    private fun fetchFromGeoJs(): DeviceLocationResult.Success? = runCatching {
        httpClient.newCall(buildGeoRequest("https://get.geojs.io/v1/ip/geo.json")).execute().use { response ->
            if (!response.isSuccessful) {
                Log.w(TAG, "geojs.io HTTP ${response.code}")
                return@use null
            }
            val body = response.body?.string() ?: return@use null
            val json = JSONObject(body)
            val lat = json.optString("latitude").toDoubleOrNull() ?: return@use null
            val lon = json.optString("longitude").toDoubleOrNull() ?: return@use null
            if (!isValidCoordinate(lat, lon)) return@use null
            val city = json.optString("city").trim()
            val label = if (city.isNotEmpty()) "Ubicación de red ($city)" else "Ubicación de red"
            Log.d(TAG, "geojs.io OK: $lat, $lon ($city)")
            DeviceLocationResult.Success(latitude = lat, longitude = lon, sourceLabel = label)
        }
    }.onFailure { err ->
        Log.w(TAG, "geojs.io error: ${err.message}")
    }.getOrNull()

    private fun fetchFromIpApi(): DeviceLocationResult.Success? = runCatching {
        httpClient.newCall(buildGeoRequest("http://ip-api.com/json")).execute().use { response ->
            if (!response.isSuccessful) {
                Log.w(TAG, "ip-api.com HTTP ${response.code}")
                return@use null
            }
            val body = response.body?.string() ?: return@use null
            val json = JSONObject(body)
            if (json.optString("status") != "success") {
                Log.w(TAG, "ip-api.com status=${json.optString("status")}")
                return@use null
            }
            val lat = json.optDouble("lat", Double.NaN)
            val lon = json.optDouble("lon", Double.NaN)
            if (!isValidCoordinate(lat, lon)) return@use null
            val city = json.optString("city").trim()
            val label = if (city.isNotEmpty()) "Ubicación de red ($city)" else "Ubicación de red"
            Log.d(TAG, "ip-api.com OK: $lat, $lon ($city)")
            DeviceLocationResult.Success(latitude = lat, longitude = lon, sourceLabel = label)
        }
    }.onFailure { err ->
        Log.w(TAG, "ip-api.com error: ${err.message}")
    }.getOrNull()

    @SuppressLint("MissingPermission")
    private suspend fun requestFirstFixAcrossProviders(
        locationManager: LocationManager,
        providers: List<String>,
        timeoutMs: Long
    ): Location? = withTimeoutOrNull(timeoutMs) {
        coroutineScope {
            val winner = CompletableDeferred<Location?>()
            val jobs = providers.map { provider ->
                launch {
                    val loc = requestSingleFix(locationManager, provider)
                    if (loc != null && isValidCoordinate(loc.latitude, loc.longitude)) {
                        winner.complete(loc)
                    }
                }
            }
            val allDoneJob = launch {
                jobs.forEach { it.join() }
                if (!winner.isCompleted) {
                    winner.complete(null)
                }
            }
            try {
                winner.await()
            } finally {
                jobs.forEach { it.cancel() }
                allDoneJob.cancel()
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleFix(
        locationManager: LocationManager,
        provider: String
    ): Location? = suspendCancellableCoroutine { cont ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val signal = CancellationSignal()
            cont.invokeOnCancellation { signal.cancel() }
            runCatching {
                locationManager.getCurrentLocation(
                    provider,
                    signal,
                    appContext.mainExecutor
                ) { location ->
                    if (cont.isActive) {
                        cont.resume(location)
                    }
                }
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        } else {
            @Suppress("DEPRECATION")
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    locationManager.removeUpdates(this)
                    if (cont.isActive) cont.resume(location)
                }

                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

                override fun onProviderEnabled(provider: String) = Unit

                override fun onProviderDisabled(provider: String) = Unit
            }
            cont.invokeOnCancellation {
                runCatching { locationManager.removeUpdates(listener) }
            }
            runCatching {
                @Suppress("DEPRECATION")
                locationManager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun findMostRecentLastKnown(locationManager: LocationManager): Location? {
        val fallbackProviders = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(LocationManager.FUSED_PROVIDER)
            }
            add(LocationManager.GPS_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.PASSIVE_PROVIDER)
        }
        return fallbackProviders
            .mapNotNull { provider ->
                runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull()
            }
            .maxByOrNull { it.time }
    }

    private fun isValidCoordinate(lat: Double, lon: Double): Boolean =
        !lat.isNaN() && !lon.isNaN() && lat in -90.0..90.0 && lon in -180.0..180.0

    private companion object {
        const val TAG = "DeviceLocation"
    }
}
