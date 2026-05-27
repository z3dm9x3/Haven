package com.zedmyx.haven.mood.ui.survey.wheel

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class MoodWheelUiSlot(
    val emotionId: Long,
    val title: String,
    val color: Color,
    val position: Int
)

data class MoodWheelSelection(
    val emotionId: Long,
    val title: String,
    val color: Color,
    val intensity: Int
)

data class MoodWheelGeometryConfig(
    val minSliceCount: Int = 1,
    val maxSliceCount: Int = 16,
    val intensityRange: IntRange = 1..5,
    val innerRadiusFraction: Float = 0.19f,
    val outerRadiusFraction: Float = 0.47f,
    val gapAngleFraction: Float = 0.10f,
    val minGapAngle: Float = 1.6f,
    val maxGapAngle: Float = 7f,
    val rotationDegrees: Float = -90f,
    val laneGapDp: Float = 1.8f,
    val contentRadiusFraction: Float = 0.52f,
    val idleStrokeWidthFraction: Float = 0.88f
) {
    val intensityLevels: Int
        get() = (intensityRange.last - intensityRange.first + 1).coerceAtLeast(1)
}

val DefaultMoodWheelGeometryConfig = MoodWheelGeometryConfig()

private data class MoodWheelLayoutGeometry(
    val slots: List<MoodWheelUiSlot>,
    val wheelSize: Float,
    val center: Offset,
    val innerRadius: Float,
    val outerRadius: Float,
    val ringThickness: Float,
    val sectionAngle: Float,
    val gapAngle: Float,
    val startOffset: Float,
    val laneGap: Float,
    val slices: List<MoodWheelSliceGeometry>
)

private data class MoodWheelSliceGeometry(
    val slot: MoodWheelUiSlot,
    val startAngle: Float,
    val sweepAngle: Float,
    val middleAngle: Float,
    val contentCenter: Offset,
    val levels: List<MoodWheelLevelGeometry>
)

private data class MoodWheelLevelGeometry(
    val value: Int,
    val radius: Float,
    val strokeWidth: Float
)

