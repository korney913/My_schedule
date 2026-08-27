package com.example.myschedule.presentation.schedule

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.myschedule.domain.ScheduleItem
import com.example.myschedule.presentation.util.calculateDurationHeight
import com.example.myschedule.presentation.util.calculateTopOffset
import com.example.myschedule.presentation.util.getEventDurationMinutes
import com.example.myschedule.presentation.util.minutesToTime
import com.example.myschedule.presentation.util.resolveCollisions
import com.example.myschedule.presentation.util.toImageVector
import java.time.format.DateTimeFormatter
import kotlin.collections.associateBy
import kotlin.math.roundToInt


private val TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm")
@Composable
fun ScheduleEventCard(
    event: ScheduleItem.Event,
    previewEvent: ScheduleItem.Event?,
    hourHeight: Dp,
    isDraggingThis: Boolean,
    activeDragOffsetPx: Float,
    onEventClick: () -> Unit,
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

    val durationMinutes = remember(event.startTime, event.endTime) {
        getEventDurationMinutes(event.startTime, event.endTime)
    }

    val cardHeight = remember(event.startTime, event.endTime, hourHeight) {
        calculateDurationHeight(event.startTime, event.endTime, hourHeight)
    }

    val displayStartTime = previewEvent?.startTime ?: event.startTime

    val targetTopOffset = remember(displayStartTime, isDraggingThis, previewEvent, activeDragOffsetPx, hourHeight, density) {
        if (isDraggingThis && previewEvent == null) {
            calculateTopOffset(event.startTime, hourHeight) + with(density) { activeDragOffsetPx.toDp() }
        } else {
            calculateTopOffset(displayStartTime, hourHeight)
        }
    }

    val animatedTopOffset by animateDpAsState(
        targetValue = targetTopOffset,
        animationSpec = if (isDraggingThis && previewEvent == null) {
            snap()
        } else {
            spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        },
        label = "TopOffsetAnimation"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(cardHeight)
            .offset {
                IntOffset(0, with(density) { animatedTopOffset.toPx() }.roundToInt())
            }
            .padding(vertical = 1.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onEventClick)
            .pointerInput(event.id, event.startTime) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { currentOnDragStart() },
                    onDragEnd = { currentOnDragEnd() },
                    onDragCancel = { currentOnDragCancel() },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        currentOnDragDelta(dragAmount.y)
                    }
                )
            },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(event.colorHex).copy(
                alpha = when {
                    isDraggingThis -> 0.9f
                    else -> 0.85f
                }
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .border(1.dp, Color(event.colorHex), RoundedCornerShape(12.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = event.iconType.toImageVector(),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                val displayStart = previewEvent?.startTime ?: event.startTime
                val displayEnd = displayStart.plusMinutes(durationMinutes)

                Text(
                    text = "${displayStart.format(TIME_FORMATTER)} - ${displayEnd.format(TIME_FORMATTER)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
    }
}

fun calculatePreviewCascade(
    draggingEvent: ScheduleItem.Event,
    events: List<ScheduleItem.Event>,
    dragOffsetPx: Float,
    hourHeightPx: Float
): Map<String, ScheduleItem.Event>? {
    val draggedMinutes = ((dragOffsetPx / hourHeightPx) * 60).roundToInt()
    val currentStartMin = draggingEvent.startTime.hour * 60L + draggingEvent.startTime.minute
    val durationMin = getEventDurationMinutes(draggingEvent.startTime, draggingEvent.endTime)
    val rawStartMin = currentStartMin + draggedMinutes
    val clampedStartMin = rawStartMin.coerceIn(0L, 1440 - durationMin)

    val candidate = draggingEvent.copy(
        startTime = minutesToTime(clampedStartMin),
        endTime = minutesToTime(clampedStartMin + durationMin)
    )
    val cascadeResult = resolveCollisions(candidate, events, rawStartMin)
    return cascadeResult?.associateBy { it.id }
}
