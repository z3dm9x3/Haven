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

        if (moodDao.countWheelSlots(DEFAULT_USER_PROFILE_ID) == 0) {
            moodDao.insertWheelSlots(createDefaultWheelSlots(now))
        }
    }

    private fun createDefaultEmotions(now: Long): List<MoodEmotionEntity> {
        return listOf(
            MoodEmotionEntity(
                emotionId = 1L,
                emotionName = "Радость",
                emotionColorHex = "#F6C453",
                emotionIsBase = true,
                createdAtMillis = now,
                updatedAtMillis = now
            ),
            MoodEmotionEntity(
                emotionId = 2L,
                emotionName = "Грусть",
                emotionColorHex = "#7D93B2",
                emotionIsBase = true,
                createdAtMillis = now,
                updatedAtMillis = now
            ),
            MoodEmotionEntity(
                emotionId = 3L,
                emotionName = "Агрессия",
                emotionColorHex = "#D85A5A",
                emotionIsBase = true,
                createdAtMillis = now,
                updatedAtMillis = now
            ),
            MoodEmotionEntity(
                emotionId = 4L,
                emotionName = "Усталость",
                emotionColorHex = "#8A86A3",
                emotionIsBase = true,
                createdAtMillis = now,
                updatedAtMillis = now
            ),
            MoodEmotionEntity(
                emotionId = 5L,
                emotionName = "Тревожность",
                emotionColorHex = "#A06CD5",
                emotionIsBase = true,
                createdAtMillis = now,
                updatedAtMillis = now
            ),
            MoodEmotionEntity(
                emotionId = 6L,
                emotionName = "Вдохновение",
                emotionColorHex = "#6FCF97",
                emotionIsBase = true,
                createdAtMillis = now,
                updatedAtMillis = now
            ),
            MoodEmotionEntity(
                emotionId = 7L,
                emotionName = "Спокойствие",
                emotionColorHex = "#8ECDF2",
                emotionIsBase = true,
                createdAtMillis = now,
                updatedAtMillis = now
            ),
            MoodEmotionEntity(
                emotionId = 8L,
                emotionName = "Пустота",
                emotionColorHex = "#C9CDD6",
                emotionIsBase = true,
                createdAtMillis = now,
                updatedAtMillis = now
            ),
            MoodEmotionEntity(
                emotionId = 9L,
                emotionName = "Интерес",
                emotionColorHex = "#F2D479",
                emotionIsBase = true,
                createdAtMillis = now,
                updatedAtMillis = now
            ),
            MoodEmotionEntity(
                emotionId = 10L,
                emotionName = "Перегруженность",
                emotionColorHex = "#6E7C91",
                emotionIsBase = true,
                createdAtMillis = now,
                updatedAtMillis = now
            ),
            MoodEmotionEntity(
                emotionId = 11L,
                emotionName = "Одиночество",
                emotionColorHex = "#9B8FB3",
                emotionIsBase = true,
                createdAtMillis = now,
                updatedAtMillis = now
            ),
            MoodEmotionEntity(
                emotionId = 12L,
                emotionName = "Лёгкость",
                emotionColorHex = "#B7E3D1",
                emotionIsBase = true,
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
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
}