@Composable
fun MoodWheelSelector(
    slots: List<MoodWheelUiSlot>,
    selectedValues: Map<Long, Int>,
    onSelectionChanged: (MoodWheelSelection?) -> Unit,
    onSelectionConfirmed: (MoodWheelSelection) -> Unit,
    onInteractionActiveChanged: (Boolean) -> Unit = {},
    geometryConfig: MoodWheelGeometryConfig = DefaultMoodWheelGeometryConfig,
    modifier: Modifier = Modifier
) {
    val activeSlotId = remember { mutableStateOf<Long?>(null) }
    val currentSelection = remember { mutableStateOf<MoodWheelSelection?>(null) }

    fun closeEditMode() {
        activeSlotId.value = null
        currentSelection.value = null
        onSelectionChanged(null)
        onInteractionActiveChanged(false)
    }

    Box(
        modifier = modifier
            .pointerInput(slots, activeSlotId.value, selectedValues) {
                detectTapGestures(
                    onTap = { offset ->
                        if (
                            isInsideWheelCenter(
                                touchOffset = offset,
                                canvasWidth = size.width.toFloat(),
                                canvasHeight = size.height.toFloat(),
                                config = geometryConfig
                            )
                        ) {
                            closeEditMode()
                            return@detectTapGestures
                        }

                        val hit = calculateMoodWheelHit(
                            touchOffset = offset,
                            canvasWidth = size.width.toFloat(),
                            canvasHeight = size.height.toFloat(),
                            slots = slots,
                            config = geometryConfig
                        )

                        if (hit == null) {
                            closeEditMode()
                            return@detectTapGestures
                        }

                        activeSlotId.value = hit.slot.emotionId
                        onInteractionActiveChanged(true)

                        val selection = MoodWheelSelection(
                            emotionId = hit.slot.emotionId,
                            title = hit.slot.title,
                            color = hit.slot.color,
                            intensity = selectedValues[hit.slot.emotionId]
                                ?.coerceIn(
                                    geometryConfig.intensityRange.first,
                                    geometryConfig.intensityRange.last
                                )
                                ?: geometryConfig.intensityRange.first
                        )

                        currentSelection.value = selection
                        onSelectionChanged(selection)
                    }
                )
            }
            .pointerInput(slots, activeSlotId.value) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val startedFromCenter = isInsideWheelCenter(
                            touchOffset = offset,
                            canvasWidth = size.width.toFloat(),
                            canvasHeight = size.height.toFloat(),
                            config = geometryConfig
                        )

                        if (startedFromCenter) {
                            onInteractionActiveChanged(true)
                            return@detectDragGestures
                        }

                        val hit = calculateMoodWheelHit(
                            touchOffset = offset,
                            canvasWidth = size.width.toFloat(),
                            canvasHeight = size.height.toFloat(),
                            slots = slots,
                            config = geometryConfig
                        )

                        if (hit == null) {
                            closeEditMode()
                            return@detectDragGestures
                        }

                        val activeId = activeSlotId.value

                        if (activeId == null) {
                            activeSlotId.value = hit.slot.emotionId
                            onInteractionActiveChanged(true)
                        } else if (activeId != hit.slot.emotionId) {
                            return@detectDragGestures
                        }

                        val selection = hit.toSelection()
                        currentSelection.value = selection
                        onSelectionChanged(selection)
                    },
                    onDrag = { change, _ ->
                        val hit = calculateMoodWheelHit(
                            touchOffset = change.position,
                            canvasWidth = size.width.toFloat(),
                            canvasHeight = size.height.toFloat(),
                            slots = slots,
                            config = geometryConfig
                        )

                        if (hit == null) {
                            change.consume()
                            return@detectDragGestures
                        }

                        val activeId = activeSlotId.value

                        if (activeId == null) {
                            activeSlotId.value = hit.slot.emotionId
                            onInteractionActiveChanged(true)
                        }

                        if (activeSlotId.value == hit.slot.emotionId) {
                            val selection = hit.toSelection()
                            currentSelection.value = selection
                            onSelectionChanged(selection)
                        }

                        change.consume()
                    },
                    onDragEnd = {
                        val selection = currentSelection.value

                        if (selection != null) {
                            onSelectionConfirmed(selection)
                        } else {
                            closeEditMode()
                        }
                    },
                    onDragCancel = {
                        closeEditMode()
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val layout = calculateMoodWheelLayout(
                canvasWidth = size.width,
                canvasHeight = size.height,
                slots = slots,
                config = geometryConfig,
                laneGap = geometryConfig.laneGapDp.dp.toPx()
            ) ?: return@Canvas

            layout.slices.forEach { slice ->
                val slot = slice.slot

                val previewValue = currentSelection.value
                    ?.takeIf { selection -> selection.emotionId == slot.emotionId }
                    ?.intensity

                val savedValue = selectedValues[slot.emotionId] ?: 0
                val visibleValue = previewValue ?: savedValue
                val isActive = activeSlotId.value == slot.emotionId
                val activeEmotionId = activeSlotId.value

                if (activeEmotionId == null) {
                    val alpha = if (visibleValue > 0) 0.54f else 0.18f

                    drawWheelArc(
                        center = layout.center,
                        radius = layout.innerRadius + layout.ringThickness * 0.5f,
                        startAngle = slice.startAngle,
                        sweepAngle = slice.sweepAngle,
                        color = slot.color.copy(alpha = alpha),
                        strokeWidth = layout.ringThickness * geometryConfig.idleStrokeWidthFraction
                    )
                } else if (!isActive) {
                    drawWheelArc(
                        center = layout.center,
                        radius = layout.innerRadius + layout.ringThickness * 0.5f,
                        startAngle = slice.startAngle,
                        sweepAngle = slice.sweepAngle,
                        color = slot.color.copy(alpha = 0.15f),
                        strokeWidth = layout.ringThickness * geometryConfig.idleStrokeWidthFraction
                    )
                } else {
                    slice.levels.forEach { level ->
                        val isFilled = visibleValue >= level.value
                        val alpha = if (isFilled) 0.72f else 0.30f

                        drawWheelArc(
                            center = layout.center,
                            radius = level.radius,
                            startAngle = slice.startAngle,
                            sweepAngle = slice.sweepAngle,
                            color = slot.color.copy(alpha = alpha),
                            strokeWidth = level.strokeWidth.coerceAtLeast(1.dp.toPx())
                        )
                    }
                }
            }

            drawCircle(
                color = Color.White.copy(alpha = 0.97f),
                radius = layout.innerRadius - 1.dp.toPx(),
                center = layout.center
            )

            if (activeSlotId.value != null) {
                drawCenterCheck(
                    center = layout.center,
                    innerRadius = layout.innerRadius
                )
            }

            layout.slices.forEach { slice ->
                val slot = slice.slot
                val contentCenter = slice.contentCenter

                val iconSize = calculateIconSize(
                    wheelSize = layout.wheelSize,
                    count = layout.slots.size
                )

                val titleSize = calculateTitleSize(
                    wheelSize = layout.wheelSize,
                    count = layout.slots.size
                )

                val showTitle = layout.slots.size <= 12
                val isActive = activeSlotId.value == slot.emotionId

                val contentAlpha = when {
                    activeSlotId.value == null -> 0.95f
                    isActive -> 1f
                    else -> 0.35f
                }

                drawMoodIcon(
                    title = slot.title,
                    center = if (showTitle) {
                        Offset(
                            x = contentCenter.x,
                            y = contentCenter.y - iconSize * 0.14f
                        )
                    } else {
                        contentCenter
                    },
                    color = slot.color.copy(alpha = contentAlpha),
                    iconSize = iconSize
                )

                if (showTitle) {
                    drawMoodTitle(
                        title = slot.title,
                        center = Offset(
                            x = contentCenter.x,
                            y = contentCenter.y + iconSize * 0.55f
                        ),
                        textSize = titleSize,
                        color = Color(0xFF253755).copy(alpha = contentAlpha)
                    )
                }
            }
        }
    }
}

