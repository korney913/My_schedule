package com.example.myschedule.domain

import java.time.LocalTime

sealed interface ScheduleItem {
    val id: String
    val title: String
    val iconType: AppIconType
    val startTime: LocalTime

    data class Event(
        override val id: String,
        override val title: String,
        override val iconType: AppIconType,
        override val startTime: LocalTime,
        val endTime: LocalTime,
        val colorHex: Long
    ) : ScheduleItem

    data class MiniEvent(
        override val id: String,
        override val title: String,
        override val iconType: AppIconType,
        override val startTime: LocalTime
    ) : ScheduleItem
}