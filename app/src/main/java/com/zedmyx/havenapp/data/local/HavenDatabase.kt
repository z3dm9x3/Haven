package com.zedmyx.havenapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        EmoList::class,
        Journal::class,
        JournalList::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class HavenDatabase : RoomDatabase() {
    abstract fun emoListDao(): EmoListDao
    abstract fun journalDao(): JournalDao

    companion object {
        @Volatile
        private var instance: HavenDatabase? = null

        fun getInstance(context: Context): HavenDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HavenDatabase::class.java,
                    "haven.db",
                ).build().also { instance = it }
            }
        }
    }
}
