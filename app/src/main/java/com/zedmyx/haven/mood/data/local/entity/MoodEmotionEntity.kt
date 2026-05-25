package com.zedmyx.haven.mood.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mood_emotions")
data class MoodEmotionEntity(
    @PrimaryKey(autoGenerate = true)
    val emotionId: Long = 0L,

    val emotionName: String,
    val emotionColorHex: String,

    val emotionIsBase: Boolean = false,
    val emotionIsDeleted: Boolean = false,

    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val deletedAtMillis: Long? = null
)