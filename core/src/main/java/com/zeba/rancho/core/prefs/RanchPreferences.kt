package com.zeba.rancho.core.prefs

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RanchConfig(
    val nombreRancho: String = "Mi Rancho",
    val proposito: String = "Doble propósito",
    val hectareasRancho: Double? = null,
    val ubicacionTexto: String? = null,
    val hectareasPoligono: Double? = null,
    val verticesPoligono: Int = 0,
    val centroLatitud: Double? = null,
    val centroLongitud: Double? = null
)

/**
 * Caché local sincronizada con GET/PUT /api/v1/rancho del backend.
 */
class RanchPreferences(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _config = MutableStateFlow(load())
    val config: StateFlow<RanchConfig> = _config.asStateFlow()

    private fun load(): RanchConfig {
        val nombre = prefs.getString(KEY_NOMBRE, null)?.takeIf { it.isNotBlank() } ?: "Mi Rancho"
        val proposito = prefs.getString(KEY_PROPOSITO, null)?.takeIf { it.isNotBlank() } ?: "Doble propósito"
        val hectareas = prefs.getString(KEY_HECTAREAS_RANCHO, null)?.toDoubleOrNull()
        val ubicacion = prefs.getString(KEY_UBICACION, null)?.takeIf { it.isNotBlank() }
        val haPoligono = prefs.getString(KEY_HA_POLIGONO, null)?.toDoubleOrNull()
        val vertices = prefs.getInt(KEY_VERTICES_POLIGONO, 0)
        val centroLat = prefs.getString(KEY_CENTRO_LAT, null)?.toDoubleOrNull()
        val centroLon = prefs.getString(KEY_CENTRO_LON, null)?.toDoubleOrNull()
        return RanchConfig(
            nombreRancho = nombre,
            proposito = proposito,
            hectareasRancho = hectareas,
            ubicacionTexto = ubicacion,
            hectareasPoligono = haPoligono,
            verticesPoligono = vertices,
            centroLatitud = centroLat,
            centroLongitud = centroLon
        )
    }

    fun update(
        nombreRancho: String,
        proposito: String,
        hectareasRancho: Double?,
        ubicacionTexto: String?,
        hectareasPoligono: Double? = null,
        verticesPoligono: Int = 0,
        centroLatitud: Double? = null,
        centroLongitud: Double? = null
    ) {
        val cleanName = nombreRancho.trim().ifBlank { "Mi Rancho" }
        val cleanPurpose = proposito.trim().ifBlank { "Doble propósito" }
        val cleanHectareas = hectareasRancho?.takeIf { it > 0.0 }
        val cleanUbicacion = ubicacionTexto?.trim()?.takeIf { it.isNotEmpty() }
        val cleanHaPoligono = hectareasPoligono?.takeIf { it > 0.0 }
        val cleanVertices = verticesPoligono.coerceAtLeast(0)
        prefs.edit()
            .putString(KEY_NOMBRE, cleanName)
            .putString(KEY_PROPOSITO, cleanPurpose)
            .putInt(KEY_VERTICES_POLIGONO, cleanVertices)
            .apply {
                if (cleanHectareas != null) {
                    putString(KEY_HECTAREAS_RANCHO, cleanHectareas.toString())
                } else {
                    remove(KEY_HECTAREAS_RANCHO)
                }
                if (cleanUbicacion != null) {
                    putString(KEY_UBICACION, cleanUbicacion)
                } else {
                    remove(KEY_UBICACION)
                }
                if (cleanHaPoligono != null) {
                    putString(KEY_HA_POLIGONO, cleanHaPoligono.toString())
                } else {
                    remove(KEY_HA_POLIGONO)
                }
                if (centroLatitud != null && centroLongitud != null) {
                    putString(KEY_CENTRO_LAT, centroLatitud.toString())
                    putString(KEY_CENTRO_LON, centroLongitud.toString())
                } else {
                    remove(KEY_CENTRO_LAT)
                    remove(KEY_CENTRO_LON)
                }
                remove(LEGACY_KEY_LAT)
                remove(LEGACY_KEY_LON)
            }
            .apply()
        _config.value = RanchConfig(
            nombreRancho = cleanName,
            proposito = cleanPurpose,
            hectareasRancho = cleanHectareas,
            ubicacionTexto = cleanUbicacion,
            hectareasPoligono = cleanHaPoligono,
            verticesPoligono = cleanVertices,
            centroLatitud = centroLatitud,
            centroLongitud = centroLongitud
        )
    }

    private companion object {
        const val PREFS_NAME = "ranchcount_config"
        const val KEY_NOMBRE = "nombre_rancho"
        const val KEY_PROPOSITO = "proposito"
        const val KEY_HECTAREAS_RANCHO = "hectareas_rancho"
        const val KEY_UBICACION = "ubicacion_texto"
        const val KEY_HA_POLIGONO = "hectareas_poligono"
        const val KEY_VERTICES_POLIGONO = "vertices_poligono"
        const val KEY_CENTRO_LAT = "centro_latitud"
        const val KEY_CENTRO_LON = "centro_longitud"
        const val LEGACY_KEY_LAT = "latitud"
        const val LEGACY_KEY_LON = "longitud"
    }
}
