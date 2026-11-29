package com.personal.peritafield

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class PeritaFieldApp : Application(), Configuration.Provider {

    // Permite que los Workers reciban dependencias de Hilt. Requiere quitar el inicializador
    // por defecto de WorkManager en el manifiesto (ya incluido).
    @Inject lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()
}
