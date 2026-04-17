package com.healthora.app.data.local.dao

// Room temporarily disabled due to KSP compatibility issues
/*
import androidx.room.*
import com.healthora.app.data.local.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles WHERE id = :id LIMIT 1")
    fun getById(id: String): Flow<UserProfileEntity?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: UserProfileEntity)
    
    @Update
    suspend fun update(profile: UserProfileEntity)
    
    @Query("UPDATE user_profiles SET isSynced = 1, lastUpdated = :timestamp WHERE id = :id")
    suspend fun markSynced(id: String, timestamp: Long = System.currentTimeMillis())
    
    @Query("SELECT * FROM user_profiles WHERE isSynced = 0")
    suspend fun getUnsynced(): List<UserProfileEntity>
}
*/
