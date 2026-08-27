package com.example.myschedule.domain

import java.time.LocalDate

data class DayTemplate(
    val id: String,
    val name: String,
    val colorHex: Long,
    val items: List<ScheduleItem>,
    val appliedDates: List<LocalDate> = emptyList()
)

