package com.zedmyx.haven.mood.ui.survey

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

data class ExtraMoodUiItem(
    val emotionId: Long,
    val title: String,
    val color: Color
)

@Composable
fun ExtraMoodGrid(
    items: List<ExtraMoodUiItem>,
    selectedValues: Map<Long, Int>,
    selectedEmotionId: Long?,
    enabled: Boolean,
    onMoodClick: (Long) -> Unit,
    onValueSelected: (Long, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    val visibleItems = items
    val columns = ((visibleItems.size + 1) / 2).coerceAtLeast(1)
    val firstRow = visibleItems.take(columns)
    val secondRow = visibleItems.drop(columns)

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val spacing = 12.dp
        val preferredCellWidth = 88.dp
        val availableCellWidth = (maxWidth - spacing * (columns - 1)) / columns
        val cellWidth = minOf(preferredCellWidth, availableCellWidth)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ExtraMoodGridRow(
                items = firstRow,
                selectedValues = selectedValues,
                selectedEmotionId = selectedEmotionId,
                enabled = enabled,
                cellWidth = cellWidth,
                spacing = spacing,
                onMoodClick = onMoodClick,
                onValueSelected = onValueSelected
            )

            if (secondRow.isNotEmpty()) {
                ExtraMoodGridRow(
                    items = secondRow,
                    selectedValues = selectedValues,
                    selectedEmotionId = selectedEmotionId,
                    enabled = enabled,
                    cellWidth = cellWidth,
                    spacing = spacing,
                    onMoodClick = onMoodClick,
                    onValueSelected = onValueSelected
                )
            }
        }
    }
}

@Composable
private fun ExtraMoodGridRow(
    items: List<ExtraMoodUiItem>,
    selectedValues: Map<Long, Int>,
    selectedEmotionId: Long?,
    enabled: Boolean,
    cellWidth: androidx.compose.ui.unit.Dp,
    spacing: androidx.compose.ui.unit.Dp,
    onMoodClick: (Long) -> Unit,
    onValueSelected: (Long, Int) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.Top
    ) {
        items.forEach { item ->
            ExtraMoodCell(
                item = item,
                value = selectedValues[item.emotionId] ?: 0,
                isExpanded = selectedEmotionId == item.emotionId,
                enabled = enabled,
                onClick = { onMoodClick(item.emotionId) },
                onValueSelected = { value ->
                    onValueSelected(item.emotionId, value)
                },
                modifier = Modifier.width(cellWidth)
            )
        }
    }
}

@Composable
private fun ExtraMoodCell(
    item: ExtraMoodUiItem,
    value: Int,
    isExpanded: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    onValueSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val cellAlpha = if (enabled) 1f else 0.35f
    val hasValue = value > 0

    Column(
        modifier = modifier.alpha(cellAlpha),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .width(38.dp)
                .height(38.dp)
                .background(
                    color = item.color.copy(alpha = if (hasValue) 0.35f else 0.10f),
                    shape = CircleShape
                )
                .border(
                    border = BorderStroke(
                        width = if (isExpanded) 2.dp else 1.dp,
                        color = if (isExpanded) item.color else item.color.copy(alpha = 0.45f)
                    ),
                    shape = CircleShape
                )
                .clickable(
                    enabled = enabled,
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {
                    onClick()
                },
            contentAlignment = Alignment.Center
        ) {
            if (hasValue) {
                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = item.title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.height(32.dp)
        )

        AnimatedVisibility(visible = isExpanded && enabled) {
            ExtraMoodValueSelector(
                selectedValue = value,
                color = item.color,
                onValueSelected = onValueSelected
            )
        }
    }
}

@Composable
private fun ExtraMoodValueSelector(
    selectedValue: Int,
    color: Color,
    onValueSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.height(22.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (value in 0..5) {
            Box(
                modifier = Modifier
                    .width(9.dp)
                    .height(9.dp)
                    .background(
                        color = if (selectedValue == value) {
                            color.copy(alpha = 0.9f)
                        } else {
                            color.copy(alpha = 0.22f)
                        },
                        shape = CircleShape
                    )
                    .selectable(
                        selected = selectedValue == value,
                        onClick = { onValueSelected(value) }
                    )
            )
        }
    }
}
