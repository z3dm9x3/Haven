package com.zedmyx.haven.mood.data

import com.zedmyx.haven.mood.data.local.MoodDao
import com.zedmyx.haven.mood.data.local.MoodDefaultDataInitializer
import com.zedmyx.haven.mood.data.local.MoodWheelSlotWithEmotion
import com.zedmyx.haven.mood.data.local.entity.MoodEmotionEntity
import com.zedmyx.haven.mood.data.local.entity.MoodJournalEntryEntity
import kotlinx.coroutines.flow.Flow

class MoodRepository(
    private val moodDao: MoodDao
) {

    fun observeEmotions(): Flow<List<MoodEmotionEntity>> {
        return moodDao.observeEmotions()
    }

    fun observeActiveWheelSlots(
        userProfileId: Long = DEFAULT_USER_PROFILE_ID
    ): Flow<List<MoodWheelSlotWithEmotion>> {
        return moodDao.observeActiveWheelSlots(userProfileId)
    }

    fun observeJournalEntries(
        userProfileId: Long = DEFAULT_USER_PROFILE_ID
    ): Flow<List<MoodJournalEntryEntity>> {
        return moodDao.observeJournalEntries(userProfileId)
    }

    suspend fun initializeDefaultMoodDataIfNeeded() {
        MoodDefaultDataInitializer.initializeIfNeeded(moodDao)
    }

    suspend fun saveEmoValues(
        emoValues: Map<Long, Int>,
        userProfileId: Long = DEFAULT_USER_PROFILE_ID
    ) {
        val now = System.currentTimeMillis()

        val emotionsById = moodDao.getEmotionsOnce()
            .associateBy { emotion -> emotion.emotionId }

        emoValues
            .filter { entry -> entry.value > 0 }
            .forEach { entry ->
                val emotion = emotionsById[entry.key] ?: return@forEach

                val journalEntry = MoodJournalEntryEntity(
                    userProfileId = userProfileId,
                    createdAtMillis = now,
                    emotionId = emotion.emotionId,
                    emotionNameSnapshot = emotion.emotionName,
                    emotionColorHexSnapshot = emotion.emotionColorHex,
                    emotionValue = entry.value,
                    updatedAtMillis = now
                )

                moodDao.insertJournalEntry(journalEntry)
            }
    }

    suspend fun saveWheelSelection(
        slot: MoodWheelSlotWithEmotion,
        emotionValue: Int,
        userProfileId: Long = DEFAULT_USER_PROFILE_ID
    ) {
        val now = System.currentTimeMillis()

        val entry = MoodJournalEntryEntity(
            userProfileId = userProfileId,
            createdAtMillis = now,
            emotionId = slot.emotionId,
            emotionNameSnapshot = slot.emotionName,
            emotionColorHexSnapshot = slot.emotionColorHex,
            emotionValue = emotionValue,
            updatedAtMillis = now
        )

        moodDao.insertJournalEntry(entry)
    }

    suspend fun saveEmotionSelection(
        emotion: MoodEmotionEntity,
        emotionValue: Int,
        userProfileId: Long = DEFAULT_USER_PROFILE_ID
    ) {
        val now = System.currentTimeMillis()

        val entry = MoodJournalEntryEntity(
            userProfileId = userProfileId,
            createdAtMillis = now,
            emotionId = emotion.emotionId,
            emotionNameSnapshot = emotion.emotionName,
            emotionColorHexSnapshot = emotion.emotionColorHex,
            emotionValue = emotionValue,
            updatedAtMillis = now
        )

        moodDao.insertJournalEntry(entry)
    }

    companion object {
        const val DEFAULT_USER_PROFILE_ID = 1L
    }
}