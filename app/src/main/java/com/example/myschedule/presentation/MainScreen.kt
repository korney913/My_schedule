package com.example.myschedule.presentation

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myschedule.R
import com.example.myschedule.domain.ScheduleItem
import com.example.myschedule.presentation.components.AddEventBottomSheet
import com.example.myschedule.presentation.components.MyIconButton
import com.example.myschedule.presentation.components.OnboardingDialog
import com.example.myschedule.presentation.components.TemplateDropdownBar
import com.example.myschedule.presentation.schedule.ScheduleScreen
import kotlinx.coroutines.flow.collectLatest
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale



@Composable
fun MainScreen(viewModel: MainViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()
    var showAddSheet by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<ScheduleItem?>(null) }
    val dayBoundsMap = remember { mutableStateMapOf<LocalDate, Rect>() }
    val snackbarHostState = remember { SnackbarHostState() }
    val systemIsDark = isSystemInDarkTheme()
    val isDarkTheme = uiState.isDarkThemePref ?: systemIsDark
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val fullDate = remember(locale) {
        DateTimeFormatter.ofPattern("d MMMM yyyy", locale)
    }
    LaunchedEffect(uiState.languageTag) {
        val currentTags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        if (currentTags != uiState.languageTag) {
            val appLocales = LocaleListCompat.forLanguageTags(uiState.languageTag)
            AppCompatDelegate.setApplicationLocales(appLocales)
        }
    }
    LaunchedEffect(viewModel.userMessage) {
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
                    currentUser = uiState.currentUser,
                    selectedDate = uiState.selectedDate,
                    isDarkTheme = isDarkTheme,
                    onThemeChanged = { newIsDark ->
                        viewModel.toggleTheme(newIsDark)
                    },
                    currentLanguage = uiState.languageTag,
                    onLanguageChanged = { newLang ->
                        viewModel.setLanguage(newLang)
                    },
                    dayBoundsMap = dayBoundsMap,
                    appliedTemplates = uiState.appliedTemplates ,
                    onDateSelected = { clickedDate ->
                        viewModel.onDateSelected(clickedDate)
                    },
                    onSignInWithToken = { idToken ->
                        viewModel.signInWithGoogle(idToken)
                    },
                    onSignOutClick = { viewModel.signOut() }
                )
                TemplateDropdownBar(
                    templates = uiState.templates,
                    dayBoundsMap = dayBoundsMap,
                    selectedTemplate = uiState.selectedTemplate,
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
                if(uiState.selectedDate!=null||uiState.selectedTemplate!=null) {
                    Text(
                        modifier = Modifier.padding(start = 18.dp),
                        text = uiState.selectedDate?.format(fullDate) ?: stringResource(R.string.title_template, uiState.selectedTemplate?.name ?: ""),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                ScheduleScreen(
                    items = uiState.items,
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
                    existingItems = uiState.items,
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
            if (uiState.showOnboarding) {
                OnboardingDialog(
                    onDismiss = { viewModel.dismissOnboarding() }
                )
            }
            uiState.pendingTemplateApply?.let { pending ->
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