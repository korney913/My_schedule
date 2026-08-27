package com.example.myschedule.data

import com.example.myschedule.data.local.entity.EventEntity
import com.example.myschedule.data.local.entity.TemplateEntity
import java.time.LocalDate
import com.example.myschedule.domain.AppIconType
import com.example.myschedule.domain.DayTemplate
import com.example.myschedule.domain.ScheduleItem
import com.google.firebase.firestore.DocumentSnapshot
import java.time.LocalTime


fun EventEntity.toDomainModel(): ScheduleItem {
    return if (isMini) {
        ScheduleItem.MiniEvent(
            id = id,
            title = title,
            iconType = AppIconType.fromKey(icon),
            startTime = startTime
        )
    } else {
        ScheduleItem.Event(
            id = id,
            title = title,
            iconType = AppIconType.fromKey(icon),
            startTime = startTime,
            endTime = endTime ?: startTime.plusHours(1),
            colorHex = colorHex ?: 0xFF3F51B5L
        )
    }
}




fun ScheduleItem.toEventEntity(date: LocalDate?, templateId: String?): EventEntity {
    return when (this) {
        is ScheduleItem.Event -> EventEntity(
            id = id,
            title = title,
            icon = iconType.name,
            startTime = startTime,
            endTime = endTime,
            colorHex = colorHex,
            isMini = false,
            date = date,
            templateId = templateId
        )
        is ScheduleItem.MiniEvent -> EventEntity(
            id = id,
            title = title,
            icon = iconType.name,
            startTime = startTime,
            endTime = null,
            colorHex = null,
            isMini = true,
            date = date,
            templateId = templateId
        )
    }
}



fun EventEntity.toFirebaseMap(): Map<String, Any?> {
    return mapOf(
        "id" to id,
        "title" to title,
        "icon" to icon,
        "startTime" to startTime.toString(),
        "endTime" to endTime?.toString(),
        "colorHex" to colorHex,
        "isMini" to isMini,
        "date" to date?.toString(),
        "templateId" to templateId
    )
}


fun DocumentSnapshot.toEventEntity(): EventEntity {
    val isMini = getBoolean("isMini") ?: false
    val id = getString("id")?:""
    val title = getString("title") ?: ""
    val iconKey = getString("icon")
    val startTimeStr = getString("startTime")
    val dateStr = getString("date")
    val templateId = getString("templateId")

    val startTime = startTimeStr?.let { runCatching { LocalTime.parse(it) }.getOrNull() } ?: LocalTime.of(9, 0)
    val date = dateStr?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    val endTime = if (!isMini) {
        val endTimeStr = getString("endTime")
        endTimeStr?.let { runCatching { LocalTime.parse(it) }.getOrNull() } ?: startTime.plusHours(1)
    } else null

    val colorHex = if (!isMini) {
        getLong("colorHex") ?: 0xFF3F51B5
    } else null
    return EventEntity(
        id = id,
        title = title,
        icon = iconKey,
        startTime = startTime,
        endTime = endTime,
        colorHex = colorHex,
        isMini = isMini,
        date = date,
        templateId = templateId
    )
}


fun TemplateEntity.toDomainModel(items: List<ScheduleItem> = emptyList()): DayTemplate {
    return DayTemplate(
        id = id,
        name = name,
        colorHex = colorHex,
        items = items,
        appliedDates = appliedDates
    )
}

fun DayTemplate.toEventEntity(): TemplateEntity {
    return TemplateEntity(
        id = id,
        name = name,
        colorHex = colorHex,
        appliedDates = appliedDates
    )
}

fun TemplateEntity.toFirebaseMap(): Map<String, Any?> {
    return mapOf(
        "id" to id,
        "name" to name,
        "colorHex" to colorHex,
        "appliedDates" to appliedDates.map { it.toString() }
    )
}

fun DocumentSnapshot.toTemplateEntity(): TemplateEntity {
    val datesList = (get("appliedDates") as? List<*>)
        ?.mapNotNull { runCatching { LocalDate.parse(it.toString()) }.getOrNull() }
        ?: emptyList()

    return TemplateEntity(
        id = getString("id") ?: id,
        name = getString("name") ?: "",
        colorHex = getLong("colorHex") ?: 0xFF3F51B5L,
        appliedDates = datesList
    )
}