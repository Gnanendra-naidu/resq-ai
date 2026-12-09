package com.resqai.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.resqai.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): UserEntity?

    @Query("SELECT * FROM users")
    fun observeAll(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(users: List<UserEntity>)
}

@Dao
interface EmergencyContactDao {
    @Query("SELECT * FROM emergency_contacts WHERE userId = :userId")
    fun observeForUser(userId: String): Flow<List<EmergencyContactEntity>>

    @Query("SELECT * FROM emergency_contacts WHERE userId = :userId")
    suspend fun getForUser(userId: String): List<EmergencyContactEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(contact: EmergencyContactEntity)

    @Query("DELETE FROM emergency_contacts WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface IncidentDao {
    @Query("SELECT * FROM emergency_incidents ORDER BY reportedAtEpochMs DESC")
    fun observeAll(): Flow<List<EmergencyIncidentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<EmergencyIncidentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: EmergencyIncidentEntity)

    @Query("SELECT COUNT(*) FROM emergency_incidents")
    suspend fun count(): Int
}

@Dao
interface ReliefHubDao {
    @Query("SELECT * FROM relief_hubs ORDER BY name ASC")
    fun observeAll(): Flow<List<ReliefHubEntity>>

    @Query("SELECT * FROM relief_hubs WHERE isSavedOffline = 1")
    fun observeSavedOffline(): Flow<List<ReliefHubEntity>>

    @Query("SELECT * FROM relief_hubs WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ReliefHubEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ReliefHubEntity>)

    @Query("UPDATE relief_hubs SET isSavedOffline = :saved WHERE id = :hubId")
    suspend fun setOfflineSaved(hubId: String, saved: Boolean)

    @Query("UPDATE relief_hubs SET foodPackets = :food, waterLiters = :water, medicalKits = :medical, lastUpdatedEpochMs = :updatedAt WHERE id = :hubId")
    suspend fun updateSupplyTotals(hubId: String, food: Int, water: Int, medical: Int, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM relief_hubs")
    suspend fun count(): Int
}

@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory ORDER BY hubName ASC, category ASC")
    fun observeAll(): Flow<List<InventoryEntity>>

    @Query("SELECT * FROM inventory WHERE hubId = :hubId AND category = :category LIMIT 1")
    suspend fun findByHubAndCategory(hubId: String, category: String): InventoryEntity?

    @Query("SELECT * FROM inventory WHERE category = :category ORDER BY quantityAvailable DESC")
    suspend fun findByCategoryDesc(category: String): List<InventoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<InventoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: InventoryEntity)

    @Query("UPDATE inventory SET quantityAvailable = :newQty, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun updateQuantity(id: String, newQty: Int, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM inventory")
    suspend fun count(): Int
}

@Dao
interface SupplyRequestDao {
    @Query("SELECT * FROM supply_requests ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<SupplyRequestEntity>>

    @Query("SELECT * FROM supply_requests WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): SupplyRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(request: SupplyRequestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(requests: List<SupplyRequestEntity>)

    @Query("SELECT COUNT(*) FROM supply_requests")
    suspend fun count(): Int
}

@Dao
interface DeliveryDao {
    @Query("SELECT * FROM deliveries ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<DeliveryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(delivery: DeliveryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(deliveries: List<DeliveryEntity>)

    @Query("UPDATE deliveries SET status = :status, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM deliveries")
    suspend fun count(): Int
}

@Dao
interface SosAlertDao {
    @Query("SELECT * FROM sos_alerts ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<SosAlertEntity>>

    @Query("SELECT * FROM sos_alerts WHERE status != 'DELIVERED_ONLINE'")
    suspend fun getPending(): List<SosAlertEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(alert: SosAlertEntity)

    @Query("UPDATE sos_alerts SET status = :status, confirmedAtEpochMs = :confirmedAt WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, confirmedAt: Long?)
}

@Dao
interface MeshMessageDao {
    @Query("SELECT * FROM mesh_messages ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<MeshMessageEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM mesh_messages WHERE messageId = :messageId)")
    suspend fun exists(messageId: String): Boolean

    @Query("SELECT * FROM mesh_messages WHERE deliveryStatus IN ('QUEUED', 'FAILED_RETRY_SCHEDULED') AND isSimulated = 0")
    suspend fun getPendingRealMessages(): List<MeshMessageEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(message: MeshMessageEntity): Long

    @Query("UPDATE mesh_messages SET deliveryStatus = :status, retryCount = :retries WHERE messageId = :messageId")
    suspend fun updateDelivery(messageId: String, status: String, retries: Int)
}

@Dao
interface AgentActivityDao {
    @Query("SELECT * FROM agent_activity ORDER BY timestampEpochMs DESC LIMIT 100")
    fun observeRecent(): Flow<List<AgentActivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: AgentActivityEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<AgentActivityEntity>)

    @Query("SELECT COUNT(*) FROM agent_activity")
    suspend fun count(): Int
}

@Dao
interface AcademyDao {
    @Query("SELECT * FROM academy_resources ORDER BY category ASC, title ASC")
    fun observeResources(): Flow<List<AcademyResourceEntity>>

    @Query("SELECT * FROM hostel_safety_maps ORDER BY updatedAtEpochMs DESC")
    fun observeHostelMaps(): Flow<List<HostelSafetyMapEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResources(items: List<AcademyResourceEntity>)

    @Query("UPDATE academy_resources SET isDownloaded = :downloaded WHERE id = :id")
    suspend fun setDownloaded(id: String, downloaded: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHostelMap(map: HostelSafetyMapEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHostelMaps(maps: List<HostelSafetyMapEntity>)

    @Query("SELECT COUNT(*) FROM academy_resources")
    suspend fun resourceCount(): Int
}

@Dao
interface SavedLocationDao {
    @Query("SELECT * FROM saved_locations ORDER BY savedAtEpochMs DESC")
    fun observeAll(): Flow<List<SavedLocationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: SavedLocationEntity)

    @Query("DELETE FROM saved_locations WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface OfflineSyncDao {
    @Query("SELECT * FROM offline_sync_records ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<OfflineSyncRecordEntity>>

    @Query("SELECT * FROM offline_sync_records WHERE status = 'PENDING' ORDER BY createdAtEpochMs ASC")
    suspend fun getPending(): List<OfflineSyncRecordEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(record: OfflineSyncRecordEntity)

    @Query("UPDATE offline_sync_records SET status = :status, retryCount = :retries, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, retries: Int, updatedAt: Long)
}
