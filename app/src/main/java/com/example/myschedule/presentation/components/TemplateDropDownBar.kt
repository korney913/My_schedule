package com.example.myschedule.presentation.components


import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.myschedule.R
import com.example.myschedule.domain.DayTemplate
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun TemplateDropdownBar(
    templates: List<DayTemplate>,
    dayBoundsMap: Map<LocalDate, Rect>,
    selectedTemplate: DayTemplate?,
    onSaveTemplate: (DayTemplate) -> Unit,
    onTemplateClick: (DayTemplate) -> Unit,
    onTemplateDroppedOnDate: (DayTemplate, LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    var showAddTemplateSheet by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.title_day_template),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null
                )
            }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
            ) {
                templates.forEach { template ->
                    TemplateRowItem(
                        template = template,
                        isSelected = template.id == selectedTemplate?.id,
                        dayBoundsMap = dayBoundsMap,
                        onClick = { onTemplateClick(template) },
                        onDropOnDate = { targetDate ->
                            onTemplateDroppedOnDate(template, targetDate)
                        },
                        onChangeTemplate = { newTemplate ->
                            onSaveTemplate(newTemplate)
                        }
                    )
                }
                IconAndTextButton(
                    icon = Icons.Default.Add,
                    modifier = Modifier,
                    onClick = { showAddTemplateSheet = true },
                    text = stringResource(R.string.action_add_template)
                )
            }
        }
    }
    if (showAddTemplateSheet) {
        AddTemplateBottomSheet(
            onDismissRequest = {
                showAddTemplateSheet = false
            },
            onSaveTemplate = { newTemplate ->
                onSaveTemplate(newTemplate)
                showAddTemplateSheet = false
            }
        )
    }
}
}

@Composable
private fun TemplateRowItem(
    template: DayTemplate,
    isSelected: Boolean,
    dayBoundsMap: Map<LocalDate, Rect>,
    onClick: () -> Unit,
    onDropOnDate: (LocalDate) -> Unit,
    onChangeTemplate: (DayTemplate) -> Unit,
) {
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var isDragging by remember { mutableStateOf(false) }
    var boxPositionInWindow by remember { mutableStateOf(Offset.Zero) }

    var showColorPicker by remember { mutableStateOf(false) }
    val templateColor = remember(template.colorHex) {
        Color(template.colorHex.toInt())
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .then(
                if (isSelected) Modifier.border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(12.dp)
                ) else Modifier
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(dragOffset.x.roundToInt(), dragOffset.y.roundToInt()) }
                .size(28.dp)
                .clickable(onClick = {
                    onClick()
                    showColorPicker = true
                })
                .onGloballyPositioned { coordinates ->
                    if (!isDragging) {
                        boxPositionInWindow = coordinates.boundsInWindow().center
                    }                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = {
                            isDragging = true
                        },
                        onDragEnd = {
                            isDragging = false
                            val dropPoint = boxPositionInWindow + dragOffset
                            val targetDay = dayBoundsMap.entries.firstOrNull { (_, bounds) ->
                                bounds.contains(dropPoint)
                            }?.key
                            if (targetDay != null) {
                                onDropOnDate(targetDay)
                            }
                            dragOffset = Offset.Zero
                        },
                        onDragCancel = {
                            isDragging = false
                            dragOffset = Offset.Zero
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            dragOffset += dragAmount
                        }
                    )
                }
                .background(Color(template.colorHex.toInt()), RoundedCornerShape(8.dp))
                .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = template.name,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
    if (showColorPicker) {
        RgbColorPickerDialog(
            initialColor = templateColor,
            onColorSelected = { newColor ->
                onChangeTemplate(template.copy(colorHex = newColor.toArgb().toLong()))
            },
            onDismissRequest = { showColorPicker = false }
        )
    }
}