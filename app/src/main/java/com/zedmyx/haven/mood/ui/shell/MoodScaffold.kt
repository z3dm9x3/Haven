package com.zedmyx.haven.mood.ui.shell

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.zedmyx.haven.mood.ui.feedback.MoodErrorToastHost
import com.zedmyx.haven.mood.ui.settings.MoodSettingsOverlay
import com.zedmyx.haven.mood.MoodScreen
@Composable
fun MoodScaffold(
    moodTitle: String,
    moodScreen: MoodScreen,
    moodIsSettingsOpen: Boolean,
    moodErrorMessage: String?,
    moodErrorKey: Int,
    onMoodMenuClick: () -> Unit,
    onMoodHomeClick: () -> Unit,
    onMoodScreenChange: (MoodScreen) -> Unit,
    onMoodSettingsClose: () -> Unit,
    onMoodErrorFinished: (Int) -> Unit,
    moodContent: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFFAFAFA)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                MoodTopBar(
                    moodTitle = moodTitle,
                    onMoodMenuClick = onMoodMenuClick,
                    onMoodHomeClick = onMoodHomeClick
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    moodContent()
                }

                MoodBottomBar(
                    moodScreen = moodScreen,
                    onMoodScreenChange = onMoodScreenChange
                )

                Spacer(modifier = Modifier.height(20.dp))
            }

            MoodErrorToastHost(
                moodMessage = moodErrorMessage,
                moodToastKey = moodErrorKey,
                onMoodFinished = onMoodErrorFinished,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 92.dp)
            )

            if (moodIsSettingsOpen) {
                MoodSettingsOverlay(
                    onMoodClose = onMoodSettingsClose
                )
            }
        }
    }
}