private data class MoodWheelHit(
    val slot: MoodWheelUiSlot,
    val intensity: Int
) {
    fun toSelection(): MoodWheelSelection {
        return MoodWheelSelection(
            emotionId = slot.emotionId,
            title = slot.title,
            color = slot.color,
            intensity = intensity
        )
    }
}

private fun calculateMoodWheelLayout(
    canvasWidth: Float,
    canvasHeight: Float,
    slots: List<MoodWheelUiSlot>,
    config: MoodWheelGeometryConfig,
    laneGap: Float
): MoodWheelLayoutGeometry? {
    if (slots.isEmpty()) return null

    val sliceCount = slots.size
        .coerceAtMost(config.maxSliceCount)
        .coerceAtLeast(config.minSliceCount)

    val sortedSlots = slots
        .sortedBy { slot -> slot.position }
        .take(sliceCount)

    if (sortedSlots.isEmpty()) return null

    val wheelSize = min(canvasWidth, canvasHeight)
    val center = Offset(canvasWidth / 2f, canvasHeight / 2f)
    val outerRadius = wheelSize * config.outerRadiusFraction
    val innerRadius = wheelSize * config.innerRadiusFraction
    val ringThickness = outerRadius - innerRadius
    val sectionAngle = 360f / sortedSlots.size
    val gapAngle = calculateGapAngle(
        sectionAngle = sectionAngle,
        config = config
    )
    val startOffset = config.rotationDegrees - sectionAngle
    val levelStep = ringThickness / config.intensityLevels
    val laneWidth = (levelStep - laneGap).coerceAtLeast(0f)

    val slices = sortedSlots.mapIndexed { index, slot ->
        val slotStartAngle = startOffset + index * sectionAngle
        val drawStartAngle = slotStartAngle + gapAngle / 2f
        val drawSweepAngle = sectionAngle - gapAngle
        val middleAngle = drawStartAngle + drawSweepAngle / 2f
        val contentRadius = innerRadius + ringThickness * config.contentRadiusFraction
        val contentCenter = pointAt(
            center = center,
            radius = contentRadius,
            angleDegrees = middleAngle
        )

        val levels = config.intensityRange.mapIndexed { levelIndex, value ->
            MoodWheelLevelGeometry(
                value = value,
                radius = innerRadius + levelStep * (levelIndex + 0.5f),
                strokeWidth = laneWidth
            )
        }

        MoodWheelSliceGeometry(
            slot = slot,
            startAngle = drawStartAngle,
            sweepAngle = drawSweepAngle,
            middleAngle = middleAngle,
            contentCenter = contentCenter,
            levels = levels
        )
    }

    return MoodWheelLayoutGeometry(
        slots = sortedSlots,
        wheelSize = wheelSize,
        center = center,
        innerRadius = innerRadius,
        outerRadius = outerRadius,
        ringThickness = ringThickness,
        sectionAngle = sectionAngle,
        gapAngle = gapAngle,
        startOffset = startOffset,
        laneGap = laneGap,
        slices = slices
    )
}

