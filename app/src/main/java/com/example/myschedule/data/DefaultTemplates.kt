package com.example.myschedule.data

import com.example.myschedule.domain.AppIconType
import com.example.myschedule.domain.DayTemplate
import com.example.myschedule.domain.ScheduleItem
import java.time.LocalTime

object DefaultTemplates {

    const val WEEKDAY_TEMPLATE_ID = "default_template_weekday"
    const val WEEKEND_TEMPLATE_ID = "default_template_weekend"

    fun getDefaultTemplates(): List<DayTemplate> {
        val weekdayTemplate = DayTemplate(
            id = WEEKDAY_TEMPLATE_ID,
            name = "Будний день",
            colorHex = 0xFF3F51B5L,
            items = listOf(
                ScheduleItem.MiniEvent(
                    id = "default_mini_coffee",
                    title = "Утренний кофе",
                    iconType = AppIconType.COFFEE,
                    startTime = LocalTime.of(8, 30)
                ),
                ScheduleItem.Event(
                    id = "default_event_work",
                    title = "Работа / Проект",
                    iconType = AppIconType.WORK,
                    startTime = LocalTime.of(9, 0),
                    endTime = LocalTime.of(18, 0),
                    colorHex = 0xFF3F51B5L
                ),
                ScheduleItem.Event(
                    id = "default_event_lunch",
                    title = "Обед",
                    iconType = AppIconType.LUNCH,
                    startTime = LocalTime.of(13, 0),
                    endTime = LocalTime.of(14, 0),
                    colorHex = 0xFFFF9800L
                )
            )
        )

        val weekendTemplate = DayTemplate(
            id = WEEKEND_TEMPLATE_ID,
            name = "Выходной день",
            colorHex = 0xFF4CAF50L,
            items = listOf(
                ScheduleItem.MiniEvent(
                    id = "default_mini_fitness",
                    title = "Зарядка / Разминка",
                    iconType = AppIconType.FITNESS,
                    startTime = LocalTime.of(10, 0)
                ),
                ScheduleItem.Event(
                    id = "default_event_walk",
                    title = "Отдых",
                    iconType = AppIconType.HOME,
                    startTime = LocalTime.of(12, 0),
                    endTime = LocalTime.of(15, 0),
                    colorHex = 0xFF4CAF50L
                )
            )
        )

        return listOf(weekdayTemplate, weekendTemplate)
    }
}