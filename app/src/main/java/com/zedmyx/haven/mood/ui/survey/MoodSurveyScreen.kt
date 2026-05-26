package com.zedmyx.haven.mood.ui.survey

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.zedmyx.haven.mood.data.MoodRepository
import com.zedmyx.haven.mood.data.local.HavenDatabaseProvider
import com.zedmyx.haven.mood.ui.survey.wheel.MoodWheelSelector
import com.zedmyx.haven.mood.ui.survey.wheel.MoodWheelUiSlot
import kotlinx.coroutines.launch

@Composable
fun MoodSurveyScreen(
    modifier: Modifier = Modifier,
    moodRepository: MoodRepository? = null,
    onSurveyFinished: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val defaultRepository = remember {
        val database = HavenDatabaseProvider.getDatabase(context)
        MoodRepository(database.moodDao())
    }
    val repository = moodRepository ?: defaultRepository

    LaunchedEffect(repository) {
        repository.initializeDefaultMoodDataIfNeeded()
    }

    val wheelSlots by repository
        .observeActiveWheelSlots()
        .collectAsState(initial = emptyList())

    val allEmotions by repository
        .observeEmotions()
        .collectAsState(initial = emptyList())

    var draftValues by remember { mutableStateOf<Map<Long, Int>>(emptyMap()) }
    var expandedExtraEmotionId by remember { mutableStateOf<Long?>(null) }
    var isWheelInteractionActive by remember { mutableStateOf(false) }

    val activeEmotionIds = wheelSlots.map { slot -> slot.emotionId }.toSet()

    val extraEmotions = allEmotions
        .filter { emotion -> emotion.emotionId !in activeEmotionIds }

    val canSubmit = draftValues.any { entry -> entry.value > 0 }

    val wheelUiSlots = wheelSlots.mapIndexed { index, slot ->
        MoodWheelUiSlot(
            emotionId = slot.emotionId,
            title = slot.emotionName.toWheelMoodTitle(),
            color = slot.emotionColorHex.toMoodColor(alpha = 1f),
            position = index
        )
    }

    val extraUiItems = extraEmotions.map { emotion ->
        ExtraMoodUiItem(
            emotionId = emotion.emotionId,
            title = emotion.emotionName.toExtraMoodTitle(),
            color = emotion.emotionColorHex.toMoodColor(alpha = 1f)
        )
    }

    fun putDraftValue(emotionId: Long, value: Int) {
        draftValues = if (value <= 0) {
            draftValues - emotionId
        } else {
            draftValues + (emotionId to value)
        }
    }

    fun clearDraft() {
        draftValues = emptyMap()
        expandedExtraEmotionId = null
        isWheelInteractionActive = false
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        val wheelSize = maxHeight * 0.46f
        val bottomButtonAreaHeight = 80.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = bottomButtonAreaHeight),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            if (wheelSlots.isEmpty()) {
                Text(
                    text = "Загружаем колесо...",
                    modifier = Modifier.padding(top = 24.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                MoodWheelSelector(
                    slots = wheelUiSlots,
                    selectedValues = draftValues,
                    onSelectionChanged = {},
                    onSelectionConfirmed = { selection ->
                        putDraftValue(
                            emotionId = selection.emotionId,
                            value = selection.intensity
                        )
                        expandedExtraEmotionId = null
                    },
                    onInteractionActiveChanged = { isActive ->
                        isWheelInteractionActive = isActive
                    },
                    modifier = Modifier
                        .size(wheelSize)
                        .aspectRatio(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            ExtraMoodGrid(
                items = extraUiItems,
                selectedValues = draftValues,
                selectedEmotionId = expandedExtraEmotionId,
                enabled = !isWheelInteractionActive,
                onMoodClick = { emotionId ->
                    expandedExtraEmotionId =
                        if (expandedExtraEmotionId == emotionId) null else emotionId
                },
                onValueSelected = { emotionId, value ->
                    putDraftValue(
                        emotionId = emotionId,
                        value = value
                    )
                    expandedExtraEmotionId = null
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Button(
            onClick = {
                val valuesToSave = draftValues.filter { entry ->
                    entry.value > 0
                }

                coroutineScope.launch {
                    repository.saveEmoValues(
                        emoValues = valuesToSave
                    )

                    clearDraft()
                    onSurveyFinished()
                }
            },
            enabled = canSubmit && !isWheelInteractionActive,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2563EB),
                contentColor = Color.White,
                disabledContainerColor = Color(0xFFE5E7EB),
                disabledContentColor = Color(0xFF9CA3AF)
            ),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 14.dp)
                .height(52.dp)
        ) {
            Text(text = "Отправить")
        }
    }
}

private fun String.toMoodColor(alpha: Float): Color {
    return runCatching {
        Color(AndroidColor.parseColor(this)).copy(alpha = alpha)
    }.getOrDefault(
        Color.LightGray.copy(alpha = alpha)
    )
}

private fun String.toExtraMoodTitle(): String {
    return when (this) {
        "Спокойствие" -> "Спокойно"
        "Пустота" -> "Пусто"
        "Перегруженность" -> "Перегрузка"
        "Одиночество" -> "Одиноко"
        "Легкость" -> "Легко"
        else -> this
    }
}

private fun String.toWheelMoodTitle(): String {
    return when (this) {
        "Агрессия" -> "Злость"
        "Тревожность" -> "Тревога"
        "Вдохновение" -> "Вдохн."
        "Усталость" -> "Устал."
        else -> this
    }
}
