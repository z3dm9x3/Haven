package com.zedmyx.haven.mood.ui.navigation

import androidx.compose.runtime.Composable
import com.zedmyx.haven.mood.MoodScreen
import com.zedmyx.haven.mood.data.EmoJournalSubmissionUiModel
import com.zedmyx.haven.mood.data.MoodRepository
import com.zedmyx.haven.mood.ui.history.MoodHistoryScreen
import com.zedmyx.haven.mood.ui.home.MoodHomeScreen
import com.zedmyx.haven.mood.ui.profile.MoodProfileScreen
import com.zedmyx.haven.mood.ui.survey.MoodSurveyScreen

@Composable
fun MoodNavigationHost(
    moodScreen: MoodScreen,
    moodRepository: MoodRepository,
    journalSubmissions: List<EmoJournalSubmissionUiModel>,
    onMoodScreenChange: (MoodScreen) -> Unit,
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
            moodRepository = moodRepository,
            onSurveyFinished = {
                onMoodScreenChange(MoodScreen.History)
            }
        )

        MoodScreen.History -> MoodHistoryScreen(
            journalSubmissions = journalSubmissions
        )

        MoodScreen.Profile -> MoodProfileScreen(
            journalSubmissions = journalSubmissions
        )
    }
}
