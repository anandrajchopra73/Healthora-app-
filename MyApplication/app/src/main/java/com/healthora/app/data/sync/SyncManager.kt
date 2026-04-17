package com.healthora.app.data.sync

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
import com.healthora.app.model.Medicine
import com.healthora.app.model.SymptomLog
import com.healthora.app.model.VitalRecord
import com.healthora.app.model.FoodLog
import com.healthora.app.model.WellnessActivity
import com.healthora.app.model.UserInsight
import com.healthora.app.repository.RealtimeDatabaseRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull

class SyncManager(
    private val context: Context,
    private val localDb: AppDatabase,
    private val firebaseRepo: RealtimeDatabaseRepository
) {
    
    suspend fun syncAll(): Result<Unit> {
        return try {
            syncMedicines()
            syncSymptomLogs()
            syncVitalRecords()
            syncFoodLogs()
            syncWellnessActivities()
            syncUserInsights()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun syncMedicines(): Result<Unit> {
        return try {
            // Push local changes to Firebase
            val unsynced = localDb.medicineDao().getUnsynced()
            unsynced.forEach { entity ->
                val medicine = entity.toDomainModel()
                firebaseRepo.saveMedicine(medicine).onSuccess {
                    localDb.medicineDao().markSynced(entity.id)
                }
            }
            
            // Delete pending items
            val pendingDeletes = localDb.medicineDao().getPendingDeletes()
            pendingDeletes.forEach { entity ->
                firebaseRepo.deleteMedicine(entity.id).onSuccess {
                    localDb.medicineDao().deleteById(entity.id)
                }
            }
            
            // Pull from Firebase and merge
            firebaseRepo.getMedicines().firstOrNull()?.let { remoteList ->
                val entities = remoteList.map { it.toEntity(isSynced = true) }
                localDb.medicineDao().insertAll(entities)
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun syncSymptomLogs(): Result<Unit> {
        return try {
            val unsynced = localDb.symptomLogDao().getUnsynced()
            unsynced.forEach { entity ->
                val log = entity.toDomainModel()
                firebaseRepo.saveSymptomLog(log).onSuccess {
                    localDb.symptomLogDao().markSynced(entity.id)
                }
            }
            
            val pendingDeletes = localDb.symptomLogDao().getPendingDeletes()
            pendingDeletes.forEach { entity ->
                firebaseRepo.deleteSymptomLog(entity.id)
                localDb.symptomLogDao().deleteById(entity.id)
            }
            
            firebaseRepo.getSymptomLogs().firstOrNull()?.let { remoteList ->
                val entities = remoteList.map { it.toEntity(isSynced = true) }
                localDb.symptomLogDao().insertAll(entities)
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun syncVitalRecords(): Result<Unit> {
        return try {
            val unsynced = localDb.vitalRecordDao().getUnsynced()
            unsynced.forEach { entity ->
                val record = entity.toDomainModel()
                firebaseRepo.saveVitalRecord(record).onSuccess {
                    localDb.vitalRecordDao().markSynced(entity.id)
                }
            }
            
            val pendingDeletes = localDb.vitalRecordDao().getPendingDeletes()
            pendingDeletes.forEach { entity ->
                firebaseRepo.deleteVitalRecord(entity.id)
                localDb.vitalRecordDao().deleteById(entity.id)
            }
            
            firebaseRepo.getVitalRecords().firstOrNull()?.let { remoteList ->
                val entities = remoteList.map { it.toEntity(isSynced = true) }
                localDb.vitalRecordDao().insertAll(entities)
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun syncFoodLogs(): Result<Unit> {
        return try {
            val unsynced = localDb.foodLogDao().getUnsynced()
            unsynced.forEach { entity ->
                val log = entity.toDomainModel()
                firebaseRepo.saveFoodLog(log).onSuccess {
                    localDb.foodLogDao().markSynced(entity.id)
                }
            }
            
            firebaseRepo.getFoodLogs().firstOrNull()?.let { remoteList ->
                val entities = remoteList.map { it.toEntity(isSynced = true) }
                localDb.foodLogDao().insertAll(entities)
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun syncWellnessActivities(): Result<Unit> {
        return try {
            val unsynced = localDb.wellnessActivityDao().getUnsynced()
            unsynced.forEach { entity ->
                val activity = entity.toDomainModel()
                firebaseRepo.saveWellnessActivity(activity).onSuccess {
                    localDb.wellnessActivityDao().markSynced(entity.id)
                }
            }
            
            firebaseRepo.getWellnessActivities().firstOrNull()?.let { remoteList ->
                val entities = remoteList.map { it.toEntity(isSynced = true) }
                localDb.wellnessActivityDao().insertAll(entities)
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun syncUserInsights(): Result<Unit> {
        return try {
            val unsynced = localDb.userInsightDao().getUnsynced()
            unsynced.forEach { entity ->
                val insight = entity.toDomainModel()
                firebaseRepo.saveUserInsight(insight).onSuccess {
                    localDb.userInsightDao().markSynced(entity.id)
                }
            }
            
            firebaseRepo.getUserInsights().firstOrNull()?.let { remoteList ->
                val entities = remoteList.map { it.toEntity(isSynced = true) }
                localDb.userInsightDao().insertAll(entities)
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Extension functions for entity <-> model conversion
    private fun MedicineEntity.toDomainModel() = com.healthora.app.model.Medicine(
        id = id,
        name = name,
        dose = dose,
        timeLabel = timeLabel,
        timestamp = java.util.Date(timestamp),
        isTaken = isTaken,
        isMissed = isMissed
    )
    
    private fun com.healthora.app.model.Medicine.toEntity(isSynced: Boolean) = MedicineEntity(
        id = this.id,
        name = name,
        dose = dose,
        timeLabel = timeLabel,
        timestamp = this.timestamp?.time ?: System.currentTimeMillis(),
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
        timestamp = java.util.Date(this.timestamp)
    )
    
    private fun SymptomLog.toEntity(isSynced: Boolean): SymptomLogEntity = SymptomLogEntity(
        id = this.id,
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
        timestamp = java.util.Date(this.timestamp)
    )
    
    private fun VitalRecord.toEntity(isSynced: Boolean): VitalRecordEntity = VitalRecordEntity(
        id = this.id,
        date = this.date,
        sugarMgDl = this.sugarMgDl,
        bpSystolic = this.bpSystolic,
        bpDiastolic = this.bpDiastolic,
        heartRateBpm = this.heartRateBpm,
        timestamp = this.timestamp?.time ?: System.currentTimeMillis(),
        isSynced = isSynced
    )
    
    private fun FoodLogEntity.toDomainModel() = com.healthora.app.model.FoodLog(
        id = id,
        foodName = foodName,
        category = category,
        mealType = mealType,
        notes = notes,
        timestamp = timestamp
    )
    
    private fun com.healthora.app.model.FoodLog.toEntity(isSynced: Boolean) = FoodLogEntity(
        id = this.id,
        foodName = foodName,
        category = category,
        mealType = mealType,
        notes = notes,
        timestamp = timestamp,
        isSynced = isSynced
    )
    
    private fun WellnessActivityEntity.toDomainModel() = com.healthora.app.model.WellnessActivity(
        id = this.id,
        emoji = emoji,
        title = title,
        desc = desc,
        category = category,
        colorHex = colorHex,
        durationMinutes = durationMinutes,
        completedAt = timestamp
    )
    
    private fun com.healthora.app.model.WellnessActivity.toEntity(isSynced: Boolean) = WellnessActivityEntity(
        id = this.id,
        emoji = emoji,
        title = title,
        desc = desc,
        category = category,
        colorHex = colorHex,
        durationMinutes = durationMinutes,
        timestamp = completedAt,
        isSynced = isSynced
    )
    
    private fun UserInsightEntity.toDomainModel() = com.healthora.app.model.UserInsight(
        id = this.id,
        title = title,
        description = description,
        emoji = emoji,
        type = type,
        severity = severity,
        isRead = isRead,
        generatedAt = timestamp
    )
    
    private fun com.healthora.app.model.UserInsight.toEntity(isSynced: Boolean) = UserInsightEntity(
        id = this.id,
        title = title,
        description = description,
        emoji = emoji,
        type = type,
        severity = severity,
        isRead = isRead,
        timestamp = generatedAt,
        isSynced = isSynced
    )
}
*/
