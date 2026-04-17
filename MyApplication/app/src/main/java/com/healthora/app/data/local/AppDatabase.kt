package com.healthora.app.data.local

// Room Database temporarily disabled due to KSP compatibility issues
/*
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.healthora.app.data.local.dao.*
import com.healthora.app.data.local.entity.*

@Database(
    entities = [
        MedicineEntity::class,
        SymptomLogEntity::class,
        VitalRecordEntity::class,
        UserProfileEntity::class,
        FoodLogEntity::class,
        WellnessActivityEntity::class,
        UserInsightEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun medicineDao(): MedicineDao
    abstract fun symptomLogDao(): SymptomLogDao
    abstract fun vitalRecordDao(): VitalRecordDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun foodLogDao(): FoodLogDao
    abstract fun wellnessActivityDao(): WellnessActivityDao
    abstract fun userInsightDao(): UserInsightDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "healthora_database"
                )
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries() // Temporary for stability
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
*/
