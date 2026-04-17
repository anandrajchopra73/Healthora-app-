package com.healthora.app.data.local.dao

// Room temporarily disabled due to KSP compatibility issues
/*
import androidx.room.*
import com.healthora.app.data.local.entity.WellnessActivityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WellnessActivityDao {
    @Query("SELECT * FROM wellness_activities ORDER BY timestamp DESC")
    fun getAll(): Flow<List<WellnessActivityEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(activity: WellnessActivityEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(activities: List<WellnessActivityEntity>)
    
    @Delete
    suspend fun delete(activity: WellnessActivityEntity)
    
    @Query("SELECT * FROM wellness_activities WHERE isSynced = 0")
    suspend fun getUnsynced(): List<WellnessActivityEntity>
    
    @Query("UPDATE wellness_activities SET isSynced = 1, lastUpdated = :timestamp WHERE id = :id")
    suspend fun markSynced(id: String, timestamp: Long = System.currentTimeMillis())
}
*/
