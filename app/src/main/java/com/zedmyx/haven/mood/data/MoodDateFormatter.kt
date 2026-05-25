package com.zedmyx.haven.mood.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun makeMoodDateTimeText(): String {
    val moodFormatter = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    return moodFormatter.format(Date())
}