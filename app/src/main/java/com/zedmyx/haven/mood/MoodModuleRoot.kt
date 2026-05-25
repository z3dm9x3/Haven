package com.zedmyx.haven.mood

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.zedmyx.haven.mood.data.MoodRepository
import com.zedmyx.haven.mood.data.local.HavenDatabaseProvider
import com.zedmyx.haven.mood.ui.navigation.MoodNavigationHost
import com.zedmyx.haven.mood.ui.shell.MoodScaffold

@Composable
fun MoodModuleRoot(
    moodScreenState: MutableState<MoodScreen>
) {
    val context = LocalContext.current
    val repository = remember {
        val database = HavenDatabaseProvider.getDatabase(context)
        MoodRepository(database.moodDao())
    }
    val journalSubmissions by repository
        .observeJournalSubmissions()
        .collectAsState(initial = emptyList())

    LaunchedEffect(repository) {
        repository.initializeDefaultMoodDataIfNeeded()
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
            moodRepository = repository,
            journalSubmissions = journalSubmissions,
            onMoodScreenChange = { nextMoodScreen ->
                moodScreen = nextMoodScreen
            },
            onMoodInDevelopment = {
                moodShowError("РІ СЂР°Р·СЂР°Р±РѕС‚РєРµ")
            },
            onMoodNoAnswer = {
                moodShowError("РЅРµС‚ РѕС‚РІРµС‚Р°")
            }
        )
    }
}

private fun moodScreenTitle(moodScreen: MoodScreen): String {
    return when (moodScreen) {
        MoodScreen.Home -> "Р“Р»Р°РІРЅР°СЏ"
        MoodScreen.Survey -> "РђРЅРєРµС‚Р°"
        MoodScreen.History -> "РСЃС‚РѕСЂРёСЏ"
        MoodScreen.Profile -> "РџСЂРѕС„РёР»СЊ"
    }
}
