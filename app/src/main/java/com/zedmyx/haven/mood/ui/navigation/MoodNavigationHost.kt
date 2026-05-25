package com.zedmyx.haven.mood.ui.navigation

import androidx.compose.runtime.Composable
import com.zedmyx.haven.mood.MoodScreen
import com.zedmyx.haven.mood.data.MoodEntry
import com.zedmyx.haven.mood.ui.history.MoodHistoryScreen
import com.zedmyx.haven.mood.ui.home.MoodHomeScreen
import com.zedmyx.haven.mood.ui.profile.MoodProfileScreen
import com.zedmyx.haven.mood.ui.survey.MoodSurveyScreen

@Composable
fun MoodNavigationHost(
    moodScreen: MoodScreen,
    moodEntries: List<MoodEntry>,
    onMoodScreenChange: (MoodScreen) -> Unit,
    onMoodSurveySubmit: (Int) -> Unit,
    onMoodInDevelopment: () -> Unit,
    onMoodNoAnswer: () -> Unit
) {
    when (moodScreen) {
        MoodScreen.Home -> MoodHomeScreen(
            onMoodClick = {
                onMoodScreenChange(MoodScreen.Survey)
            },
            onMoodInDevelopment = onMoodInDevelopment,
            onMoodNoAnswer = onMoodNoAnswer
        )

        MoodScreen.Survey -> MoodSurveyScreen(
            onSurveyFinished = {
                onMoodScreenChange(MoodScreen.History)
            }
        )

        MoodScreen.History -> MoodHistoryScreen(
            moodEntries = moodEntries
        )

        MoodScreen.Profile -> MoodProfileScreen(
            moodEntries = moodEntries
        )
    }
}