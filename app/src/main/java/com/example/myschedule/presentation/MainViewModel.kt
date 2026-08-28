package com.example.myschedule.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myschedule.R
import com.example.myschedule.data.local.AppPreferences
import com.example.myschedule.domain.ScheduleItem
import com.example.myschedule.domain.AuthRepository
import com.example.myschedule.domain.DayTemplate
import com.example.myschedule.domain.ScheduleRepository
import com.example.myschedule.domain.TemplateRepository
import com.example.myschedule.presentation.util.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class PendingApply(val template: DayTemplate, val targetDate: LocalDate)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val scheduleRepository: ScheduleRepository,
    private val templateRepository: TemplateRepository,
    private val authRepository: AuthRepository,
    private val appPreferences: AppPreferences
) : ViewModel() {
    private val _selectedDate = MutableStateFlow<LocalDate?>(LocalDate.now())
    private val _selectedTemplate = MutableStateFlow<DayTemplate?>(null)
    private val _pendingTemplateApply = MutableStateFlow<PendingApply?>(null)
    private val _userMessage = MutableSharedFlow<UiText>()
    val userMessage: SharedFlow<UiText> = _userMessage.asSharedFlow()

    private val itemsFlow: Flow<List<ScheduleItem>> = combine(
        _selectedDate,
        _selectedTemplate
    ) { date, activeTemplate ->
        activeTemplate to date
    }.flatMapLatest { (activeTemplate, date) ->
        if (activeTemplate != null) {
            templateRepository.getEventsForTemplate(activeTemplate.id)
        } else if (date != null) {
            scheduleRepository.getEventsForDate(date)
        } else {
            flowOf(emptyList())
        }
    }
    private val templatesFlow: Flow<List<DayTemplate>> = templateRepository.getTemplates()

    private val selectionFlow = combine(
        _selectedDate,
        _selectedTemplate,
        _pendingTemplateApply
    ) { date, template, pendingApply ->
        Triple(date, template, pendingApply)
    }

    private val settingsFlow = combine(
        appPreferences.isFirstLaunch,
        appPreferences.isDarkTheme,
        appPreferences.languageTag
    ) { isFirstLaunch, isDarkTheme, languageTag ->
        Triple(isFirstLaunch, isDarkTheme, languageTag)
    }

    val uiState: StateFlow<MainUiState> = combine(
        selectionFlow,
        authRepository.currentUser,
        templatesFlow,
        itemsFlow,
        settingsFlow
    ) { (date, template, pendingApply), user, templatesList, itemsList, (isFirstLaunch, isDarkThemePref, languageTag) ->

        val appliedMap = mutableMapOf<LocalDate, DayTemplate>()
        templatesList.forEach { dayTemplate ->
            dayTemplate.appliedDates.forEach { dateItem ->
                appliedMap[dateItem] = dayTemplate
            }
        }

        MainUiState(
            selectedDate = date,
            selectedTemplate = template,
            pendingTemplateApply = pendingApply,
            currentUser = user,
            templates = templatesList,
            appliedTemplates = appliedMap,
            items = itemsList,
            showOnboarding = isFirstLaunch,
            isDarkThemePref = isDarkThemePref,
            languageTag = languageTag,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    fun toggleTheme(isDark: Boolean) {
        viewModelScope.launch {
            appPreferences.setDarkTheme(isDark)
        }
    }

    fun setLanguage(newLanguage: String) {
        viewModelScope.launch {
            appPreferences.setLanguageTag(newLanguage)
        }
    }
    init {
        syncData(false)
    }
    fun onDateSelected(date: LocalDate) {
        _selectedDate.value = date
        _selectedTemplate.value = null
    }

    fun onTemplateSelected(template: DayTemplate) {
        _selectedTemplate.value = template
        _selectedDate.value = null
    }
    fun saveItem(item: ScheduleItem) {
        viewModelScope.launch {
            try {
                val activeTemplate = _selectedTemplate.value
                val currentDate = _selectedDate.value

                if (activeTemplate != null) {
                    templateRepository.saveItemToTemplate(item, activeTemplate.id)
                } else if (currentDate != null) {
                    scheduleRepository.saveItem(item, currentDate)
                }
            } catch (e: Exception) {
                _userMessage.emit(UiText.StringResource(R.string.error_save_failed, e.localizedMessage))
            }
        }
    }
    fun saveItems(itemsList: List<ScheduleItem>) {
        viewModelScope.launch {
            try {
                val activeTemplate = _selectedTemplate.value
                val currentDate = _selectedDate.value

                if (activeTemplate != null) {
                    templateRepository.saveItemsToTemplate(itemsList, activeTemplate.id)
                } else if (currentDate != null) {
                    scheduleRepository.saveItems(itemsList, currentDate)
                }

            } catch (e: Exception) {
                _userMessage.emit(UiText.StringResource(R.string.error_update_chain_failed))
            }
        }
    }
    fun deleteItem(item: ScheduleItem) {
        viewModelScope.launch {
            try {
                scheduleRepository.deleteItem(item.id)
                _userMessage.emit(UiText.StringResource(R.string.success_record_deleted, item.title))
            } catch (e: Exception) {
                _userMessage.emit(UiText.StringResource(R.string.error_delete_failed))
            }
        }
    }
    fun syncData(newSignIn: Boolean) {
        viewModelScope.launch {
            try {
                templateRepository.syncTemplates()
                scheduleRepository.syncFutureEvents()
                if(newSignIn) {
                    templateRepository.seedDefaultTemplatesIfEmpty()
                }
            } catch (e: Exception) {
                _userMessage.emit(UiText.StringResource(R.string.error_cloud_sync_failed))
            }
        }
    }

    fun saveTemplate(template: DayTemplate) {
        viewModelScope.launch {
            try {
                templateRepository.saveTemplate(template)
                _selectedTemplate.value = template
                _selectedDate.value = null
                _userMessage.emit(UiText.StringResource(R.string.success_template_saved,template.name))
            } catch (e: Exception) {
                _userMessage.emit(UiText.StringResource(R.string.error_save_template_failed))
            }
        }
    }
    fun deleteTemplate(template: DayTemplate) {
        viewModelScope.launch {
            try {
                templateRepository.deleteTemplate(template.id)
                _userMessage.emit(UiText.StringResource(R.string.success_template_deleted,template.name))
            } catch (e: Exception) {
                _userMessage.emit(UiText.StringResource(R.string.error_delete_template_failed))
            }
        }
    }
        fun applyTemplateToDate(template: DayTemplate, targetDate: LocalDate) {
        viewModelScope.launch {
            try {
                val existingEvents = scheduleRepository.getEventsForDate(targetDate).first()
                if (existingEvents.isEmpty()) {
                    templateRepository.applyTemplateToDate(template.id, targetDate)
                    _userMessage.emit(UiText.StringResource(R.string.success_template_applied,targetDate))
                } else {
                    _pendingTemplateApply.value = PendingApply(template, targetDate)
                }
            } catch (e: Exception) {
                _userMessage.emit(UiText.StringResource(R.string.error_check_events_failed))
            }
        }
    }
    fun confirmApplyTemplate() {
        val pending = _pendingTemplateApply.value ?: return
        viewModelScope.launch {
            try {
                scheduleRepository.deleteEventsForDate(pending.targetDate)
                templateRepository.applyTemplateToDate(pending.template.id, pending.targetDate)
                _userMessage.emit(UiText.StringResource(R.string.success_template_applied,pending.targetDate))
            } catch (e: Exception) {
                _userMessage.emit(UiText.StringResource(R.string.error_apply_template_failed))
            } finally {
                _pendingTemplateApply.value = null
            }
        }
    }

    fun dismissApplyTemplate() {
        _pendingTemplateApply.value = null
    }

    fun dismissOnboarding() {
        viewModelScope.launch {
            appPreferences.setFirstLaunchCompleted()
        }
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            val result = authRepository.signInWithGoogleToken(idToken)
            if (result.isSuccess) {
                scheduleRepository.clearLocalEvents()
                templateRepository.clearLocalTemplates()
                syncData(true)
                _userMessage.emit(UiText.StringResource(R.string.success_sign_in))
            } else {
                _userMessage.emit(UiText.StringResource(R.string.error_sign_in_failed))
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            try {
                scheduleRepository.clearLocalEvents()
                templateRepository.clearLocalTemplates()
                authRepository.signOut()
                _userMessage.emit(UiText.StringResource(R.string.success_sign_out))
            } catch (e: Exception) {
                _userMessage.emit(UiText.StringResource(R.string.error_sign_out_failed))
            }
        }
    }
}
