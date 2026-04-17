package com.healthora.app.data.local.dao

// Room temporarily disabled due to KSP compatibility issues
/*
import androidx.room.*
import com.healthora.app.data.local.entity.SymptomLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SymptomLogDao {
    @Query("SELECT * FROM symptom_logs WHERE pendingDelete = 0 ORDER BY timestamp DESC")
    fun getAll(): Flow<List<SymptomLogEntity>>
    
    @Query("SELECT * FROM symptom_logs WHERE id = :id")
    suspend fun getById(id: String): SymptomLogEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: SymptomLogEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<SymptomLogEntity>)
    
    @Update
    suspend fun update(log: SymptomLogEntity)
    
    @Delete
    suspend fun delete(log: SymptomLogEntity)
    
    @Query("DELETE FROM symptom_logs WHERE id = :id")
    suspend fun deleteById(id: String)
    
    @Query("SELECT * FROM symptom_logs WHERE isSynced = 0 AND pendingDelete = 0")
    suspend fun getUnsynced(): List<SymptomLogEntity>
    
    @Query("SELECT * FROM symptom_logs WHERE pendingDelete = 1")
    suspend fun getPendingDeletes(): List<SymptomLogEntity>
    
    @Query("UPDATE symptom_logs SET isSynced = 1, lastUpdated = :timestamp WHERE id = :id")
    suspend fun markSynced(id: String, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE symptom_logs SET pendingDelete = 1, isSynced = 0 WHERE id = :id")
    suspend fun markForDelete(id: String)
    
    @Query("SELECT * FROM symptom_logs WHERE date = :date LIMIT 1")
    suspend fun getByDate(date: String): SymptomLogEntity?
}
*/
