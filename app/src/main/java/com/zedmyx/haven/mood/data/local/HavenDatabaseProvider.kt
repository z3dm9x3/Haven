package com.zedmyx.haven.mood.data.local

import android.content.Context
import androidx.room.Room

object HavenDatabaseProvider {

    @Volatile
    private var database: HavenDatabase? = null

    fun getDatabase(context: Context): HavenDatabase {
        return database ?: synchronized(this) {
            database ?: Room.databaseBuilder(
                context.applicationContext,
                HavenDatabase::class.java,
                "haven_database.db"
            ).build().also { createdDatabase ->
                database = createdDatabase
            }
        }
    }
}