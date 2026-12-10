package com.example.scraper

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [HistoryEntity::class],
    version = 1,
    exportSchema = false
)

abstract class AppDatabase : RoomDatabase() {
    abstract fun historyDao() : Histort_DAO

    companion object{
        @Volatile
        private var instance : AppDatabase? = null

        fun getDatabase(context: Context) : AppDatabase{

            return instance?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "scraper_database"
                )
                    .build().also { instance = it }
            }
        }
    }
}


