package com.example.myschedule.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "day_templates")
data class TemplateEntity(
    @PrimaryKey val id: String,
    val name: String,
    val colorHex: Long,
    val appliedDates: List<LocalDate> = emptyList()
)