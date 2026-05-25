package com.zedmyx.haven.mood.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "mood_wheel_slots",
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
        Index(value = arrayOf("slotPosition"))
    )
)
data class MoodWheelSlotEntity(
    @PrimaryKey(autoGenerate = true)
    val slotId: Long = 0L,

    val userProfileId: Long = 1L,

    val emotionId: Long,
    val slotPosition: Int,

    val slotIsActive: Boolean = true,
    val slotIsDeleted: Boolean = false,

    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val deletedAtMillis: Long? = null
)