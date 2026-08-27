package com.example.myschedule.presentation.schedule


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myschedule.domain.ScheduleItem


@Composable
fun ScheduleScreen(
    items: List<ScheduleItem>,
    onItemClick: (ScheduleItem) -> Unit,
    onItemTimeChanged: (item: ScheduleItem) -> Unit,
    onCascadeEventsChanged: (items: List<ScheduleItem>) -> Unit,
    modifier: Modifier = Modifier,
    hourHeight: Dp = 32.dp
) {
    val totalHeight = hourHeight * 24
    val density = LocalDensity.current
    val hourHeightPx = remember(density, hourHeight) { with(density) { hourHeight.toPx() } }
    val hourLabels = remember { (0..23).map { String.format("%02d:00", it) } }

    val events = remember(items) { items.filterIsInstance<ScheduleItem.Event>() }
    val miniEvents = remember(items) { items.filterIsInstance<ScheduleItem.MiniEvent>() }

    var activeDraggingId by remember { mutableStateOf<String?>(null) }
    var activeDragOffsetPx by remember { mutableFloatStateOf(0f) }

    var pendingSavedCascadeMap by remember { mutableStateOf<Map<String, ScheduleItem.Event>?>(null) }
    var pendingSavedMiniMap by remember { mutableStateOf<Map<String, ScheduleItem.MiniEvent>?>(null) }

    LaunchedEffect(items) {
        pendingSavedCascadeMap = null
        pendingSavedMiniMap = null
    }

    val previewCascadeMap by remember(events) {
        derivedStateOf {
            val draggingId = activeDraggingId
            val dragOffset = activeDragOffsetPx
            val draggingEvent = events.firstOrNull { it.id == draggingId }

            if (draggingEvent != null) {
                calculatePreviewCascade(draggingEvent, events, dragOffset, hourHeightPx)
            } else {
                null
            }
        }
    }

    val previewMiniMap by remember(miniEvents) {
        derivedStateOf {
            val draggingId = activeDraggingId
            val dragOffset = activeDragOffsetPx
            val draggingMini = miniEvents.firstOrNull { it.id == draggingId }

            if (draggingMini != null) {
                calculateMiniEventPreview(draggingMini, miniEvents, dragOffset, hourHeightPx)
            } else {
                null
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight)
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(totalHeight)
        ) {
            for (hour in 0..23) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(hourHeight)
                ) {
                    HorizontalDivider(
                        modifier = Modifier.align(Alignment.TopCenter),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Spacer(modifier = Modifier.fillMaxHeight().weight(0.10f))

                        Text(
                            text = hourLabels[hour],
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .width(50.dp)
                                .padding(top = 2.dp, start = 4.dp)
                        )

                        Spacer(modifier = Modifier.fillMaxHeight().weight(0.90f))
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(totalHeight)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(0.10f)
            ) {
                miniEvents.forEach { mini ->
                    val isDraggingThis = (activeDraggingId == mini.id)
                    val previewMini = pendingSavedMiniMap?.get(mini.id) ?: previewMiniMap?.get(mini.id)
                    key(mini.id) {
                        MiniEventCard(
                            mini = mini,
                            previewMini = previewMini,
                            hourHeight = hourHeight,
                            isDraggingThis = isDraggingThis,
                            activeDragOffsetPx = if (isDraggingThis) activeDragOffsetPx else 0f,
                            onClick = { onItemClick(mini) },
                            onDragStart = {
                                activeDraggingId = mini.id
                                activeDragOffsetPx = 0f
                            },
                            onDragDelta = { deltaY ->
                                activeDragOffsetPx += deltaY
                            },
                            onDragEnd = {
                                val cascadeToSave = previewMiniMap?.values?.toList()
                                if (cascadeToSave != null) {
                                    pendingSavedMiniMap = previewMiniMap
                                    activeDraggingId = null
                                    activeDragOffsetPx = 0f

                                    cascadeToSave.forEach { updatedMini ->
                                        onItemTimeChanged(updatedMini)
                                    }
                                } else {
                                    activeDraggingId = null
                                    activeDragOffsetPx = 0f
                                    pendingSavedMiniMap = null
                                }
                            },
                            onDragCancel = {
                                activeDraggingId = null
                                activeDragOffsetPx = 0f
                                pendingSavedMiniMap = null
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(50.dp))
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(0.90f)
                    .padding(end = 12.dp)
            ) {
                events.forEach { event ->
                    val isDraggingThis = (activeDraggingId == event.id)
                    val previewEvent = pendingSavedCascadeMap?.get(event.id) ?: previewCascadeMap?.get(event.id)

                    key(event.id) {
                        ScheduleEventCard(
                            event = event,
                            previewEvent = previewEvent,
                            hourHeight = hourHeight,
                            isDraggingThis = isDraggingThis,
                            activeDragOffsetPx = if (isDraggingThis) activeDragOffsetPx else 0f,
                            onEventClick = { onItemClick(event) },
                            onDragStart = {
                                activeDraggingId = event.id
                                activeDragOffsetPx = 0f
                            },
                            onDragDelta = { deltaY ->
                                activeDragOffsetPx += deltaY
                            },
                            onDragEnd = {
                                val cascadeToSave = previewCascadeMap?.values?.toList()

                                if (cascadeToSave != null) {
                                    pendingSavedCascadeMap = cascadeToSave.associateBy { it.id }
                                    activeDraggingId = null
                                    activeDragOffsetPx = 0f
                                    onCascadeEventsChanged(cascadeToSave)
                                } else {
                                    activeDraggingId = null
                                    activeDragOffsetPx = 0f
                                    pendingSavedCascadeMap = null
                                }
                            },
                            onDragCancel = {
                                activeDraggingId = null
                                activeDragOffsetPx = 0f
                                pendingSavedCascadeMap = null
                            }
                        )
                    }
                }
            }
        }
    }
}