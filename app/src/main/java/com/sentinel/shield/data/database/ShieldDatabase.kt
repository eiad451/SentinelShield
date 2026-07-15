package com.sentinel.shield.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.sentinel.shield.data.model.ScannedApp
import com.sentinel.shield.data.model.ThreatLog
import com.sentinel.shield.data.model.ShieldStats

@Database(
    entities = [ScannedApp::class, ThreatLog::class, ShieldStats::class],
    version = 1,
    exportSchema = false
)
abstract class ShieldDatabase : RoomDatabase() {
    abstract fun shieldDao(): ShieldDao

    companion object {
        @Volatile private var INSTANCE: ShieldDatabase? = null

        fun getInstance(context: Context): ShieldDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ShieldDatabase::class.java,
                    "sentinel_shield.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
