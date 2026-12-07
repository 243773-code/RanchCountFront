package com.zeba.rancho.core.model

import com.squareup.moshi.Json

enum class Rol {
    @Json(name = "ROLE_OWNER")
    ROLE_OWNER,

    @Json(name = "ROLE_OPERATOR")
    ROLE_OPERATOR;

    val isOwner: Boolean get() = this == ROLE_OWNER

    val displayName: String
        get() = when (this) {
            ROLE_OWNER -> "Propietario"
            ROLE_OPERATOR -> "Operador"
        }
}

enum class Sexo {
    @Json(name = "MACHO")
    MACHO,

    @Json(name = "HEMBRA")
    HEMBRA;

    val displayName: String
        get() = when (this) {
            MACHO -> "Macho"
            HEMBRA -> "Hembra"
        }
}

enum class EstadoBovino {
    @Json(name = "VACIA")
    VACIA,

    @Json(name = "CARGADA")
    CARGADA,

    @Json(name = "LACTANDO")
    LACTANDO,

    @Json(name = "ENGORDA")
    ENGORDA,

    @Json(name = "SEMENTAL")
    SEMENTAL,

    @Json(name = "VENDIDO")
    VENDIDO,

    @Json(name = "BAJA")
    BAJA;

    val displayName: String
        get() = when (this) {
            VACIA -> "Vacía"
            CARGADA -> "Cargada"
            LACTANDO -> "Lactando"
            ENGORDA -> "Engorda"
            SEMENTAL -> "Semental"
            VENDIDO -> "Vendido"
            BAJA -> "Baja"
        }

    /** Estados en los que el animal sigue activo en el rancho. */
    val isActivo: Boolean get() = this != VENDIDO && this != BAJA
}
