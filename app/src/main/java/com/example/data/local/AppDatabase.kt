package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.ClientDao
import com.example.data.local.dao.ReminderDao
import com.example.data.local.dao.ServiceRecordDao
import com.example.data.local.dao.VehicleDao
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.ReminderEntity
import com.example.data.local.entity.ServiceRecordEntity
import com.example.data.local.entity.VehicleEntity

@Database(
    entities = [
        ClientEntity::class,
        VehicleEntity::class,
        ServiceRecordEntity::class,
        ReminderEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun clientDao(): ClientDao
    abstract fun vehicleDao(): VehicleDao
    abstract fun serviceRecordDao(): ServiceRecordDao
    abstract fun reminderDao(): ReminderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "autogiro_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
