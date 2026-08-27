package com.example.myschedule.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalTime

@Entity(tableName = "schedule_events")
data class EventEntity(
    @PrimaryKey val id: String,
    val title: String,
    val icon: String? = null,
    val startTime: LocalTime,
    val endTime: LocalTime? = null,
    val colorHex: Long? = null,
    val date: LocalDate? = null,
    val isMini: Boolean = false,
    val templateId: String? = null
)