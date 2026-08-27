package com.example.myschedule.data.repository

import com.example.myschedule.data.FirebaseDataSource
import com.example.myschedule.data.local.dao.EventDao
import com.example.myschedule.data.toDomainModel
import com.example.myschedule.data.toEventEntity
import com.example.myschedule.domain.ScheduleItem
import com.example.myschedule.domain.ScheduleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScheduleRepositoryImpl @Inject constructor(
    private val eventDao: EventDao,
    private val firebaseDataSource: FirebaseDataSource
) : ScheduleRepository {

    override fun getEventsForDate(date: LocalDate): Flow<List<ScheduleItem>> {
        return eventDao.getEventsForDate(date).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun saveItem(item: ScheduleItem, date: LocalDate) {
        val entity = item.toEventEntity(date, null)
        // 1. Быстро сохраняем локально (Offline-First)
        eventDao.insertEvent(entity)

        // 2. Фоново отправляем в сеть
        runCatching {
            firebaseDataSource.saveEvent(entity)
        }
    }

    override suspend fun saveItems(items: List<ScheduleItem>, date: LocalDate) {
        val entities = items.map { item ->
            item.toEventEntity(date, templateId = null)
        }
        eventDao.insertEvents(entities)
        runCatching {
            entities.forEach { entity ->
                firebaseDataSource.saveEvent(entity)
            }
        }.onFailure { it.printStackTrace() }
    }

    override suspend fun deleteItem(itemId: String) {
        // 1. Удаляем локально
        eventDao.deleteEventById(itemId)

        // 2. Удаляем из сети
        runCatching {
            firebaseDataSource.deleteEvent(itemId)
        }
    }

    override suspend fun deleteEventsForDate(date: LocalDate) {
        val events = eventDao.getEventsForDate(date).first()
        eventDao.deleteEventsForDate(date)
        runCatching {
            events.forEach { event ->
                firebaseDataSource.deleteEvent(event.id)
            }
        }.onFailure { it.printStackTrace() }
    }

    // --- СИНХРОНИЗАЦИЯ И ОЧИСТКА ---

    override suspend fun syncFutureEvents() {
        runCatching {
            // 1. Скачиваем и сохраняем обычные события
            val futureEvents = firebaseDataSource.getFutureEvents(LocalDate.now())
            futureEvents.forEach { entity ->
                eventDao.insertEvent(entity)
            }
        }
    }

    override suspend fun clearLocalEvents() {
        eventDao.deleteAllEvents()
    }
}