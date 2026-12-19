package com.example.betterself.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.betterself.data.dao.JurnalDao
import com.example.betterself.data.entity.JurnalEntity

@Database(
    entities = [JurnalEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun jurnalDao(): JurnalDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "betterself_database"
                ).build().also { INSTANCE = it }
            }
    }
}