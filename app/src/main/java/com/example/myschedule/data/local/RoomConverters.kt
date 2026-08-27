package com.example.myschedule.data.local

import androidx.room.TypeConverter
import java.time.LocalDate
import java.time.LocalTime

class RoomConverters {
    @TypeConverter
    fun fromLocalTime(time: LocalTime?): String? = time?.toString()

    @TypeConverter
    fun toLocalTime(value: String?): LocalTime? = value?.let { LocalTime.parse(it) }

    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String? = date?.toString()

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? = value?.let { LocalDate.parse(it) }

    @TypeConverter
    fun fromLocalDateList(dates: List<LocalDate>?): String? {
        return dates?.joinToString(",") { it.toString() }
    }

    @TypeConverter
    fun toLocalDateList(value: String?): List<LocalDate> {
        if (value.isNullOrBlank()) return emptyList()
        return value.split(",").mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
    }
}