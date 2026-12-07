package com.zeba.rancho.core.util

import com.zeba.rancho.core.model.EstadoBovino
import com.zeba.rancho.core.model.Sexo
import java.math.BigDecimal

/**
 * Validaciones espejo 1:1 con las anotaciones Jakarta Validation y reglas de negocio del backend.
 */
object Validators {

    private val USERNAME_REGEX = Regex("^[a-zA-Z0-9._-]+$")
    private val PHONE_REGEX = Regex("^\\+?[0-9]{10,15}$")

    /**
     * Valida montos/pesos/superficies equivalentes a @Digits(integer, fraction), @Positive / @PositiveOrZero.
     */
    fun validateDecimal(
        raw: String,
        maxIntegerDigits: Int,
        maxFractionDigits: Int,
        required: Boolean,
        allowZero: Boolean = false
    ): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            return if (required) "Campo obligatorio" else null
        }
        val bd = trimmed.toBigDecimalOrNull() ?: return "Ingresa un número válido"
        if (!allowZero && bd <= BigDecimal.ZERO) {
            return "Debe ser mayor a cero"
        }
        if (allowZero && bd < BigDecimal.ZERO) {
            return "No puede ser negativo"
        }
        val plain = bd.stripTrailingZeros().toPlainString().removePrefix("-")
        val parts = plain.split('.')
        val intDigits = parts[0].length
        val fracDigits = if (parts.size > 1) parts[1].length else 0
        if (intDigits > maxIntegerDigits || fracDigits > maxFractionDigits) {
            return "Máximo $maxIntegerDigits enteros y $maxFractionDigits decimales"
        }
        return null
    }

    /**
     * Valida coordenadas GPS (-90..90 para latitud o -180..180 para longitud) permitiendo negativos.
     */
    fun validateCoordinate(
        raw: String,
        min: Double,
        max: Double,
        maxIntegerDigits: Int,
        maxFractionDigits: Int = 6,
        required: Boolean = false
    ): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            return if (required) "Campo obligatorio" else null
        }
        val bd = trimmed.toBigDecimalOrNull() ?: return "Coordenada inválida"
        if (bd < BigDecimal.valueOf(min) || bd > BigDecimal.valueOf(max)) {
            return "Debe estar entre ${min.toInt()} y ${max.toInt()}"
        }
        val plain = bd.abs().stripTrailingZeros().toPlainString()
        val parts = plain.split('.')
        val intDigits = parts[0].length
        val fracDigits = if (parts.size > 1) parts[1].length else 0
        if (intDigits > maxIntegerDigits || fracDigits > maxFractionDigits) {
            return "Máximo $maxIntegerDigits enteros y $maxFractionDigits decimales"
        }
        return null
    }

    /** Usuario requerido: 3 a 60 caracteres, solo letras, números, puntos, guiones y guion bajo. */
    fun validateUsername(raw: String): String? {
        val trimmed = raw.trim()
        return when {
            trimmed.isEmpty() -> "El username es obligatorio"
            trimmed.length < 3 || trimmed.length > 60 -> "Debe tener entre 3 y 60 caracteres"
            !USERNAME_REGEX.matches(trimmed) -> "Solo letras, números, puntos, guiones y _"
            else -> null
        }
    }

    /** Contraseña inicial de usuario nuevo: 8 a 100 caracteres (UsuarioCreateRequest). */
    fun validateNewPassword(raw: String): String? = when {
        raw.isBlank() -> "La contraseña es obligatoria"
        raw.length < 8 -> "Mínimo 8 caracteres"
        raw.length > 100 -> "Máximo 100 caracteres"
        else -> null
    }

    /** Teléfono opcional: si se captura, 10 a 15 dígitos con '+' inicial opcional. */
    fun validatePhone(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        return if (!PHONE_REGEX.matches(trimmed)) {
            "Teléfono inválido (10 a 15 dígitos, opcional +)"
        } else {
            null
        }
    }

    /** Estados productivos permitidos por el backend según el sexo del ejemplar. */
    fun allowedEstadosFor(sexo: Sexo): List<EstadoBovino> = when (sexo) {
        Sexo.MACHO -> listOf(
            EstadoBovino.ENGORDA,
            EstadoBovino.SEMENTAL,
            EstadoBovino.VENDIDO,
            EstadoBovino.BAJA
        )
        Sexo.HEMBRA -> listOf(
            EstadoBovino.VACIA,
            EstadoBovino.CARGADA,
            EstadoBovino.LACTANDO,
            EstadoBovino.ENGORDA,
            EstadoBovino.VENDIDO,
            EstadoBovino.BAJA
        )
    }

    fun defaultEstadoFor(sexo: Sexo): EstadoBovino =
        if (sexo == Sexo.MACHO) EstadoBovino.ENGORDA else EstadoBovino.VACIA
}
