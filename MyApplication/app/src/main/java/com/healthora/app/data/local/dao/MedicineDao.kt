package com.healthora.app.data.local.dao

// Room temporarily disabled due to KSP compatibility issues
/*
import androidx.room.*
import com.healthora.app.data.local.entity.MedicineEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineDao {
    @Query("SELECT * FROM medicines WHERE pendingDelete = 0 ORDER BY timeLabel")
    fun getAll(): Flow<List<MedicineEntity>>
    
    @Query("SELECT * FROM medicines WHERE id = :id")
    suspend fun getById(id: String): MedicineEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(medicine: MedicineEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(medicines: List<MedicineEntity>)
    
    @Update
    suspend fun update(medicine: MedicineEntity)
    
    @Delete
    suspend fun delete(medicine: MedicineEntity)
    
    @Query("DELETE FROM medicines WHERE id = :id")
    suspend fun deleteById(id: String)
    
    @Query("SELECT * FROM medicines WHERE isSynced = 0 AND pendingDelete = 0")
    suspend fun getUnsynced(): List<MedicineEntity>
    
    @Query("SELECT * FROM medicines WHERE pendingDelete = 1")
    suspend fun getPendingDeletes(): List<MedicineEntity>
    
    @Query("UPDATE medicines SET isSynced = 1, lastUpdated = :timestamp WHERE id = :id")
    suspend fun markSynced(id: String, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE medicines SET pendingDelete = 1, isSynced = 0 WHERE id = :id")
    suspend fun markForDelete(id: String)
    
    @Query("SELECT COUNT(*) FROM medicines WHERE pendingDelete = 0")
    suspend fun getCount(): Int
}
*/
