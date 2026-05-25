package com.zedmyx.haven.mood.ui.feedback

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun MoodErrorToastHost(
    moodMessage: String?,
    moodToastKey: Int,
    onMoodFinished: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var moodVisible by remember { mutableStateOf(false) }
    var moodDraggedDown by remember { mutableStateOf(0f) }
    val moodCurrentMessage = moodMessage ?: ""

    LaunchedEffect(moodToastKey, moodMessage) {
        if (moodMessage == null) {
            moodVisible = false
            return@LaunchedEffect
        }

        moodVisible = true
        delay(1300)
        moodVisible = false
        delay(500)
        onMoodFinished(moodToastKey)
    }

    AnimatedVisibility(
        visible = moodVisible && moodMessage != null,
        enter = fadeIn(animationSpec = tween(300)) +
                slideInVertically(animationSpec = tween(300)) { it / 2 },
        exit = fadeOut(animationSpec = tween(500)) +
                slideOutVertically(animationSpec = tween(500)) { it / 2 },
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.72f),
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, Color(0xFFE5E7EB))
        ) {
            Box(
                modifier = Modifier
                    .pointerInput(moodToastKey) {
                        detectDragGestures(
                            onDragStart = {
                                moodDraggedDown = 0f
                            },
                            onDrag = { moodChange, moodDragAmount ->
                                moodChange.consume()

                                if (moodDragAmount.y > 0f) {
                                    moodDraggedDown += moodDragAmount.y
                                }
                            },
                            onDragEnd = {
                                if (moodDraggedDown > 28f) {
                                    moodVisible = false
                                }
                            },
                            onDragCancel = {
                                moodDraggedDown = 0f
                            }
                        )
                    }
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = moodCurrentMessage,
                    color = Color(0xFF202020),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}