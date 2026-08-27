package com.example.myschedule.data.repository

import com.example.myschedule.data.FirebaseDataSource
import com.example.myschedule.data.DefaultTemplates
import com.example.myschedule.data.local.dao.EventDao
import com.example.myschedule.data.local.dao.TemplateDao
import com.example.myschedule.data.toDomainModel
import com.example.myschedule.data.toEventEntity
import com.example.myschedule.domain.DayTemplate
import com.example.myschedule.domain.ScheduleItem
import com.example.myschedule.domain.TemplateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TemplateRepositoryImpl @Inject constructor(
    private val templateDao: TemplateDao,
    private val eventDao: EventDao,
    private val firebaseDataSource: FirebaseDataSource
) : TemplateRepository {

    override fun getTemplates(): Flow<List<DayTemplate>> {
        return templateDao.getAllTemplates().flatMapLatest { templateEntities ->
            if (templateEntities.isEmpty()) {
                flowOf(emptyList())
            } else {
                val templateFlows = templateEntities.map { templateEntity ->
                    eventDao.getEventsForTemplate(templateEntity.id).map { eventEntities ->
                        val scheduleItems = eventEntities.map { it.toDomainModel() }
                        templateEntity.toDomainModel(items = scheduleItems)
                    }
                }
                combine(templateFlows) { templatesArray ->
                    templatesArray.toList()
                }
            }
        }
    }

    override suspend fun saveTemplate(template: DayTemplate) {
        val entity = template.toEventEntity()
        templateDao.insertTemplate(entity)
        runCatching {
            firebaseDataSource.saveTemplate(entity)
        }
    }

    override suspend fun saveItemToTemplate(item: ScheduleItem, templateId: String) {
        val entity = item.toEventEntity(date = null, templateId = templateId)
        eventDao.insertEvent(entity)
        runCatching {
            firebaseDataSource.saveEvent(entity)
        }
    }

    override suspend fun saveItemsToTemplate(items: List<ScheduleItem>, templateId: String) {
        val entities = items.map { item ->
            item.toEventEntity(date = null, templateId = templateId)
        }
        eventDao.insertEvents(entities)
        runCatching {
            entities.forEach { entity ->
                firebaseDataSource.saveEvent(entity)
            }
        }.onFailure { it.printStackTrace() }
    }

    override suspend fun deleteTemplate(templateId: String) {
        templateDao.deleteTemplateById(templateId)
        runCatching {
            firebaseDataSource.deleteTemplate(templateId)
        }
    }

    override suspend fun deleteEventsForTemplate(templateId: String) {
        val events = eventDao.getEventsForTemplate(templateId).first()
        eventDao.deleteEventsForTemplate(templateId)
        runCatching {
            events.forEach { event ->
                firebaseDataSource.deleteEvent(event.id)
            }
        }.onFailure { it.printStackTrace() }
    }

    override fun getEventsForTemplate(templateId: String): Flow<List<ScheduleItem>> {
        return eventDao.getEventsForTemplate(templateId).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun applyTemplateToDate(templateId: String, targetDate: LocalDate) {
        deleteTemplateFromDate(targetDate)

        val templateEntities = templateDao.getAllTemplates().first()
        val templateEntity = templateEntities.find { it.id == templateId }

        if (templateEntity != null && !templateEntity.appliedDates.contains(targetDate)) {
            val updatedTemplate = templateEntity.copy(
                appliedDates = templateEntity.appliedDates + targetDate
            )
            templateDao.insertTemplate(updatedTemplate)
            runCatching { firebaseDataSource.saveTemplate(updatedTemplate) }
        }

        val templateEvents = eventDao.getEventsForTemplate(templateId).first()
        val clonedEntities = templateEvents.map { eventEntity ->
            eventEntity.copy(
                id = UUID.randomUUID().toString(),
                date = targetDate,
                templateId = null
            )
        }
        eventDao.insertEvents(clonedEntities)
        runCatching {
            clonedEntities.forEach { firebaseDataSource.saveEvent(it) }
        }
    }

    override suspend fun deleteTemplateFromDate(targetDate: LocalDate) {
        val allTemplates = templateDao.getAllTemplates().first()
        allTemplates.forEach { template ->
            if (template.appliedDates.contains(targetDate)) {
                val updatedOldTemplate = template.copy(
                    appliedDates = template.appliedDates - targetDate
                )
                templateDao.insertTemplate(updatedOldTemplate)
                runCatching { firebaseDataSource.saveTemplate(updatedOldTemplate) }
            }
        }
    }
    override suspend fun syncTemplates() {
        runCatching {
            val remoteTemplates = firebaseDataSource.getTemplates()
            remoteTemplates.forEach { templateEntity ->
                templateDao.insertTemplate(templateEntity)
            }
        }
    }
    override suspend fun seedDefaultTemplatesIfEmpty() {
        val existingTemplates = templateDao.getAllTemplates().firstOrNull() ?: emptyList()

        if (existingTemplates.isEmpty()) {
            val defaultTemplates = DefaultTemplates.getDefaultTemplates()

            defaultTemplates.forEach { template ->
                saveTemplate(template)

                template.items.forEach { item ->
                    saveItemToTemplate(item, template.id)
                }
            }
        }
    }
    override suspend fun clearLocalTemplates() {
        templateDao.deleteAllTemplates()
    }
}