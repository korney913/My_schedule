package com.example.myschedule.presentation.schedule

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.myschedule.domain.ScheduleItem
import com.example.myschedule.presentation.util.calculateTopOffset
import com.example.myschedule.presentation.util.minutesToTime
import com.example.myschedule.presentation.util.resolveCollisions
import com.example.myschedule.presentation.util.toImageVector
import kotlin.math.roundToInt

@Composable
fun MiniEventCard(
    mini: ScheduleItem.MiniEvent,
    previewMini: ScheduleItem.MiniEvent?,
    hourHeight: Dp,
    isDraggingThis: Boolean,
    activeDragOffsetPx: Float,
    onClick: () -> Unit,
    onDragStart: () -> Unit,
    onDragDelta: (Float) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    val density = LocalDensity.current

    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDragDelta by rememberUpdatedState(onDragDelta)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val currentOnDragCancel by rememberUpdatedState(onDragCancel)

    val displayStartTime = previewMini?.startTime ?: mini.startTime

    val targetTopOffset = remember(displayStartTime, isDraggingThis, previewMini, activeDragOffsetPx, hourHeight, density) {
        if (isDraggingThis && previewMini == null) {
            calculateTopOffset(mini.startTime, hourHeight) + with(density) { activeDragOffsetPx.toDp() }
        } else {
            calculateTopOffset(displayStartTime, hourHeight)
        }
    }

    val animatedTopOffset by animateDpAsState(
        targetValue = targetTopOffset,
        animationSpec = if (isDraggingThis && previewMini == null) {
            snap()
        } else {
            spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        },
        label = "MiniTopOffsetAnimation"
    )

    Box(modifier = Modifier.fillMaxWidth()) {
        Icon(
            imageVector = mini.iconType.toImageVector(),
            contentDescription = mini.title,
            tint = if (isDraggingThis) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset {
                    IntOffset(
                        0,
                        with(density) { animatedTopOffset.toPx() }.roundToInt()
                    )
                }
                .size(24.dp)
                .clip(RoundedCornerShape(4.dp))
                .clickable(onClick = onClick)
                .pointerInput(mini.id, mini.startTime) {
                    detectDragGesturesAfterLongPress(
                        onDragStart = { currentOnDragStart() },
                        onDragEnd = { currentOnDragEnd() },
                        onDragCancel = { currentOnDragCancel() },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            currentOnDragDelta(dragAmount.y)
                        }
                    )
                }
        )
    }
}

fun calculateMiniEventPreview(
    draggingMini: ScheduleItem.MiniEvent,
    miniEvents: List<ScheduleItem.MiniEvent>,
    dragOffsetPx: Float,
    hourHeightPx: Float
): Map<String, ScheduleItem.MiniEvent>? {
    val slotGapMinutes = 45L
    val draggedMinutes = ((dragOffsetPx / hourHeightPx) * 60).roundToInt()
    val currentStartMin = draggingMini.startTime.hour * 60L + draggingMini.startTime.minute
    val rawStartMin = currentStartMin + draggedMinutes
    val clampedStartMin = rawStartMin.coerceIn(0L, 1440 - 1)

    val candidate = draggingMini.copy(
        startTime = minutesToTime(clampedStartMin)
    )

    val cascadeResult = resolveCollisions(candidate, miniEvents, rawStartMin, slotGapMinutes)
    return cascadeResult?.associateBy { it.id }
}