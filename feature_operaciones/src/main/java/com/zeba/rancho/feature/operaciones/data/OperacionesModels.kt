package com.zeba.rancho.feature.operaciones.data

import com.squareup.moshi.Json
import com.zeba.rancho.core.model.EstadoBovino
import com.zeba.rancho.core.model.Sexo

enum class EstadoCultivo {
    @Json(name = "PREPARACION")
    PREPARACION,

    @Json(name = "SEMBRADO")
    SEMBRADO,

    @Json(name = "EN_CRECIMIENTO")
    EN_CRECIMIENTO,

    @Json(name = "COSECHADO")
    COSECHADO,

    @Json(name = "SINIESTRADO")
    SINIESTRADO;

    val displayName: String
        get() = when (this) {
            PREPARACION -> "Preparación"
            SEMBRADO -> "Sembrado"
            EN_CRECIMIENTO -> "En crecimiento"
            COSECHADO -> "Cosechado"
            SINIESTRADO -> "Siniestrado"
        }
}

data class BovinoResponse(
    val id: Long,
    val areteCodigo: String,
    val nombre: String?,
    val raza: String?,
    val sexo: Sexo,
    val fechaNacimiento: String?,
    val pesoKg: Double?,
    val estado: EstadoBovino,
    val fechaMonta: String?,
    val fechaEstimadaParto: String?,
    val diasRestantesParto: Long?,
    val fechaUltimoParto: String?,
    val notas: String?,
    val creadoAt: String?,
    val actualizadoAt: String?
)

data class BovinoCreateRequest(
    val areteCodigo: String,
    val nombre: String? = null,
    val raza: String,
    val sexo: Sexo,
    val fechaNacimiento: String? = null,
    val pesoKg: Double? = null,
    val estado: EstadoBovino,
    val fechaMonta: String? = null,
    val notas: String? = null
)

data class BovinoHembraCreateRequest(
    val areteCodigo: String,
    val nombre: String? = null,
    val raza: String,
    val fechaNacimiento: String? = null,
    val pesoKg: Double? = null,
    val estado: EstadoBovino,
    val fechaMonta: String? = null,
    val notas: String? = null
)

data class BovinoMachoCreateRequest(
    val areteCodigo: String,
    val nombre: String? = null,
    val raza: String,
    val fechaNacimiento: String? = null,
    val pesoKg: Double? = null,
    val estado: EstadoBovino,
    val notas: String? = null
)

data class BovinoUpdateRequest(
    val areteCodigo: String,
    val nombre: String? = null,
    val raza: String,
    val sexo: Sexo,
    val fechaNacimiento: String? = null,
    val pesoKg: Double? = null,
    val estado: EstadoBovino,
    val fechaMonta: String? = null,
    val notas: String? = null
)

data class MontaRequest(
    val fechaMonta: String? = null,
    val diasGestacionAproximados: Int? = null,
    val notas: String? = null
)

data class PartoRequest(
    val fechaParto: String,
    val partoExitoso: Boolean,
    val areteCria: String? = null,
    val sexoCria: Sexo? = null,
    val nombreCria: String? = null,
    val pesoCriaKg: Double? = null,
    val notas: String? = null
)

data class CoordenadaDto(
    val lat: Double,
    val lon: Double
)

data class GeoUbicacionResponse(
    val latitud: Double,
    val longitud: Double,
    val nombreMostrar: String,
    val municipioOCiudad: String? = null,
    val estado: String? = null,
    val pais: String? = null,
    val ubicacionCorta: String? = null
)

data class DiagnosticoAgroResponse(
    val loteId: Long,
    val codigoLote: String,
    val nombreLote: String,
    val tipoCultivo: String,
    val latitud: Double,
    val longitud: Double,
    val humedadSueloPorcentaje: Double? = null,
    val temperaturaSueloC: Double? = null,
    val evapotranspiracionMmDia: Double? = null,
    val probabilidadLluviaPorcentaje: Int? = null,
    val lluviaEsperada3DiasMm: Double? = null,
    val temperaturaMinC: Double? = null,
    val temperaturaMaxC: Double? = null,
    val indiceUvMax: Double? = null,
    val estadoSemaforo: String,
    val recomendacionAgronomica: String
)

data class LoteSiembraResponse(
    val id: Long,
    val codigoLote: String,
    val nombre: String,
    val tipoCultivo: String,
    val hectareas: Double,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val dentroDelRancho: Boolean? = null,
    val distanciaAlCentroKm: Double? = null,
    val inversionTotal: Double,
    val inversionPorHectarea: Double?,
    val fechaSiembra: String,
    val fechaEstimadaCosecha: String,
    val diasRestantesCosecha: Long?,
    val estado: EstadoCultivo,
    val observaciones: String?,
    val creadoAt: String?,
    val actualizadoAt: String?
)

data class LoteSiembraRequest(
    val codigoLote: String,
    val nombre: String,
    val tipoCultivo: String,
    val hectareas: Double,
    val inversionTotal: Double,
    val fechaSiembra: String,
    val fechaEstimadaCosecha: String,
    val estado: EstadoCultivo,
    val observaciones: String? = null,
    val latitud: Double? = null,
    val longitud: Double? = null
)

data class PronosticoDiaItem(
    val fecha: String,
    val temperaturaMaxC: Double?,
    val temperaturaMinC: Double?,
    val precipitacionTotalMm: Double?,
    val condicion: String?
)

data class ClimaResponse(
    val latitud: Double,
    val longitud: Double,
    val zonaHoraria: String?,
    val elevacionMetros: Double?,
    val fechaHoraLectura: String?,
    val temperaturaActualC: Double?,
    val sensacionTermicaC: Double?,
    val humedadRelativaPorcentaje: Int?,
    val precipitacionActualMm: Double?,
    val velocidadVientoKmh: Double?,
    val codigoClimaWmo: Int?,
    val condicionActual: String?,
    val recomendacionOperativa: String?,
    val pronosticoProximosDias: List<PronosticoDiaItem> = emptyList()
)

data class RanchoConfigResponse(
    val id: Long,
    val nombreRancho: String,
    val proposito: String,
    val hectareasTotales: Double?,
    val ubicacionTexto: String?,
    val poligono: List<CoordenadaDto> = emptyList(),
    val centroLatitud: Double? = null,
    val centroLongitud: Double? = null,
    val hectareasCalculadasPoligono: Double? = null,
    val creadoAt: String?,
    val actualizadoAt: String?
)

data class RanchoConfigRequest(
    val nombreRancho: String,
    val proposito: String? = null,
    val hectareasTotales: Double? = null,
    val ubicacionTexto: String? = null,
    val poligono: List<CoordenadaDto>? = null
)
