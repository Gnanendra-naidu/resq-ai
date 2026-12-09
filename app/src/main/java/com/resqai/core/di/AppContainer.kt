package com.resqai.core.di

import android.content.Context
import com.resqai.core.location.LocationTracker
import com.resqai.core.network.ConnectivityObserver
import com.resqai.data.local.DatabaseSeeder
import com.resqai.data.local.ResqDatabase
import com.resqai.data.local.SessionPreferences
import com.resqai.data.mesh.BleAndWifiMeshManager
import com.resqai.data.repository.ResqRepository
import com.resqai.data.sensors.CompassSensorManager
import com.resqai.domain.mesh.MeshSimulator100Nodes

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: ResqDatabase by lazy { ResqDatabase.getInstance(appContext) }
    val preferences: SessionPreferences by lazy { SessionPreferences(appContext) }
    val connectivityObserver: ConnectivityObserver by lazy { ConnectivityObserver(appContext) }
    val locationTracker: LocationTracker by lazy { LocationTracker(appContext) }
    val compassSensorManager: CompassSensorManager by lazy { CompassSensorManager(appContext) }
    val meshRadioManager: BleAndWifiMeshManager by lazy { BleAndWifiMeshManager(appContext) }
    val meshSimulator: MeshSimulator100Nodes by lazy { MeshSimulator100Nodes() }

    val repository: ResqRepository by lazy {
        ResqRepository(
            context = appContext,
            db = database,
            prefs = preferences,
            connectivity = connectivityObserver,
            meshRadio = meshRadioManager
        )
    }

    val seeder: DatabaseSeeder by lazy { DatabaseSeeder(database) }
}
