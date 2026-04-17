package com.healthora.app.repository

// Room Database temporarily disabled due to KSP compatibility issues
/*
import android.content.Context
import com.healthora.app.data.local.AppDatabase
import com.healthora.app.data.local.entity.MedicineEntity
import com.healthora.app.data.local.entity.SymptomLogEntity
import com.healthora.app.data.local.entity.VitalRecordEntity
import com.healthora.app.data.local.entity.FoodLogEntity
import com.healthora.app.data.local.entity.WellnessActivityEntity
import com.healthora.app.data.local.entity.UserInsightEntity
import com.healthora.app.data.sync.SyncManager
import com.healthora.app.model.Medicine
import com.healthora.app.model.SymptomLog
import com.healthora.app.model.VitalRecord
import com.healthora.app.model.FoodLog
import com.healthora.app.model.WellnessActivity
import com.healthora.app.model.UserInsight
import com.healthora.app.util.ConnectivityObserver
import kotlinx.coroutines.flow.*
import java.util.Date

class UnifiedRepository(
    private val context: Context,
    private val localDb: AppDatabase,
    private val firebaseRepo: RealtimeDatabaseRepository,
    private val syncManager: SyncManager,
    private val connectivityObserver: ConnectivityObserver
) {
    private val currentUserId: String?
        get() = firebaseRepo.getCurrentUserId()
    
    private val isOnline: Boolean
        get() = connectivityObserver.checkCurrentConnectivity()
    
    // ==================== MEDICINES ====================
    fun getMedicines(): Flow<List<Medicine>> {
        return localDb.medicineDao().getAll()
            .map { entities ->
                entities.map { it.toDomainModel() }
            }
            .onStart {
                // Sync on first collect if online
                if (isOnline) {
                    syncManager.syncMedicines()
                }
            }
    }
    
    suspend fun saveMedicine(medicine: Medicine): Result<Unit> {
        return try {
            val entity = medicine.toEntity(isSynced = false)
            localDb.medicineDao().insert(entity)
            
            if (isOnline) {
                syncManager.syncMedicines()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateMedicine(medicine: Medicine): Result<Unit> {
        return try {
            val entity = medicine.toEntity(isSynced = false)
            localDb.medicineDao().update(entity)
            
            if (isOnline) {
                firebaseRepo.updateMedicine(medicine)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun deleteMedicine(id: String): Result<Unit> {
        return try {
            localDb.medicineDao().markForDelete(id)
            
            if (isOnline) {
                syncManager.syncMedicines()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun markMedicineTaken(id: String): Result<Unit> {
        return try {
            val entity = localDb.medicineDao().getById(id)
            entity?.let {
                val updated = it.copy(isTaken = true, isMissed = false, isSynced = false)
                localDb.medicineDao().update(updated)
                
                if (isOnline) {
                    val medicine = updated.toDomainModel()
                    firebaseRepo.updateMedicine(medicine)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun markMedicineMissed(id: String): Result<Unit> {
        return try {
            val entity = localDb.medicineDao().getById(id)
            entity?.let {
                val updated = it.copy(isTaken = false, isMissed = true, isSynced = false)
                localDb.medicineDao().update(updated)
                
                if (isOnline) {
                    val medicine = updated.toDomainModel()
                    firebaseRepo.updateMedicine(medicine)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ==================== SYMPTOM LOGS ====================
    fun getSymptomLogs(): Flow<List<SymptomLog>> {
        return localDb.symptomLogDao().getAll()
            .map { entities: List<SymptomLogEntity> -> 
                entities.map { entity: SymptomLogEntity -> entity.toDomainModel() } 
            }
            .onStart {
                if (isOnline) {
                    try {
                        syncManager.syncSymptomLogs()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
    }
    
    suspend fun saveSymptomLog(log: SymptomLog): Result<Unit> {
        return try {
            val entity = log.toEntity(isSynced = false)
            localDb.symptomLogDao().insert(entity)
            
            if (isOnline) {
                firebaseRepo.saveSymptomLog(log)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun deleteSymptomLog(id: String): Result<Unit> {
        return try {
            localDb.symptomLogDao().markForDelete(id)
            if (isOnline) syncManager.syncSymptomLogs()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ==================== VITAL RECORDS ====================
    fun getVitalRecords(): Flow<List<VitalRecord>> {
        return localDb.vitalRecordDao().getAll()
            .map { entities: List<VitalRecordEntity> -> 
                entities.map { entity: VitalRecordEntity -> entity.toDomainModel() } 
            }
            .onStart {
                if (isOnline) {
                    try {
                        syncManager.syncVitalRecords()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
    }
    
    suspend fun saveVitalRecord(record: VitalRecord): Result<Unit> {
        return try {
            val entity = record.toEntity(isSynced = false)
            localDb.vitalRecordDao().insert(entity)
            
            if (isOnline) {
                firebaseRepo.saveVitalRecord(record)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun deleteVitalRecord(id: String): Result<Unit> {
        return try {
            localDb.vitalRecordDao().markForDelete(id)
            if (isOnline) syncManager.syncVitalRecords()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ==================== FOOD LOGS ====================
    fun getFoodLogs(): Flow<List<FoodLog>> {
        return localDb.foodLogDao().getAll()
            .map { entities -> entities.map { it.toDomainModel() } }
            .onStart {
                if (isOnline) {
                    try {
                        syncManager.syncFoodLogs()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
    }
    
    suspend fun saveFoodLog(log: FoodLog): Result<Unit> {
        return try {
            val entity = log.toEntity(isSynced = false)
            localDb.foodLogDao().insert(entity)
            
            if (isOnline) {
                firebaseRepo.saveFoodLog(log)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ==================== WELLNESS ACTIVITIES ====================
    fun getWellnessActivities(): Flow<List<WellnessActivity>> {
        return localDb.wellnessActivityDao().getAll()
            .map { entities -> entities.map { it.toDomainModel() } }
            .onStart {
                if (isOnline) {
                    try {
                        syncManager.syncWellnessActivities()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
    }
    
    suspend fun saveWellnessActivity(activity: WellnessActivity): Result<Unit> {
        return try {
            val entity = activity.toEntity(isSynced = false)
            localDb.wellnessActivityDao().insert(entity)
            
            if (isOnline) {
                firebaseRepo.saveWellnessActivity(activity)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ==================== USER INSIGHTS ====================
    fun getUserInsights(): Flow<List<UserInsight>> {
        return localDb.userInsightDao().getAll()
            .map { entities -> entities.map { it.toDomainModel() } }
            .onStart {
                if (isOnline) {
                    try {
                        syncManager.syncUserInsights()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
    }
    
    suspend fun markInsightAsRead(id: String): Result<Unit> {
        return try {
            localDb.userInsightDao().markAsRead(id)
            if (isOnline) {
                firebaseRepo.markInsightAsRead(id)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ==================== SYNC ALL ====================
    suspend fun syncAll(): Result<Unit> {
        return if (isOnline) {
            syncManager.syncAll()
        } else {
            Result.failure(Exception("No internet connection"))
        }
    }
    
    // ==================== ENTITY CONVERSIONS ====================
    private fun MedicineEntity.toDomainModel() = Medicine(
        id = id,
        name = name,
        dose = dose,
        timeLabel = timeLabel,
        timestamp = Date(timestamp),
        isTaken = isTaken,
        isMissed = isMissed
    )
    
    private fun Medicine.toEntity(isSynced: Boolean) = MedicineEntity(
        id = if (id.isEmpty()) java.util.UUID.randomUUID().toString() else id,
        name = name,
        dose = dose,
        timeLabel = timeLabel,
        timestamp = timestamp?.time ?: System.currentTimeMillis(),
        isTaken = isTaken,
        isMissed = isMissed,
        isSynced = isSynced
    )
    
    private fun SymptomLogEntity.toDomainModel(): SymptomLog = SymptomLog(
        id = this.id,
        date = this.date,
        feelDescription = this.feelDescription,
        painLevel = this.painLevel,
        stressLevel = this.stressLevel,
        mood = this.mood,
        energyLevel = this.energyLevel,
        timestamp = Date(this.timestamp)
    )
    
    private fun SymptomLog.toEntity(isSynced: Boolean): SymptomLogEntity = SymptomLogEntity(
        id = if (this.id.isEmpty()) java.util.UUID.randomUUID().toString() else this.id,
        date = this.date,
        feelDescription = this.feelDescription,
        painLevel = this.painLevel,
        stressLevel = this.stressLevel,
        mood = this.mood,
        energyLevel = this.energyLevel,
        timestamp = this.timestamp?.time ?: System.currentTimeMillis(),
        isSynced = isSynced
    )
    
    private fun VitalRecordEntity.toDomainModel(): VitalRecord = VitalRecord(
        id = this.id,
        date = this.date,
        sugarMgDl = this.sugarMgDl,
        bpSystolic = this.bpSystolic,
        bpDiastolic = this.bpDiastolic,
        heartRateBpm = this.heartRateBpm,
        timestamp = Date(this.timestamp)
    )
    
    private fun VitalRecord.toEntity(isSynced: Boolean): VitalRecordEntity = VitalRecordEntity(
        id = if (this.id.isEmpty()) java.util.UUID.randomUUID().toString() else this.id,
        date = this.date,
        sugarMgDl = this.sugarMgDl,
        bpSystolic = this.bpSystolic,
        bpDiastolic = this.bpDiastolic,
        heartRateBpm = this.heartRateBpm,
        timestamp = this.timestamp?.time ?: System.currentTimeMillis(),
        isSynced = isSynced
    )
    
    private fun FoodLogEntity.toDomainModel() = FoodLog(
        id = id,
        foodName = foodName,
        category = category,
        mealType = mealType,
        notes = notes,
        timestamp = timestamp
    )
    
    private fun FoodLog.toEntity(isSynced: Boolean) = FoodLogEntity(
        id = if (id.isEmpty()) java.util.UUID.randomUUID().toString() else id,
        foodName = foodName,
        category = category,
        mealType = mealType,
        notes = notes,
        timestamp = timestamp,
        isSynced = isSynced
    )
    
    private fun WellnessActivityEntity.toDomainModel() = WellnessActivity(
        id = id,
        emoji = emoji,
        title = title,
        desc = desc,
        category = category,
        colorHex = colorHex,
        durationMinutes = durationMinutes,
        completedAt = timestamp
    )
    
    private fun WellnessActivity.toEntity(isSynced: Boolean) = WellnessActivityEntity(
        id = if (id.isEmpty()) java.util.UUID.randomUUID().toString() else id,
        emoji = emoji,
        title = title,
        desc = desc,
        category = category,
        colorHex = colorHex,
        durationMinutes = durationMinutes,
        timestamp = completedAt,
        isSynced = isSynced
    )
    
    private fun UserInsightEntity.toDomainModel() = UserInsight(
        id = id,
        title = title,
        description = description,
        emoji = emoji,
        type = type,
        severity = severity,
        isRead = isRead,
        generatedAt = timestamp
    )
}
*/
