package com.zedmyx.haven.mood.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.hypot

private enum class MoodHomeAction {
    FOOD,
    SLEEP,
    BODY,
    MOOD,
    NO_ANSWER
}

@Composable
fun MoodHomeScreen(
    onMoodClick: () -> Unit,
    onMoodInDevelopment: () -> Unit,
    onMoodNoAnswer: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 34.dp),
        contentAlignment = Alignment.Center
    ) {
        MoodHomeCircleMenu(
            onMoodClick = onMoodClick,
            onMoodInDevelopment = onMoodInDevelopment,
            onMoodNoAnswer = onMoodNoAnswer
        )
    }
}

@Composable
private fun MoodHomeCircleMenu(
    onMoodClick: () -> Unit,
    onMoodInDevelopment: () -> Unit,
    onMoodNoAnswer: () -> Unit
) {
    var moodDragStart by remember { mutableStateOf<Offset?>(null) }
    var moodDragEnd by remember { mutableStateOf<Offset?>(null) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { moodOffset ->
                        moodDragStart = moodOffset
                        moodDragEnd = moodOffset
                    },
                    onDrag = { moodChange, moodDragAmount ->
                        moodChange.consume()
                        val moodPreviousEnd = moodDragEnd ?: moodChange.position
                        moodDragEnd = moodPreviousEnd + moodDragAmount
                    },
                    onDragEnd = {
                        val moodStart = moodDragStart
                        val moodEnd = moodDragEnd

                        if (moodStart == null || moodEnd == null) {
                            onMoodNoAnswer()
                            return@detectDragGestures
                        }

                        when (
                            resolveMoodHomeSwipe(
                                moodStart = moodStart,
                                moodEnd = moodEnd,
                                moodWidth = size.width.toFloat(),
                                moodHeight = size.height.toFloat()
                            )
                        ) {
                            MoodHomeAction.MOOD -> onMoodClick()
                            MoodHomeAction.FOOD,
                            MoodHomeAction.SLEEP,
                            MoodHomeAction.BODY -> onMoodInDevelopment()
                            MoodHomeAction.NO_ANSWER -> onMoodNoAnswer()
                        }

                        moodDragStart = null
                        moodDragEnd = null
                    },
                    onDragCancel = {
                        moodDragStart = null
                        moodDragEnd = null
                        onMoodNoAnswer()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val moodBlue = Color(0xFF2563EB)
            val moodSoftBlue = Color(0xFFBFD7FF)

            drawCircle(
                color = moodBlue,
                radius = size.minDimension * 0.46f,
                style = Stroke(width = 2f)
            )

            drawCircle(
                color = moodBlue,
                radius = size.minDimension * 0.24f,
                style = Stroke(width = 2f)
            )

            val moodCenterPoint = Offset(size.width / 2f, size.height / 2f)

            drawLine(
                color = moodSoftBlue,
                start = moodCenterPoint,
                end = Offset(size.width / 2f, size.height * 0.04f),
                strokeWidth = 2f
            )
            drawLine(
                color = moodSoftBlue,
                start = moodCenterPoint,
                end = Offset(size.width * 0.88f, size.height * 0.18f),
                strokeWidth = 2f
            )
            drawLine(
                color = moodSoftBlue,
                start = moodCenterPoint,
                end = Offset(size.width * 0.88f, size.height * 0.82f),
                strokeWidth = 2f
            )
            drawLine(
                color = moodSoftBlue,
                start = moodCenterPoint,
                end = Offset(size.width / 2f, size.height * 0.96f),
                strokeWidth = 2f
            )
            drawLine(
                color = moodSoftBlue,
                start = moodCenterPoint,
                end = Offset(size.width * 0.12f, size.height * 0.82f),
                strokeWidth = 2f
            )
            drawLine(
                color = moodSoftBlue,
                start = moodCenterPoint,
                end = Offset(size.width * 0.12f, size.height * 0.18f),
                strokeWidth = 2f
            )
        }

        MoodMenuLabel(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 28.dp)
                .clickable { onMoodInDevelopment() },
            moodIcon = "♨",
            moodTitle = "Еда"
        )

        MoodMenuLabel(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 24.dp)
                .clickable { onMoodInDevelopment() },
            moodIcon = "☾",
            moodTitle = "Сон"
        )

        MoodMenuLabel(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 24.dp)
                .clickable { onMoodInDevelopment() },
            moodIcon = "♙",
            moodTitle = "Тело"
        )

        MoodMenuLabel(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp)
                .clickable { onMoodClick() },
            moodIcon = "☺",
            moodTitle = "Настроение",
            moodAccent = true
        )

        Column(
            modifier = Modifier
                .size(152.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(1.dp, Color(0xFF2563EB), CircleShape)
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("⛵", style = MaterialTheme.typography.displaySmall)

            Text(
                text = "Бриз",
                color = Color(0xFF2563EB),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = "состояние дня",
                color = Color(0xFF6B7280),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun MoodMenuLabel(
    modifier: Modifier,
    moodIcon: String,
    moodTitle: String,
    moodAccent: Boolean = false
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = moodIcon,
            color = Color(0xFF2563EB),
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = moodTitle,
            color = if (moodAccent) Color(0xFF2563EB) else Color(0xFF303030),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

private fun resolveMoodHomeSwipe(
    moodStart: Offset,
    moodEnd: Offset,
    moodWidth: Float,
    moodHeight: Float
): MoodHomeAction {
    val moodMinSide = minOf(moodWidth, moodHeight)
    val moodCenter = Offset(moodWidth / 2f, moodHeight / 2f)
    val moodStartDistance = moodDistanceBetween(moodStart, moodCenter)

    if (moodStartDistance > moodMinSide * 0.28f) {
        return MoodHomeAction.NO_ANSWER
    }

    val moodDx = moodEnd.x - moodStart.x
    val moodDy = moodEnd.y - moodStart.y
    val moodDragDistance = hypot(moodDx, moodDy)

    if (moodDragDistance < moodMinSide * 0.16f) {
        return MoodHomeAction.NO_ANSWER
    }

    return if (abs(moodDx) > abs(moodDy)) {
        if (moodDx > 0f) MoodHomeAction.BODY else MoodHomeAction.SLEEP
    } else {
        if (moodDy > 0f) MoodHomeAction.MOOD else MoodHomeAction.FOOD
    }
}

private fun moodDistanceBetween(
    moodFirstPoint: Offset,
    moodSecondPoint: Offset
): Float {
    return hypot(
        moodFirstPoint.x - moodSecondPoint.x,
        moodFirstPoint.y - moodSecondPoint.y
    )
}
