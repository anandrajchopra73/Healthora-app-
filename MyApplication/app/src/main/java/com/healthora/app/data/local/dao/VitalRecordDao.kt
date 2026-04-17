package com.healthora.app.data.local.dao

// Room temporarily disabled due to KSP compatibility issues
/*
import androidx.room.*
import com.healthora.app.data.local.entity.VitalRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VitalRecordDao {
    @Query("SELECT * FROM vital_records WHERE pendingDelete = 0 ORDER BY timestamp DESC")
    fun getAll(): Flow<List<VitalRecordEntity>>
    
    @Query("SELECT * FROM vital_records WHERE id = :id")
    suspend fun getById(id: String): VitalRecordEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: VitalRecordEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<VitalRecordEntity>)
    
    @Update
    suspend fun update(record: VitalRecordEntity)
    
    @Delete
    suspend fun delete(record: VitalRecordEntity)
    
    @Query("DELETE FROM vital_records WHERE id = :id")
    suspend fun deleteById(id: String)
    
    @Query("SELECT * FROM vital_records WHERE isSynced = 0 AND pendingDelete = 0")
    suspend fun getUnsynced(): List<VitalRecordEntity>
    
    @Query("SELECT * FROM vital_records WHERE pendingDelete = 1")
    suspend fun getPendingDeletes(): List<VitalRecordEntity>
    
    @Query("UPDATE vital_records SET isSynced = 1, lastUpdated = :timestamp WHERE id = :id")
    suspend fun markSynced(id: String, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE vital_records SET pendingDelete = 1, isSynced = 0 WHERE id = :id")
    suspend fun markForDelete(id: String)
    
    @Query("SELECT * FROM vital_records ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatest(): VitalRecordEntity?
}
*/
