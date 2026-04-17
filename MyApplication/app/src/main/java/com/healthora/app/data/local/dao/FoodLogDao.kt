package com.healthora.app.data.local.dao

// Room temporarily disabled due to KSP compatibility issues
/*
import androidx.room.*
import com.healthora.app.data.local.entity.FoodLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodLogDao {
    @Query("SELECT * FROM food_logs WHERE pendingDelete = 0 ORDER BY timestamp DESC")
    fun getAll(): Flow<List<FoodLogEntity>>
    
    @Query("SELECT * FROM food_logs WHERE id = :id")
    suspend fun getById(id: String): FoodLogEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: FoodLogEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<FoodLogEntity>)
    
    @Delete
    suspend fun delete(log: FoodLogEntity)
    
    @Query("DELETE FROM food_logs WHERE id = :id")
    suspend fun deleteById(id: String)
    
    @Query("SELECT * FROM food_logs WHERE isSynced = 0 AND pendingDelete = 0")
    suspend fun getUnsynced(): List<FoodLogEntity>
    
    @Query("UPDATE food_logs SET isSynced = 1, lastUpdated = :timestamp WHERE id = :id")
    suspend fun markSynced(id: String, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE food_logs SET pendingDelete = 1, isSynced = 0 WHERE id = :id")
    suspend fun markForDelete(id: String)
}
*/
