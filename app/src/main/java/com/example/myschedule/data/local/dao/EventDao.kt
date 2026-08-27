package com.example.myschedule.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myschedule.data.local.entity.EventEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface EventDao {
    @Query("SELECT * FROM schedule_events WHERE date = :date")
    fun getEventsForDate(date: LocalDate): Flow<List<EventEntity>>

    @Query("SELECT * FROM schedule_events WHERE templateId = :templateId")
    fun getEventsForTemplate(templateId: String): Flow<List<EventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: EventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(entities: List<EventEntity>)

    @Query("DELETE FROM schedule_events WHERE date = :date")
    suspend fun deleteEventsForDate(date: LocalDate)

    @Query("DELETE FROM schedule_events WHERE templateId = :templateId")
    suspend fun deleteEventsForTemplate(templateId: String)

    @Query("DELETE FROM schedule_events")
    suspend fun deleteAllEvents()

    @Query("DELETE FROM schedule_events WHERE id = :id")
    suspend fun deleteEventById(id: String)
}