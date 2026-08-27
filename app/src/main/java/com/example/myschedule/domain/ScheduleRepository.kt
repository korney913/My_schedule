package com.example.myschedule.domain

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface ScheduleRepository {
    fun getEventsForDate(date: LocalDate): Flow<List<ScheduleItem>>
    suspend fun saveItem(item: ScheduleItem, date: LocalDate)
    suspend fun saveItems(items: List<ScheduleItem>, date: LocalDate)
    suspend fun deleteItem(itemId: String)
    suspend fun deleteEventsForDate(date: LocalDate)
    suspend fun syncFutureEvents()
    suspend fun clearLocalEvents()
}