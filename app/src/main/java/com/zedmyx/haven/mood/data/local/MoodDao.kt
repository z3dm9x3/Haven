package com.zedmyx.haven.mood.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.zedmyx.haven.mood.data.local.entity.MoodEmotionEntity
import com.zedmyx.haven.mood.data.local.entity.MoodJournalEntryEntity
import com.zedmyx.haven.mood.data.local.entity.MoodWheelSlotEntity
import kotlinx.coroutines.flow.Flow

data class MoodWheelSlotWithEmotion(
    val slotId: Long,
    val userProfileId: Long,
    val emotionId: Long,
    val slotPosition: Int,
    val slotIsActive: Boolean,
    val emotionName: String,
    val emotionColorHex: String
)

@Dao
interface MoodDao {

    @Query(
        """
        SELECT *
        FROM mood_emotions
        WHERE emotionIsDeleted = 0
        ORDER BY emotionName ASC
        """
    )
    fun observeEmotions(): Flow<List<MoodEmotionEntity>>

    @Query(
        """
        SELECT
            s.slotId AS slotId,
            s.userProfileId AS userProfileId,
            s.emotionId AS emotionId,
            s.slotPosition AS slotPosition,
            s.slotIsActive AS slotIsActive,
            e.emotionName AS emotionName,
            e.emotionColorHex AS emotionColorHex
        FROM mood_wheel_slots AS s
        INNER JOIN mood_emotions AS e
            ON s.emotionId = e.emotionId
        WHERE s.userProfileId = :userProfileId
            AND s.slotIsActive = 1
            AND s.slotIsDeleted = 0
            AND e.emotionIsDeleted = 0
        ORDER BY s.slotPosition ASC
        """
    )
    fun observeActiveWheelSlots(userProfileId: Long): Flow<List<MoodWheelSlotWithEmotion>>

    @Query(
        """
        SELECT *
        FROM mood_journal_entries
        WHERE userProfileId = :userProfileId
            AND entryIsDeleted = 0
        ORDER BY createdAtMillis DESC
        """
    )
    fun observeJournalEntries(userProfileId: Long): Flow<List<MoodJournalEntryEntity>>

    @Query(
        """
        SELECT *
        FROM mood_emotions
        WHERE emotionId = :emotionId
            AND emotionIsDeleted = 0
        LIMIT 1
        """
    )
    suspend fun getEmotionById(emotionId: Long): MoodEmotionEntity?

    @Query("SELECT COUNT(*) FROM mood_emotions")
    suspend fun countEmotions(): Int

    @Query("SELECT COUNT(*) FROM mood_wheel_slots WHERE userProfileId = :userProfileId")
    suspend fun countWheelSlots(userProfileId: Long): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertEmotions(emotions: List<MoodEmotionEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWheelSlots(slots: List<MoodWheelSlotEntity>)

    @Query(
        """
        UPDATE mood_emotions
        SET emotionName = :emotionName,
            emotionColorHex = :emotionColorHex,
            updatedAtMillis = :updatedAtMillis
        WHERE emotionId = :emotionId
            AND emotionIsDeleted = 0
        """
    )
    suspend fun updateDefaultEmotion(
        emotionId: Long,
        emotionName: String,
        emotionColorHex: String,
        updatedAtMillis: Long
    )

    @Query(
        """
        UPDATE mood_journal_entries
        SET emotionNameSnapshot = :emotionName,
            emotionColorHexSnapshot = :emotionColorHex,
            updatedAtMillis = :updatedAtMillis
        WHERE emotionId = :emotionId
            AND entryIsDeleted = 0
        """
    )
    suspend fun updateJournalEntryEmotionSnapshots(
        emotionId: Long,
        emotionName: String,
        emotionColorHex: String,
        updatedAtMillis: Long
    )

    @Insert
    suspend fun insertJournalEntry(entry: MoodJournalEntryEntity): Long

    @Query("SELECT * FROM mood_emotions ORDER BY emotionid ASC")
    suspend fun getEmotionsOnce(): List<MoodEmotionEntity>
}