private fun calculateMoodWheelHit(
    touchOffset: Offset,
    canvasWidth: Float,
    canvasHeight: Float,
    slots: List<MoodWheelUiSlot>,
    config: MoodWheelGeometryConfig
): MoodWheelHit? {
    val layout = calculateMoodWheelLayout(
        canvasWidth = canvasWidth,
        canvasHeight = canvasHeight,
        slots = slots,
        config = config,
        laneGap = config.laneGapDp
    ) ?: return null

    val dx = touchOffset.x - layout.center.x
    val dy = touchOffset.y - layout.center.y
    val distance = sqrt(dx * dx + dy * dy)

    if (distance < layout.innerRadius) return null
    if (distance > layout.outerRadius) return null

    val rawAngle = Math.toDegrees(atan2(dy, dx).toDouble()).toFloat()
    val relativeAngle = normalizeDegrees(rawAngle - layout.startOffset)
    val angleInsideSection = relativeAngle % layout.sectionAngle

    val halfGap = layout.gapAngle / 2f

    if (angleInsideSection < halfGap) return null
    if (angleInsideSection > layout.sectionAngle - halfGap) return null

    val index = (relativeAngle / layout.sectionAngle)
        .toInt()
        .coerceIn(0, layout.slices.lastIndex)

    val slot = layout.slices[index].slot

    val intensity = ceil(
        ((distance - layout.innerRadius) / layout.ringThickness) * config.intensityLevels
    )
        .toInt()
        .coerceIn(config.intensityRange.first, config.intensityRange.last)

    return MoodWheelHit(
        slot = slot,
        intensity = intensity
    )
}

private fun DrawScope.drawWheelArc(
    center: Offset,
    radius: Float,
    startAngle: Float,
    sweepAngle: Float,
    color: Color,
    strokeWidth: Float
) {
    drawArc(
        color = color,
        startAngle = startAngle,
        sweepAngle = sweepAngle,
        useCenter = false,
        topLeft = Offset(
            x = center.x - radius,
            y = center.y - radius
        ),
        size = Size(
            width = radius * 2f,
            height = radius * 2f
        ),
        style = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round
        )
    )
}

private fun DrawScope.drawMoodTitle(
    title: String,
    center: Offset,
    textSize: Float,
    color: Color
) {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color.toArgb()
        this.textSize = textSize
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    }

    drawContext.canvas.nativeCanvas.drawText(
        title,
        center.x,
        center.y,
        paint
    )
}

private fun DrawScope.drawMoodIcon(
    title: String,
    center: Offset,
    color: Color,
    iconSize: Float
) {
    val normalizedTitle = title.lowercase()

    when {
        normalizedTitle.contains("спок") -> drawLotusIcon(
            center = center,
            color = color,
            iconSize = iconSize
        )

        normalizedTitle.contains("вдох") -> drawLightIcon(
            center = center,
            color = color,
            iconSize = iconSize
        )

        else -> drawFaceIcon(
            kind = faceKindForTitle(normalizedTitle),
            center = center,
            color = color,
            iconSize = iconSize
        )
    }
}
private enum class MoodFaceKind {
    Joy,
    Sad,
    Angry,
    Anxiety,
    Tired,
    Neutral
}

