package com.resqai

import android.app.Application
import com.resqai.core.di.AppContainer
import com.resqai.data.sync.SyncWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.maplibre.android.MapLibre

class ResqApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        MapLibre.getInstance(this)
        container = AppContainer(this)
        appScope.launch {
            container.seeder.seedIfEmpty()
        }
        SyncWorker.schedulePeriodic(this)
    }
}
