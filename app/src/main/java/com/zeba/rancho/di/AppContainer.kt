package com.zeba.rancho.di

import android.content.Context
import com.zeba.rancho.BuildConfig
import com.zeba.rancho.core.location.DeviceLocationProvider
import com.zeba.rancho.core.network.AuthApiService
import com.zeba.rancho.core.network.NetworkModule
import com.zeba.rancho.core.prefs.RanchPreferences
import com.zeba.rancho.core.repository.AuthRepository
import com.zeba.rancho.core.repository.AuthRepositoryImpl
import com.zeba.rancho.core.security.SessionManager
import com.zeba.rancho.feature.gestion.data.GestionApiService
import com.zeba.rancho.feature.gestion.data.GestionRepository
import com.zeba.rancho.feature.gestion.data.GestionRepositoryImpl
import com.zeba.rancho.feature.operaciones.data.OperacionesApiService
import com.zeba.rancho.feature.operaciones.data.OperacionesRepository
import com.zeba.rancho.feature.operaciones.data.OperacionesRepositoryImpl

class AppContainer(context: Context) {

    val sessionManager: SessionManager by lazy {
        SessionManager(context.applicationContext)
    }

    val ranchPreferences: RanchPreferences by lazy {
        RanchPreferences(context.applicationContext)
    }

    val deviceLocationProvider: DeviceLocationProvider by lazy {
        DeviceLocationProvider(context.applicationContext)
    }

    val networkModule: NetworkModule by lazy {
        NetworkModule(
            baseUrl = BuildConfig.API_BASE_URL,
            sessionManager = sessionManager,
            debug = BuildConfig.DEBUG
        )
    }

    val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(
            api = networkModule.create<AuthApiService>(),
            sessionManager = sessionManager
        )
    }

    val operacionesRepository: OperacionesRepository by lazy {
        OperacionesRepositoryImpl(networkModule.create<OperacionesApiService>())
    }

    val gestionRepository: GestionRepository by lazy {
        GestionRepositoryImpl(networkModule.create<GestionApiService>())
    }
}
