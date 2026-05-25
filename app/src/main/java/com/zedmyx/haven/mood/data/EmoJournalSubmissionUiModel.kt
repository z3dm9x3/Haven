package com.zedmyx.haven.mood.data

data class EmoJournalSubmissionUiModel(
    val createdAtMillis: Long,
    val dateText: String,
    val timeText: String,
    val values: List<EmoJournalValueUiModel>
)

data class EmoJournalValueUiModel(
    val emoId: Long,
    val name: String,
    val colorHex: String,
    val value: Int
)
