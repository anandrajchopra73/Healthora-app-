package com.healthora.app.data.local.dao

// Room temporarily disabled due to KSP compatibility issues
/*
import androidx.room.*
import com.healthora.app.data.local.entity.UserInsightEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserInsightDao {
    @Query("SELECT * FROM user_insights ORDER BY timestamp DESC")
    fun getAll(): Flow<List<UserInsightEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(insight: UserInsightEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(insights: List<UserInsightEntity>)
    
    @Update
    suspend fun update(insight: UserInsightEntity)
    
    @Delete
    suspend fun delete(insight: UserInsightEntity)
    
    @Query("UPDATE user_insights SET isRead = 1, isSynced = 0 WHERE id = :id")
    suspend fun markAsRead(id: String)
    
    @Query("SELECT * FROM user_insights WHERE isSynced = 0")
    suspend fun getUnsynced(): List<UserInsightEntity>
    
    @Query("UPDATE user_insights SET isSynced = 1, lastUpdated = :timestamp WHERE id = :id")
    suspend fun markSynced(id: String, timestamp: Long = System.currentTimeMillis())
}
*/
