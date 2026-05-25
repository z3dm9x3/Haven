package com.zedmyx.haven.mood.data

data class MoodEntry(
    val date: String,
    val time: String,
    val emoValues: List<EmoValue>
)