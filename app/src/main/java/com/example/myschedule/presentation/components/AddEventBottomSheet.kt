package com.example.myschedule.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import com.example.myschedule.R
import com.example.myschedule.domain.AppIconType
import com.example.myschedule.domain.ScheduleItem
import com.example.myschedule.presentation.util.IconAction
import com.example.myschedule.presentation.util.executeIconAction
import com.example.myschedule.presentation.util.findOverlappingItem
import com.example.myschedule.presentation.util.getAction
import com.example.myschedule.presentation.util.toImageVector
import com.example.myschedule.ui.theme.availableColors

enum class EventType {
    EVENT,
    MINI_EVENT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEventBottomSheet(
    onDismissRequest: () -> Unit,
    onSaveItem: (ScheduleItem) -> Unit,
    onDeleteItem: (ScheduleItem) -> Unit,
    itemToEdit: ScheduleItem? = null,
    existingItems: List<ScheduleItem>
) {
    val availableColors = availableColors
    val isEditMode = itemToEdit != null
    var selectedType by remember(itemToEdit) {
        mutableStateOf(
            if (itemToEdit is ScheduleItem.MiniEvent) EventType.MINI_EVENT else EventType.EVENT
        )
    }

    var title by remember(itemToEdit) {
        mutableStateOf(itemToEdit?.title ?: "")
    }

    var selectedIcon by remember(itemToEdit) {
        mutableStateOf(itemToEdit?.iconType ?: AppIconType.STAR)
    }

    var startTime by remember(itemToEdit) {
        mutableStateOf(itemToEdit?.startTime ?: LocalTime.of(9, 0))
    }

    var endTime by remember(itemToEdit) {
        val eventEndTime = (itemToEdit as? ScheduleItem.Event)?.endTime
        mutableStateOf(eventEndTime ?: LocalTime.of(10, 0))
    }

    var selectedColor by remember(itemToEdit) {
        val eventColorHex = (itemToEdit as? ScheduleItem.Event)?.colorHex
        mutableStateOf(if (eventColorHex != null) Color(eventColorHex.toInt()) else availableColors.first())
    }

    var showColorPicker by remember { mutableStateOf(false) }
    var showStartTimeDialog by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val candidateItem = remember(selectedType, title, selectedIcon, startTime, endTime, selectedColor, itemToEdit) {
        if (selectedType == EventType.EVENT) {
            ScheduleItem.Event(
                id = itemToEdit?.id ?: UUID.randomUUID().toString(),
                title = title,
                iconType = selectedIcon,
                startTime = startTime,
                endTime = endTime,
                colorHex = selectedColor.toArgb().toLong()
            )
        } else {
            ScheduleItem.MiniEvent(
                id = itemToEdit?.id ?: UUID.randomUUID().toString(),
                title = title,
                iconType = selectedIcon,
                startTime = startTime
            )
        }
    }

    val isTimeOrderInvalid = remember(selectedType, startTime, endTime) {
        selectedType == EventType.EVENT && !endTime.isAfter(startTime)
    }

    val overlappingItem = remember(candidateItem, existingItems) {
        existingItems.findOverlappingItem(candidateItem)
    }

    val isSaveEnabled = title.isNotBlank() && !isTimeOrderInvalid && overlappingItem == null

    val currentAction = remember(selectedIcon) {
        selectedIcon.getAction()
    }
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = if (isEditMode) stringResource(R.string.title_edit_event) else stringResource(R.string.title_create_event),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            if (!isEditMode) {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    SegmentedButton(
                        selected = selectedType == EventType.EVENT,
                        onClick = { selectedType = EventType.EVENT },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) {
                        Text(
                            text = stringResource(R.string.event), // "Событие"
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    SegmentedButton(
                        selected = selectedType == EventType.MINI_EVENT,
                        onClick = { selectedType = EventType.MINI_EVENT },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) {
                        Text(
                            text = stringResource(R.string.mini_event),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = {
                    Text(
                        text = stringResource(R.string.label_name),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                textStyle = MaterialTheme.typography.bodyLarge,
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            Text(
                text = stringResource(R.string.label_time),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

                TimeChip(
                    label = stringResource(R.string.label_start_time, startTime.format(timeFormatter)),
                    modifier = Modifier.weight(1f),
                    onClick = { showStartTimeDialog = true }
                )

                if (selectedType == EventType.EVENT) {
                    TimeChip(
                        label = stringResource(R.string.label_end_time, endTime.format(timeFormatter)),
                        modifier = Modifier.weight(1f),
                        onClick = { showEndTimePicker = true }
                    )
                }
            }

            if (isTimeOrderInvalid) {
                Text(
                    text = stringResource(R.string.error_end_time_must_be_after_start),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
            } else if (overlappingItem != null) {
                Text(
                    text = stringResource(R.string.error_time_overlaps_with, overlappingItem.title),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Text(
                text = stringResource(R.string.label_icon),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            ExpandableIconPicker(
                selectedIcon = selectedIcon,
                onIconSelected = { newIcon -> selectedIcon = newIcon },
                modifier = Modifier.padding(bottom = 8.dp)
            )

            if (selectedType == EventType.EVENT) {
                Text(
                    text = stringResource(R.string.label_event_color),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { showColorPicker = true },
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null,
                            tint = selectedColor,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    availableColors.forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (selectedColor == color) 3.dp else 0.dp,
                                    color = if (selectedColor == color) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = color }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isEditMode && itemToEdit != null) {
                    OutlinedButton(
                        onClick = {
                            showDeleteConfirmDialog = true
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.action_delete),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onSaveItem(candidateItem)
                            onDismissRequest()
                        }
                    },
                    enabled = isSaveEnabled,
                    modifier = Modifier.height(50.dp).weight(1f)
                ) {
                    Text(
                        text = stringResource(R.string.action_save),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            if (currentAction !is IconAction.None) {
                FilledTonalButton(
                    onClick = {
                        context.executeIconAction(currentAction)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = selectedIcon.toImageVector(),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = currentAction.buttonTextRes?.let { stringResource(it) } ?: "",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
    if (showDeleteConfirmDialog && itemToEdit != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.dialog_delete_event),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.dialog_delete_event_message,itemToEdit.title),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteItem(itemToEdit)
                        showDeleteConfirmDialog = false
                        onDismissRequest()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirmDialog = false }
                ) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        )
    }

    if (showStartTimeDialog) {
        SelectTimeDialog(
            initialTime = startTime,
            onTimeSelected = { newTime ->
                startTime = newTime
            },
            onDismissRequest = { showStartTimeDialog = false }
        )
    }

    if (showEndTimePicker) {
        SelectTimeDialog(
            initialTime = endTime,
            onTimeSelected = { newTime ->
                endTime = newTime
            },
            onDismissRequest = { showEndTimePicker = false }
        )
    }

    if (showColorPicker) {
        RgbColorPickerDialog(
            initialColor = selectedColor,
            onColorSelected = { newColor ->
                selectedColor = newColor
            },
            onDismissRequest = { showColorPicker = false }
        )
    }
}

@Composable
private fun TimeChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Box(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectTimeDialog(
    initialTime: LocalTime,
    onTimeSelected: (LocalTime) -> Unit,
    onDismissRequest: () -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialTime.hour,
        initialMinute = initialTime.minute,
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(
                onClick = {
                    onTimeSelected(LocalTime.of(timePickerState.hour, timePickerState.minute))
                    onDismissRequest()
                }
            ) {
                Text(
                    text = stringResource(R.string.action_ok),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.label_enter_time),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                TimeInput(state = timePickerState)
            }
        }
    )
}



@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpandableIconPicker(
    selectedIcon: AppIconType,
    onIconSelected: (AppIconType) -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }

    val iconsToShow = remember(isExpanded) {
        if (isExpanded) AppIconType.entries else AppIconType.entries.take(7)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            iconsToShow.forEach { appIconType  ->
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selectedIcon == appIconType ) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .clickable { onIconSelected(appIconType ) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = appIconType .toImageVector(),
                        contentDescription = appIconType .name,
                        tint = if (selectedIcon == appIconType ) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .clickable { isExpanded = !isExpanded },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.MoreHoriz,
                    contentDescription = if (isExpanded) "Свернуть" else "Показать все",
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}