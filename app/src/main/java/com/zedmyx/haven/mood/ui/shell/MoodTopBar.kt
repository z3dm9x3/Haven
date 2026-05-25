package com.zedmyx.haven.mood.ui.shell

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zedmyx.haven.mood.MoodScreen
@Composable
fun MoodTopBar(
    moodTitle: String,
    onMoodMenuClick: () -> Unit,
    onMoodHomeClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp)
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "☰",
                color = Color(0xFF2563EB),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier
                    .width(48.dp)
                    .clickable { onMoodMenuClick() },
                textAlign = TextAlign.Start
            )

            Text(
                text = moodTitle,
                color = Color(0xFF202020),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )

            Text(
                text = "⛵",
                color = Color(0xFF202020),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier
                    .width(48.dp)
                    .clickable { onMoodHomeClick() },
                textAlign = TextAlign.End
            )
        }

        HorizontalDivider(color = Color(0xFFE8E8E8))
    }
}