package com.zeba.rancho.feature.gestion.data

import com.squareup.moshi.Json
import com.zeba.rancho.core.model.Rol

enum class TipoTransaccion {
    @Json(name = "INGRESO")
    INGRESO,

    @Json(name = "EGRESO")
    EGRESO;

    val displayName: String
        get() = when (this) {
            INGRESO -> "Ingreso"
            EGRESO -> "Egreso"
        }
}

enum class CategoriaTransaccion {
    @Json(name = "VENTA_GANADO")
    VENTA_GANADO,

    @Json(name = "VENTA_COSECHA")
    VENTA_COSECHA,

    @Json(name = "VENTA_LECHE")
    VENTA_LECHE,

    @Json(name = "INSUMOS_AGRICOLAS")
    INSUMOS_AGRICOLAS,

    @Json(name = "ALIMENTO_GANADO")
    ALIMENTO_GANADO,

    @Json(name = "VETERINARIA")
    VETERINARIA,

    @Json(name = "NOMINA")
    NOMINA,

    @Json(name = "MANTENIMIENTO")
    MANTENIMIENTO,

    @Json(name = "SERVICIOS")
    SERVICIOS,

    @Json(name = "OTROS")
    OTROS;

    val displayName: String
        get() = when (this) {
            VENTA_GANADO -> "Venta de Ganado"
            VENTA_COSECHA -> "Venta de Cosecha"
            VENTA_LECHE -> "Venta de Leche"
            INSUMOS_AGRICOLAS -> "Insumos Agrícolas"
            ALIMENTO_GANADO -> "Alimento de Ganado"
            VETERINARIA -> "Veterinaria y Medicinas"
            NOMINA -> "Nómina y Jornales"
            MANTENIMIENTO -> "Mantenimiento y Reparación"
            SERVICIOS -> "Servicios (Luz, Agua, Combustible)"
            OTROS -> "Otros Gastos / Ingresos"
        }
}

data class TransaccionResponse(
    val id: Long,
    val tipo: TipoTransaccion,
    val categoria: CategoriaTransaccion,
    val monto: Double,
    val concepto: String,
    val fechaTransaccion: String,
    val bovinoId: Long?,
    val bovinoArete: String?,
    val loteSiembraId: Long?,
    val loteCodigo: String?,
    val registradoPorUsername: String?,
    val creadoAt: String?
)

data class TransaccionRequest(
    val tipo: TipoTransaccion,
    val categoria: CategoriaTransaccion,
    val monto: Double,
    val concepto: String,
    val fechaTransaccion: String,
    val bovinoId: Long? = null,
    val loteSiembraId: Long? = null
)

data class ResumenFinancieroResponse(
    val totalIngresos: Double,
    val totalEgresos: Double,
    val balanceNeto: Double,
    val fechaInicio: String?,
    val fechaFin: String?
)

data class UsuarioResponse(
    val id: Long,
    val nombreCompleto: String,
    val username: String,
    val telefonoWhatsapp: String?,
    val rol: Rol,
    val activo: Boolean,
    val creadoAt: String?
)

data class UsuarioCreateRequest(
    val nombreCompleto: String,
    val username: String,
    val password: String,
    val telefonoWhatsapp: String? = null,
    val rol: Rol
)

data class UsuarioEstadoRequest(
    val activo: Boolean
)

data class UsuarioUpdateRequest(
    val nombreCompleto: String,
    val telefonoWhatsapp: String? = null
)

data class CambiarPasswordRequest(
    val passwordActual: String,
    val passwordNueva: String,
    val passwordConfirmacion: String
)

data class AlertaPartoResultadoResponse(
    val fechaEjecucion: String?,
    val alertasHabilitadas: Boolean,
    val bovinosEnVentanaParto: Int,
    val alertasEnviadasExitosamente: Int,
    val alertasOmitidasYaNotificadasHoy: Int,
    val aretesNotificados: List<String> = emptyList()
)

data class DashboardRanchoResumen(
    val nombreRancho: String,
    val proposito: String,
    val ubicacionTexto: String? = null,
    val hectareasTotales: Double? = null,
    val hectareasCalculadasPoligono: Double? = null,
    val tienePoligono: Boolean = false,
    val verticesPoligono: Int = 0,
    val centroLatitud: Double? = null,
    val centroLongitud: Double? = null
)

data class DashboardGanadoResumen(
    val totalRegistrados: Long,
    val totalActivos: Long,
    val machosActivos: Long,
    val hembrasActivas: Long,
    val vacasCargadas: Long,
    val enLactancia: Long,
    val proximosPartos7Dias: Long,
    val pesoTotalActivoKg: Double
)

data class DashboardAgriculturaResumen(
    val totalLotes: Long,
    val lotesActivos: Long,
    val hectareasSembradasActivas: Double,
    val lotesConCoordenadas: Long,
    val lotesFueraDelRancho: Long,
    val proximoLoteACosechar: String? = null,
    val diasParaProximaCosecha: Long? = null
)

data class DashboardFinanzasResumen(
    val totalIngresosMxn: Double,
    val totalEgresosMxn: Double,
    val balanceNetoMxn: Double
)

data class DashboardResumenResponse(
    val rancho: DashboardRanchoResumen,
    val ganado: DashboardGanadoResumen,
    val agricultura: DashboardAgriculturaResumen,
    val finanzas: DashboardFinanzasResumen? = null
)
