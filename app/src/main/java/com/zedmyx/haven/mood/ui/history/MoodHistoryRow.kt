package com.zedmyx.haven.mood.ui.history

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.zedmyx.haven.mood.data.EmoJournalSubmissionUiModel
import com.zedmyx.haven.mood.data.EmoJournalValueUiModel

@Composable
fun MoodHistoryRow(
    submission: EmoJournalSubmissionUiModel
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "${submission.dateText} ${submission.timeText}",
            color = Color(0xFF202020),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )

        if (submission.values.isEmpty()) {
            Text(
                text = "Нет значений",
                color = Color(0xFF6B7280),
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            submission.values.forEach { value ->
                MoodHistoryValueRow(value = value)
            }
        }
    }
}

@Composable
private fun MoodHistoryValueRow(
    value: EmoJournalValueUiModel
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(50))
                .background(value.colorHex.toMoodColor())
        )

        Text(
            text = value.name,
            color = Color(0xFF374151),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = "${value.value}/5",
            color = Color(0xFF6B7280),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun String.toMoodColor(): Color {
    return runCatching {
        Color(AndroidColor.parseColor(this))
    }.getOrDefault(Color.LightGray)
}