private fun faceKindForTitle(title: String): MoodFaceKind {
    return when {
        title.contains("рад") -> MoodFaceKind.Joy
        title.contains("грус") -> MoodFaceKind.Sad
        title.contains("агрес") || title.contains("зл") -> MoodFaceKind.Angry
        title.contains("трев") -> MoodFaceKind.Anxiety
        title.contains("устал") -> MoodFaceKind.Tired
        else -> MoodFaceKind.Neutral
    }
}
private fun DrawScope.drawFaceIcon(
    kind: MoodFaceKind,
    center: Offset,
    color: Color,
    iconSize: Float
) {
    val strokeWidth = (iconSize * 0.045f).coerceAtLeast(1.4.dp.toPx())
    val stroke = Stroke(
        width = strokeWidth,
        cap = StrokeCap.Round
    )

    val faceRadius = iconSize * 0.32f
    val eyeRadius = iconSize * 0.035f

    drawCircle(
        color = color,
        radius = faceRadius,
        center = center,
        style = stroke
    )

    val leftEye = Offset(
        x = center.x - iconSize * 0.11f,
        y = center.y - iconSize * 0.08f
    )

    val rightEye = Offset(
        x = center.x + iconSize * 0.11f,
        y = center.y - iconSize * 0.08f
    )

    when (kind) {
        MoodFaceKind.Angry -> {
            drawLine(
                color = color,
                start = Offset(
                    x = leftEye.x - iconSize * 0.05f,
                    y = leftEye.y - iconSize * 0.045f
                ),
                end = Offset(
                    x = leftEye.x + iconSize * 0.04f,
                    y = leftEye.y + iconSize * 0.035f
                ),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )

            drawLine(
                color = color,
                start = Offset(
                    x = rightEye.x - iconSize * 0.04f,
                    y = rightEye.y + iconSize * 0.035f
                ),
                end = Offset(
                    x = rightEye.x + iconSize * 0.05f,
                    y = rightEye.y - iconSize * 0.045f
                ),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }

        MoodFaceKind.Tired -> {
            drawLine(
                color = color,
                start = Offset(
                    x = leftEye.x - iconSize * 0.045f,
                    y = leftEye.y
                ),
                end = Offset(
                    x = leftEye.x + iconSize * 0.045f,
                    y = leftEye.y
                ),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )

            drawLine(
                color = color,
                start = Offset(
                    x = rightEye.x - iconSize * 0.045f,
                    y = rightEye.y
                ),
                end = Offset(
                    x = rightEye.x + iconSize * 0.045f,
                    y = rightEye.y
                ),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }

        else -> {
            drawCircle(
                color = color,
                radius = eyeRadius,
                center = leftEye
            )

            drawCircle(
                color = color,
                radius = eyeRadius,
                center = rightEye
            )
        }
    }

    when (kind) {
        MoodFaceKind.Joy -> {
            drawArc(
                color = color,
                startAngle = 25f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(
                    x = center.x - iconSize * 0.14f,
                    y = center.y + iconSize * 0.01f
                ),
                size = Size(
                    width = iconSize * 0.28f,
                    height = iconSize * 0.18f
                ),
                style = stroke
            )
        }

        MoodFaceKind.Sad,
        MoodFaceKind.Anxiety,
        MoodFaceKind.Angry -> {
            drawArc(
                color = color,
                startAngle = 205f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(
                    x = center.x - iconSize * 0.14f,
                    y = center.y + iconSize * 0.10f
                ),
                size = Size(
                    width = iconSize * 0.28f,
                    height = iconSize * 0.18f
                ),
                style = stroke
            )
        }

        MoodFaceKind.Tired -> {
            drawArc(
                color = color,
                startAngle = 25f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(
                    x = center.x - iconSize * 0.12f,
                    y = center.y + iconSize * 0.03f
                ),
                size = Size(
                    width = iconSize * 0.24f,
                    height = iconSize * 0.15f
                ),
                style = stroke
            )
        }

        MoodFaceKind.Neutral -> {
            drawLine(
                color = color,
                start = Offset(
                    x = center.x - iconSize * 0.11f,
                    y = center.y + iconSize * 0.12f
                ),
                end = Offset(
                    x = center.x + iconSize * 0.11f,
                    y = center.y + iconSize * 0.12f
                ),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawLotusIcon(
    center: Offset,
    color: Color,
    iconSize: Float
) {
    val strokeWidth = (iconSize * 0.045f).coerceAtLeast(1.4.dp.toPx())
    val stroke = Stroke(
        width = strokeWidth,
        cap = StrokeCap.Round
    )

    drawArc(
        color = color,
        startAngle = 200f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(
            x = center.x - iconSize * 0.34f,
            y = center.y - iconSize * 0.08f
        ),
        size = Size(
            width = iconSize * 0.38f,
            height = iconSize * 0.34f
        ),
        style = stroke
    )

    drawArc(
        color = color,
        startAngle = 200f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(
            x = center.x - iconSize * 0.04f,
            y = center.y - iconSize * 0.08f
        ),
        size = Size(
            width = iconSize * 0.38f,
            height = iconSize * 0.34f
        ),
        style = stroke
    )

    drawArc(
        color = color,
        startAngle = 210f,
        sweepAngle = 120f,
        useCenter = false,
        topLeft = Offset(
            x = center.x - iconSize * 0.18f,
            y = center.y - iconSize * 0.30f
        ),
        size = Size(
            width = iconSize * 0.36f,
            height = iconSize * 0.55f
        ),
        style = stroke
    )
}

private fun DrawScope.drawLightIcon(
    center: Offset,
    color: Color,
    iconSize: Float
) {
    val strokeWidth = (iconSize * 0.045f).coerceAtLeast(1.4.dp.toPx())
    val stroke = Stroke(
        width = strokeWidth,
        cap = StrokeCap.Round
    )

    drawCircle(
        color = color,
        radius = iconSize * 0.22f,
        center = Offset(
            x = center.x,
            y = center.y - iconSize * 0.05f
        ),
        style = stroke
    )

    drawLine(
        color = color,
        start = Offset(
            x = center.x - iconSize * 0.12f,
            y = center.y + iconSize * 0.18f
        ),
        end = Offset(
            x = center.x + iconSize * 0.12f,
            y = center.y + iconSize * 0.18f
        ),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )

    drawLine(
        color = color,
        start = Offset(
            x = center.x - iconSize * 0.08f,
            y = center.y + iconSize * 0.28f
        ),
        end = Offset(
            x = center.x + iconSize * 0.08f,
            y = center.y + iconSize * 0.28f
        ),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )

    listOf(-90f, -45f, 0f, 45f, 180f).forEach { angle ->
        drawLine(
            color = color,
            start = pointAt(
                center = center,
                radius = iconSize * 0.36f,
                angleDegrees = angle
            ),
            end = pointAt(
                center = center,
                radius = iconSize * 0.46f,
                angleDegrees = angle
            ),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

private fun calculateGapAngle(
    sectionAngle: Float,
    config: MoodWheelGeometryConfig
): Float {
    return (sectionAngle * config.gapAngleFraction).coerceIn(
        minimumValue = config.minGapAngle,
        maximumValue = config.maxGapAngle
    )
}

private fun calculateIconSize(
    wheelSize: Float,
    count: Int
): Float {
    val factor = when {
        count <= 4 -> 0.18f
        count <= 8 -> 0.13f
        count <= 12 -> 0.095f
        else -> 0.07f
    }

    return wheelSize * factor
}

private fun calculateTitleSize(
    wheelSize: Float,
    count: Int
): Float {
    val factor = when {
        count <= 4 -> 0.052f
        count <= 8 -> 0.058f
        else -> 0.040f
    }

    return wheelSize * factor
}

private fun pointAt(
    center: Offset,
    radius: Float,
    angleDegrees: Float
): Offset {
    val angleRadians = Math.toRadians(angleDegrees.toDouble())

    return Offset(
        x = center.x + cos(angleRadians).toFloat() * radius,
        y = center.y + sin(angleRadians).toFloat() * radius
    )
}

private fun isInsideWheelCenter(
    touchOffset: Offset,
    canvasWidth: Float,
    canvasHeight: Float,
    config: MoodWheelGeometryConfig
): Boolean {
    val wheelSize = min(canvasWidth, canvasHeight)
    val center = Offset(canvasWidth / 2f, canvasHeight / 2f)
    val innerRadius = wheelSize * config.innerRadiusFraction

    val dx = touchOffset.x - center.x
    val dy = touchOffset.y - center.y
    val distance = sqrt(dx * dx + dy * dy)

    return distance < innerRadius
}

private fun DrawScope.drawCenterCheck(
    center: Offset,
    innerRadius: Float
) {
    val checkColor = Color(0xFF2563EB)
    val strokeWidth = (innerRadius * 0.12f).coerceAtLeast(2.dp.toPx())

    drawCircle(
        color = checkColor.copy(alpha = 0.08f),
        radius = innerRadius * 0.68f,
        center = center
    )

    drawLine(
        color = checkColor,
        start = Offset(
            x = center.x - innerRadius * 0.30f,
            y = center.y
        ),
        end = Offset(
            x = center.x - innerRadius * 0.08f,
            y = center.y + innerRadius * 0.22f
        ),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )

    drawLine(
        color = checkColor,
        start = Offset(
            x = center.x - innerRadius * 0.08f,
            y = center.y + innerRadius * 0.22f
        ),
        end = Offset(
            x = center.x + innerRadius * 0.34f,
            y = center.y - innerRadius * 0.24f
        ),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )
}

private fun normalizeDegrees(angle: Float): Float {
    var result = angle % 360f

    if (result < 0f) {
        result += 360f
    }

    return result
}
