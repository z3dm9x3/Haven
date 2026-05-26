package com.zedmyx.haven.mood.data.local

import com.zedmyx.haven.mood.data.local.entity.MoodEmotionEntity
import com.zedmyx.haven.mood.data.local.entity.MoodWheelSlotEntity

object MoodDefaultDataInitializer {

    private const val DEFAULT_USER_PROFILE_ID = 1L

    suspend fun initializeIfNeeded(moodDao: MoodDao) {
        val now = System.currentTimeMillis()

        if (moodDao.countEmotions() == 0) {
            moodDao.insertEmotions(createDefaultEmotions(now))
        }

        repairDefaultEmotionNames(moodDao, now)

        if (moodDao.countWheelSlots(DEFAULT_USER_PROFILE_ID) == 0) {
            moodDao.insertWheelSlots(createDefaultWheelSlots(now))
        }
    }

    private suspend fun repairDefaultEmotionNames(
        moodDao: MoodDao,
        now: Long
    ) {
        defaultEmotionSpecs.forEach { emotion ->
            moodDao.updateDefaultEmotion(
                emotionId = emotion.emotionId,
                emotionName = emotion.name,
                emotionColorHex = emotion.colorHex,
                updatedAtMillis = now
            )
            moodDao.updateJournalEntryEmotionSnapshots(
                emotionId = emotion.emotionId,
                emotionName = emotion.name,
                emotionColorHex = emotion.colorHex,
                updatedAtMillis = now
            )
        }
    }

    private fun createDefaultEmotions(now: Long): List<MoodEmotionEntity> {
        return defaultEmotionSpecs.map { emotion ->
            MoodEmotionEntity(
                emotionId = emotion.emotionId,
                emotionName = emotion.name,
                emotionColorHex = emotion.colorHex,
                emotionIsBase = true,
                createdAtMillis = now,
                updatedAtMillis = now
            )
        }
    }

    private fun createDefaultWheelSlots(now: Long): List<MoodWheelSlotEntity> {
        return listOf(
            MoodWheelSlotEntity(
                userProfileId = DEFAULT_USER_PROFILE_ID,
                emotionId = 1L,
                slotPosition = 0,
                createdAtMillis = now,
                updatedAtMillis = now
            ),
            MoodWheelSlotEntity(
                userProfileId = DEFAULT_USER_PROFILE_ID,
                emotionId = 2L,
                slotPosition = 1,
                createdAtMillis = now,
                updatedAtMillis = now
            ),
            MoodWheelSlotEntity(
                userProfileId = DEFAULT_USER_PROFILE_ID,
                emotionId = 3L,
                slotPosition = 2,
                createdAtMillis = now,
                updatedAtMillis = now
            ),
            MoodWheelSlotEntity(
                userProfileId = DEFAULT_USER_PROFILE_ID,
                emotionId = 4L,
                slotPosition = 3,
                createdAtMillis = now,
                updatedAtMillis = now
            ),
            MoodWheelSlotEntity(
                userProfileId = DEFAULT_USER_PROFILE_ID,
                emotionId = 5L,
                slotPosition = 4,
                createdAtMillis = now,
                updatedAtMillis = now
            ),
            MoodWheelSlotEntity(
                userProfileId = DEFAULT_USER_PROFILE_ID,
                emotionId = 6L,
                slotPosition = 5,
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
    }

    private data class DefaultEmotionSpec(
        val emotionId: Long,
        val name: String,
        val colorHex: String
    )

    private val defaultEmotionSpecs = listOf(
        DefaultEmotionSpec(1L, "Радость", "#F6C453"),
        DefaultEmotionSpec(2L, "Грусть", "#7D93B2"),
        DefaultEmotionSpec(3L, "Агрессия", "#D85A5A"),
        DefaultEmotionSpec(4L, "Усталость", "#8A86A3"),
        DefaultEmotionSpec(5L, "Тревожность", "#A06CD5"),
        DefaultEmotionSpec(6L, "Вдохновение", "#6FCF97"),
        DefaultEmotionSpec(7L, "Спокойствие", "#8ECDF2"),
        DefaultEmotionSpec(8L, "Пустота", "#C9CDD6"),
        DefaultEmotionSpec(9L, "Интерес", "#F2D479"),
        DefaultEmotionSpec(10L, "Перегруженность", "#6E7C91"),
        DefaultEmotionSpec(11L, "Одиночество", "#9B8FB3"),
        DefaultEmotionSpec(12L, "Легкость", "#B7E3D1")
    )
}
