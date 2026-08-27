package com.example.myschedule.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myschedule.R
import com.example.myschedule.domain.ScheduleItem
import com.example.myschedule.presentation.components.AddEventBottomSheet
import com.example.myschedule.presentation.components.MyIconButton
import com.example.myschedule.presentation.components.TemplateDropdownBar
import com.example.myschedule.presentation.schedule.ScheduleScreen
import kotlinx.coroutines.flow.collectLatest
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale



@Composable
fun MainScreen(viewModel: MainViewModel = hiltViewModel()) {
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val selectedTemplate by viewModel.selectedTemplate.collectAsStateWithLifecycle()
    val items by viewModel.items.collectAsStateWithLifecycle() // Единый поток элементов
    val templates by viewModel.templates.collectAsStateWithLifecycle()
    val appliedTemplates by viewModel.appliedTemplates.collectAsStateWithLifecycle()
    val pendingApply by viewModel.pendingTemplateApply.collectAsStateWithLifecycle()

    val scrollState = rememberScrollState()
    var showAddSheet by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<ScheduleItem?>(null) }
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val dayBoundsMap = remember { mutableStateMapOf<LocalDate, Rect>() }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val fullDate = remember { DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.getDefault()) }

    LaunchedEffect(Unit) {
        viewModel.userMessage.collectLatest { message ->
            snackbarHostState.showSnackbar(message.asString(context))
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(innerPadding)
            ) {
                CalendarScreen(
                    currentUser = currentUser,
                    selectedDate = selectedDate,
                    dayBoundsMap = dayBoundsMap,
                    appliedTemplates = appliedTemplates ,
                    onDateSelected = { clickedDate ->
                        viewModel.onDateSelected(clickedDate)
                    },
                    onSignInWithToken = { idToken ->
                        viewModel.signInWithGoogle(idToken)
                    },
                    onSignOutClick = { viewModel.signOut() }
                )
                TemplateDropdownBar(
                    templates = templates,
                    dayBoundsMap = dayBoundsMap,
                    selectedTemplate = selectedTemplate,
                    onSaveTemplate = { newTemplate ->
                        viewModel.saveTemplate(newTemplate)
                    },
                    onDeleteTemplate = { template ->
                        viewModel.deleteTemplate(template)
                    },
                    onTemplateClick = { template ->
                        viewModel.onTemplateSelected(template)
                    },
                    onTemplateDroppedOnDate = { template, targetDate ->
                        viewModel.applyTemplateToDate(template, targetDate)
                    }
                )
                if(selectedDate!=null||selectedTemplate!=null) {
                    Text(
                        modifier = Modifier.padding(start = 18.dp),
                        text = selectedDate?.format(fullDate) ?: stringResource(R.string.title_template, selectedTemplate?.name ?: ""),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                ScheduleScreen(
                    items = items,
                    onItemClick = { item ->
                        itemToEdit =
                            item
                        showAddSheet = true
                    },
                    onItemTimeChanged = { updatedItem ->
                        viewModel.saveItem(updatedItem)
                    },
                    onCascadeEventsChanged = { cascadeList ->
                        viewModel.saveItems(cascadeList)
                    }
                )
            }
            MyIconButton(
                icon = Icons.Default.Add,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp),
                onClick = { showAddSheet = true }
            )

            if (showAddSheet) {
                AddEventBottomSheet(
                    existingItems = items,
                    itemToEdit = itemToEdit,
                    onDismissRequest = {
                        itemToEdit = null
                        showAddSheet = false
                    },
                    onSaveItem = { newItem ->
                        viewModel.saveItem(newItem)
                        showAddSheet = false
                        itemToEdit = null
                    },
                    onDeleteItem = { item ->
                        viewModel.deleteItem(item)
                    }
                )
            }
            pendingApply?.let { pending ->
                val formattedDate = pending.targetDate.format(fullDate)
                AlertDialog(
                    onDismissRequest = { viewModel.dismissApplyTemplate() },
                    title = { Text(stringResource(R.string.apply_template)) },
                    text = {
                        Text(stringResource(id = R.string.dialog_clear_day_message, formattedDate))
                    },
                    confirmButton = {
                        TextButton(
                            onClick = { viewModel.confirmApplyTemplate() }
                        ) {
                            Text(stringResource(R.string.dialog_clear_day_confirm))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.dismissApplyTemplate() }) {
                            Text(stringResource(R.string.dialog_clear_day_cancel))
                        }
                    }
                )
            }
        }
    }
}