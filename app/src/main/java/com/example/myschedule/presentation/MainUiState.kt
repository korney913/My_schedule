package com.example.myschedule.presentation

import com.example.myschedule.domain.DayTemplate
import com.example.myschedule.domain.ScheduleItem
import com.example.myschedule.domain.User
import java.time.LocalDate
import java.util.Locale

data class MainUiState(
    val selectedDate: LocalDate? = LocalDate.now(),
    val selectedTemplate: DayTemplate? = null,
    val items: List<ScheduleItem> = emptyList(),
    val templates: List<DayTemplate> = emptyList(),
    val appliedTemplates: Map<LocalDate, DayTemplate> = emptyMap(),
    val currentUser: User? = null,
    val pendingTemplateApply: PendingApply? = null,
    val showOnboarding: Boolean = false,
    val isDarkThemePref: Boolean? = null,
    val languageTag: String = Locale.getDefault().language,
    val isLoading: Boolean = true
)