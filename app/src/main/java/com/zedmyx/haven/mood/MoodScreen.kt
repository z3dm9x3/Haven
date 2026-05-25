package com.zedmyx.haven.mood

sealed interface MoodScreen {
    data object Home : MoodScreen
    data object Survey : MoodScreen
    data object History : MoodScreen
    data object Profile : MoodScreen
}