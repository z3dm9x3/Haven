package com.zedmyx.haven.mood.ui.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zedmyx.haven.mood.MoodScreen

@Composable
fun MoodBottomBar(
    moodScreen: MoodScreen,
    onMoodScreenChange: (MoodScreen) -> Unit
) {
    val moodLeftScreen: MoodScreen
    val moodLeftTitle: String
    val moodRightScreen: MoodScreen
    val moodRightTitle: String

    when (moodScreen) {
        MoodScreen.Home,
        MoodScreen.Profile -> {
            moodLeftScreen = MoodScreen.Survey
            moodLeftTitle = "Настроение"
            moodRightScreen = MoodScreen.Profile
            moodRightTitle = "Профиль"
        }

        MoodScreen.Survey,
        MoodScreen.History -> {
            moodLeftScreen = MoodScreen.Survey
            moodLeftTitle = "Настроение"
            moodRightScreen = MoodScreen.History
            moodRightTitle = "история"
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFF1F5F9))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        MoodBottomTabButton(
            moodText = moodLeftTitle,
            moodSelected = moodScreen == moodLeftScreen,
            onMoodClick = {
                onMoodScreenChange(moodLeftScreen)
            },
            modifier = Modifier.weight(1f)
        )

        MoodBottomTabButton(
            moodText = moodRightTitle,
            moodSelected = moodScreen == moodRightScreen,
            onMoodClick = {
                onMoodScreenChange(moodRightScreen)
            },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MoodBottomTabButton(
    moodText: String,
    moodSelected: Boolean,
    onMoodClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TextButton(
        onClick = onMoodClick,
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (moodSelected) Color.White else Color.Transparent),
        colors = ButtonDefaults.textButtonColors(
            contentColor = if (moodSelected) Color(0xFF2563EB) else Color(0xFF64748B)
        )
    ) {
        Text(
            text = moodText,
            fontWeight = if (moodSelected) FontWeight.Medium else FontWeight.Normal
        )
    }
}
