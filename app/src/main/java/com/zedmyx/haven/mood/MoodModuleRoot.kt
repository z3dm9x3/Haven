package com.zedmyx.haven.mood

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import com.zedmyx.haven.mood.data.EmoValue
import com.zedmyx.haven.mood.data.MoodEntry
import com.zedmyx.haven.mood.ui.navigation.MoodNavigationHost
import com.zedmyx.haven.mood.ui.shell.MoodScaffold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MoodModuleRoot(
    moodScreenState: MutableState<MoodScreen>
) {
    val moodEntries = remember {
        mutableStateListOf<MoodEntry>()
    }

    var moodScreen by moodScreenState
    var moodIsSettingsOpen by remember { mutableStateOf(false) }
    var moodErrorMessage by remember { mutableStateOf<String?>(null) }
    var moodErrorKey by remember { mutableStateOf(0) }

    fun moodShowError(moodMessage: String) {
        moodErrorMessage = moodMessage
        moodErrorKey += 1
    }

    MoodScaffold(
        moodTitle = moodScreenTitle(moodScreen),
        moodScreen = moodScreen,
        moodIsSettingsOpen = moodIsSettingsOpen,
        moodErrorMessage = moodErrorMessage,
        moodErrorKey = moodErrorKey,
        onMoodMenuClick = {
            moodIsSettingsOpen = true
        },
        onMoodHomeClick = {
            moodScreen = MoodScreen.Home
        },
        onMoodScreenChange = { nextMoodScreen ->
            moodScreen = nextMoodScreen
        },
        onMoodSettingsClose = {
            moodIsSettingsOpen = false
        },
        onMoodErrorFinished = { finishedMoodErrorKey ->
            if (finishedMoodErrorKey == moodErrorKey) {
                moodErrorMessage = null
            }
        }
    ) {
        MoodNavigationHost(
            moodScreen = moodScreen,
            moodEntries = moodEntries,
            onMoodScreenChange = { nextMoodScreen ->
                moodScreen = nextMoodScreen
            },
            onMoodSurveySubmit = { moodValue ->
                val moodEntry = MoodEntry(
                    date = makeCurrentMoodDate(),
                    time = makeCurrentMoodTime(),
                    emoValues = listOf(
                        EmoValue(
                            emoId = 1L,
                            value = moodValue
                        )
                    )
                )

                moodEntries.add(moodEntry)
                moodScreen = MoodScreen.History
            },
            onMoodInDevelopment = {
                moodShowError("в разработке")
            },
            onMoodNoAnswer = {
                moodShowError("нет ответа")
            }
        )
    }
}

private fun moodScreenTitle(moodScreen: MoodScreen): String {
    return when (moodScreen) {
        MoodScreen.Home -> "Главная"
        MoodScreen.Survey -> "Анкета"
        MoodScreen.History -> "История"
        MoodScreen.Profile -> "Профиль"
    }
}

private fun makeCurrentMoodDate(): String {
    return SimpleDateFormat("dd.MM", Locale.getDefault()).format(Date())
}

private fun makeCurrentMoodTime(): String {
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
}