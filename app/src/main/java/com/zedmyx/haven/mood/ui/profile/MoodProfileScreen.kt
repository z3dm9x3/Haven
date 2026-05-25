package com.zedmyx.haven.mood.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.zedmyx.haven.mood.data.EmoJournalSubmissionUiModel
import java.util.Locale

@Composable
fun MoodProfileScreen(
    journalSubmissions: List<EmoJournalSubmissionUiModel>
) {
    val moodEntryCount = journalSubmissions.size

    val allEmoValues = journalSubmissions.flatMap { submission ->
        submission.values
    }

    val moodAverage = if (allEmoValues.isEmpty()) {
        "вЂ”"
    } else {
        String.format(
            Locale.getDefault(),
            "%.1f",
            allEmoValues.map { emoValue -> emoValue.value }.average()
        )
    }

    val lastMoodEntry = journalSubmissions.firstOrNull()

    val lastMoodEntryText = if (lastMoodEntry == null) {
        "вЂ”"
    } else {
        "${lastMoodEntry.dateText} ${lastMoodEntry.timeText}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 24.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "РџСЂРѕС„РёР»СЊ",
            color = Color(0xFF202020),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(18.dp))

        MoodProfileCard(
            moodTitle = "Р—Р°РїРёСЃРµР№",
            moodValue = moodEntryCount.toString()
        )

        Spacer(modifier = Modifier.height(10.dp))

        MoodProfileCard(
            moodTitle = "РЎСЂРµРґРЅРµРµ Р·РЅР°С‡РµРЅРёРµ",
            moodValue = moodAverage
        )

        Spacer(modifier = Modifier.height(10.dp))

        MoodProfileCard(
            moodTitle = "РџРѕСЃР»РµРґРЅСЏСЏ Р·Р°РїРёСЃСЊ",
            moodValue = lastMoodEntryText
        )
    }
}

@Composable
private fun MoodProfileCard(
    moodTitle: String,
    moodValue: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Text(
            text = moodTitle,
            color = Color(0xFF6B7280),
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = moodValue,
            color = Color(0xFF2563EB),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Medium
        )
    }
}
