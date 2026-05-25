package com.zedmyx.haven.mood.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zedmyx.haven.mood.data.MoodEntry

@Composable
fun MoodHistoryRow(
    moodEntry: MoodEntry
) {
    val mainValue = moodEntry.emoValues.firstOrNull()?.value ?: 0

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${moodEntry.date} ${moodEntry.time}",
                color = Color(0xFF202020),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = makeEmoValuesText(moodEntry),
                color = Color(0xFF6B7280),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Text(
            text = moodEmoji(mainValue),
            style = MaterialTheme.typography.headlineMedium
        )
    }
}

private fun makeEmoValuesText(
    moodEntry: MoodEntry
): String {
    if (moodEntry.emoValues.isEmpty()) {
        return "Нет значений"
    }

    return moodEntry.emoValues.joinToString(separator = ", ") { emoValue ->
        "EmoID ${emoValue.emoId}: ${emoValue.value}/5"
    }
}

fun moodEmoji(moodValue: Int): String {
    return when (moodValue) {
        1 -> "😣"
        2 -> "😕"
        3 -> "😐"
        4 -> "🙂"
        5 -> "😄"
        else -> "?"
    }
}