package com.zeba.rancho.core.network

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import com.zeba.rancho.core.model.Resource
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException

/** Estructura estándar de error del backend (ApiErrorResponse). */
data class ApiErrorBody(
    val status: Int? = null,
    val message: String? = null,
    val validationErrors: Map<String, String>? = null
)

/**
 * Ejecuta una llamada Retrofit y la convierte en [Resource], traduciendo los códigos HTTP
 * del backend (400, 401, 403, 404, 409, 502, 500) a mensajes amigables.
 */
object ApiCall {

    private val errorAdapter by lazy {
        Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build().adapter(ApiErrorBody::class.java)
    }

    suspend fun <T : Any> call(block: suspend () -> Response<T>): Resource<T> {
        return try {
            val response = block()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) Resource.Success(body) else Resource.Error("El servidor devolvió una respuesta vacía.")
            } else {
                Resource.Error(errorMessage(response), response.code())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Resource.Error("No se pudo conectar con el servidor. Revisa tu red y que el backend esté encendido.")
        } catch (e: Exception) {
            Resource.Error("Ocurrió un error inesperado: ${e.localizedMessage ?: "desconocido"}")
        }
    }

    suspend fun callUnit(block: suspend () -> Response<Unit>): Resource<Unit> {
        return try {
            val response = block()
            if (response.isSuccessful) {
                Resource.Success(Unit)
            } else {
                Resource.Error(errorMessage(response), response.code())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Resource.Error("No se pudo conectar con el servidor. Revisa tu red y que el backend esté encendido.")
        } catch (e: Exception) {
            Resource.Error("Ocurrió un error inesperado: ${e.localizedMessage ?: "desconocido"}")
        }
    }

    private fun errorMessage(response: Response<*>): String {
        val parsed = runCatching {
            response.errorBody()?.string()?.takeIf { it.isNotBlank() }?.let { errorAdapter.fromJson(it) }
        }.getOrNull()

        val details = parsed?.validationErrors?.values?.joinToString("\n")?.takeIf { it.isNotBlank() }
        val backendMessage = parsed?.message?.takeIf { it.isNotBlank() }

        return when (response.code()) {
            400 -> details ?: backendMessage ?: "Los datos enviados no son válidos."
            401 -> backendMessage ?: "Credenciales inválidas o sesión expirada."
            403 -> "No tienes permisos para realizar esta acción."
            404 -> backendMessage ?: "No se encontró el recurso solicitado."
            409 -> backendMessage ?: "Ya existe un registro con esos datos."
            502 -> backendMessage ?: "Un servicio externo no respondió. Intenta más tarde."
            in 500..599 -> "Error interno del servidor. Intenta de nuevo en unos minutos."
            else -> backendMessage ?: "Error inesperado (código ${response.code()})."
        }
    }
}
