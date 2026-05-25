package com.zedmyx.haven.mood.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zedmyx.haven.mood.data.EmoJournalSubmissionUiModel

@Composable
fun MoodHistoryScreen(
    journalSubmissions: List<EmoJournalSubmissionUiModel>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 24.dp)
    ) {
        Text(
            text = "РќР°Р±Р»СЋРґРµРЅРёСЏ",
            color = Color(0xFF202020),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(18.dp))

        if (journalSubmissions.isEmpty()) {
            Text(
                text = "РџРѕРєР° РЅРµС‚ Р·Р°РїРёСЃРµР№",
                color = Color(0xFF6B7280),
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = journalSubmissions,
                    key = { submission -> submission.createdAtMillis }
                ) { submission ->
                    MoodHistoryRow(submission = submission)
                }
            }
        }
    }
}
