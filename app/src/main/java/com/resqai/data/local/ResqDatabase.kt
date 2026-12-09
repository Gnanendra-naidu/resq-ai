package com.resqai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.resqai.data.local.dao.*
import com.resqai.data.local.entity.*

@Database(
    entities = [
        UserEntity::class,
        EmergencyContactEntity::class,
        EmergencyIncidentEntity::class,
        ReliefHubEntity::class,
        InventoryEntity::class,
        SupplyRequestEntity::class,
        DeliveryEntity::class,
        SosAlertEntity::class,
        MeshMessageEntity::class,
        AgentActivityEntity::class,
        AcademyResourceEntity::class,
        HostelSafetyMapEntity::class,
        SavedLocationEntity::class,
        OfflineSyncRecordEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class ResqDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun emergencyContactDao(): EmergencyContactDao
    abstract fun incidentDao(): IncidentDao
    abstract fun reliefHubDao(): ReliefHubDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun supplyRequestDao(): SupplyRequestDao
    abstract fun deliveryDao(): DeliveryDao
    abstract fun sosAlertDao(): SosAlertDao
    abstract fun meshMessageDao(): MeshMessageDao
    abstract fun agentActivityDao(): AgentActivityDao
    abstract fun academyDao(): AcademyDao
    abstract fun savedLocationDao(): SavedLocationDao
    abstract fun offlineSyncDao(): OfflineSyncDao

    companion object {
        @Volatile
        private var INSTANCE: ResqDatabase? = null

        fun getInstance(context: Context): ResqDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ResqDatabase::class.java,
                    "resq_ai_offline.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
