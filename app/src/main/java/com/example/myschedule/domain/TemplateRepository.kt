package com.example.myschedule.domain

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface TemplateRepository {
    fun getTemplates(): Flow<List<DayTemplate>>
    fun getEventsForTemplate(templateId: String): Flow<List<ScheduleItem>>
    suspend fun saveTemplate(template: DayTemplate)
    suspend fun saveItemToTemplate(item: ScheduleItem, templateId: String)
    suspend fun saveItemsToTemplate(items: List<ScheduleItem>, templateId: String)
    suspend fun deleteTemplate(templateId: String)
    suspend fun deleteEventsForTemplate(templateId: String)
    suspend fun deleteTemplateFromDate(targetDate: LocalDate)
    suspend fun applyTemplateToDate(templateId: String, targetDate: LocalDate)
    suspend fun syncTemplates()
    suspend fun seedDefaultTemplatesIfEmpty()
    suspend fun clearLocalTemplates()
}