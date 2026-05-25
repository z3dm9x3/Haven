package com.zedmyx.haven.mood.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.zedmyx.haven.mood.data.local.entity.MoodEmotionEntity
import com.zedmyx.haven.mood.data.local.entity.MoodJournalEntryEntity
import com.zedmyx.haven.mood.data.local.entity.MoodWheelSlotEntity

@Database(
    entities = [
        MoodEmotionEntity::class,
        MoodWheelSlotEntity::class,
        MoodJournalEntryEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class HavenDatabase : RoomDatabase() {
    abstract fun moodDao(): MoodDao
}
