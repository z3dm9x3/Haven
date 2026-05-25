package com.zedmyx.haven.mood.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "mood_journal_entries",
    foreignKeys = arrayOf(
        ForeignKey(
            entity = MoodEmotionEntity::class,
            parentColumns = arrayOf("emotionId"),
            childColumns = arrayOf("emotionId"),
            onDelete = ForeignKey.NO_ACTION
        )
    ),
    indices = arrayOf(
        Index(value = arrayOf("userProfileId")),
        Index(value = arrayOf("emotionId")),
        Index(value = arrayOf("createdAtMillis"))
    )
)
data class MoodJournalEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val entryId: Long = 0L,

    val userProfileId: Long = 1L,

    val createdAtMillis: Long,

    val emotionId: Long,
    val emotionNameSnapshot: String,
    val emotionColorHexSnapshot: String,

    val emotionValue: Int,

    val entryIsDeleted: Boolean = false,
    val updatedAtMillis: Long,
    val deletedAtMillis: Long? = null
)