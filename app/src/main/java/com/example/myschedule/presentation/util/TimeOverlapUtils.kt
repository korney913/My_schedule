package com.example.myschedule.presentation.util

import androidx.compose.ui.unit.Dp
import com.example.myschedule.domain.ScheduleItem
import java.time.LocalTime

private const val DAY_MINUTES = 1440L

private data class Interval(
    val id: String,
    var start: Long,
    var end: Long,
    val duration: Long,
    val original: ScheduleItem
)

fun getEventDurationMinutes(startTime: LocalTime, endTime: LocalTime): Long {
    val startMin = startTime.hour * 60L + startTime.minute
    var endMin = endTime.hour * 60L + endTime.minute
    if (endMin <= startMin) {
        endMin = DAY_MINUTES
    }
    return (endMin - startMin).coerceAtLeast(15L)
}

fun ScheduleItem.getDurationMinutes(slotGapMinutes: Long): Long {
    return when (this) {
        is ScheduleItem.Event -> getEventDurationMinutes(this.startTime, this.endTime)
        is ScheduleItem.MiniEvent -> slotGapMinutes
    }
}

@Suppress("UNCHECKED_CAST")
fun <T : ScheduleItem> resolveCollisions(
    targetItem: T,
    allItems: List<ScheduleItem>,
    rawStartMin: Long? = null,
    slotGapMinutes: Long = 45L
): List<T>? {
    val duration = targetItem.getDurationMinutes(slotGapMinutes)
    if (duration > DAY_MINUTES || duration <= 0) return null

    val initialStart = rawStartMin ?: (targetItem.startTime.hour * 60L + targetItem.startTime.minute)
    val center = initialStart + duration / 2.0

    val otherItems = allItems
        .filter { it.id != targetItem.id && it::class == targetItem::class }
        .map { item ->
            val s = timeToMinutes(item.startTime)
            val d = item.getDurationMinutes(slotGapMinutes)
            Interval(item.id, s, s + d, d, item)
        }

    if (center < 0) {
        val target = Interval(targetItem.id, 0L, duration, duration, targetItem)
        val below = otherItems.sortedBy { it.start }
        val chain = mutableListOf<Interval>()
        chain.add(target)
        chain.addAll(below)

        for (i in 1 until chain.size) {
            val minStart = chain[i - 1].end
            if (chain[i].start < minStart) {
                chain[i].start = minStart
                chain[i].end = chain[i].start + chain[i].duration
            }
        }

        if (chain.last().end > DAY_MINUTES) {
            return null
        }
        return chain.map { it.toUpdatedItem<T>() }
    }

    if (center > DAY_MINUTES) {
        val target = Interval(targetItem.id, DAY_MINUTES - duration, DAY_MINUTES, duration, targetItem)
        val above = otherItems.sortedBy { it.start }
        val chain = mutableListOf<Interval>()
        chain.addAll(above)
        chain.add(target)

        val targetIndex = chain.lastIndex

        for (i in targetIndex - 1 downTo 0) {
            val maxStart = chain[i + 1].start - chain[i].duration
            if (chain[i].start > maxStart) {
                chain[i].start = maxStart
                chain[i].end = chain[i].start + chain[i].duration
            }
        }

        if (chain[0].start < 0) {
            return null
        }
        return chain.map { it.toUpdatedItem<T>() }
    }

    val proposedStart = initialStart.coerceIn(0L, DAY_MINUTES - duration)
    val proposedEnd = proposedStart + duration

    val target = Interval(targetItem.id, proposedStart, proposedEnd, duration, targetItem)

    val overlapping = otherItems.filter { isOverlapping(it, target) }

    if (overlapping.isEmpty()) {
        return listOf(target.toUpdatedItem())
    }

    val b = overlapping.minByOrNull { it.start }!!
    val centerTarget = target.start + target.duration / 2.0
    val centerB = b.start + b.duration / 2.0

    val wantsToGoAbove = centerTarget < centerB

    if (wantsToGoAbove) {
        val previousEvent = otherItems.filter { it.end <= b.start }.maxByOrNull { it.end }
        val boundAbove = previousEvent?.end ?: 0L
        val availableGap = b.start - boundAbove

        if (availableGap >= target.duration) {
            target.end = b.start
            target.start = target.end - target.duration
            return listOf(target.toUpdatedItem())
        }
    } else {
        val nextEvent = otherItems.filter { it.start >= b.end }.minByOrNull { it.start }
        val boundBelow = nextEvent?.start ?: DAY_MINUTES
        val availableGap = boundBelow - b.end

        if (availableGap >= target.duration) {
            target.start = b.end
            target.end = target.start + target.duration
            return listOf(target.toUpdatedItem())
        }
    }

    return solveCascade(target, otherItems)
}


private fun isOverlapping(a: Interval, b: Interval): Boolean {
    return a.start < b.end && a.end > b.start
}

private fun <T : ScheduleItem> solveCascade(
    target: Interval,
    others: List<Interval>
): List<T>? {
    val midTarget = target.start + target.duration / 2.0

    val above = others.filter { (it.start + it.duration / 2.0) < midTarget }.sortedBy { it.start }
    val below = others.filter { (it.start + it.duration / 2.0) >= midTarget }.sortedBy { it.start }

    val lastAbove = above.lastOrNull()
    val firstBelow = below.firstOrNull()

    if (lastAbove != null && firstBelow != null) {
        val idealStart = maxOf(lastAbove.end, target.start)

        if (idealStart + target.duration <= firstBelow.start) {
            target.start = idealStart
        } else {
            target.start = if (midTarget < lastAbove.end) {
                firstBelow.start - target.duration
            } else {
                lastAbove.end
            }
        }
        target.end = target.start + target.duration
    } else if (lastAbove != null) {
        target.start = lastAbove.end
        target.end = target.start + target.duration
    } else if (firstBelow != null) {
        target.end = firstBelow.start
        target.start = target.end - target.duration
    }

    val chain = mutableListOf<Interval>()
    chain.addAll(above)
    val targetIndex = chain.size
    chain.add(target)
    chain.addAll(below)

    val n = chain.size

    for (i in targetIndex - 1 downTo 0) {
        val maxAllowedStart = chain[i + 1].start - chain[i].duration
        if (chain[i].start > maxAllowedStart) {
            chain[i].start = maxAllowedStart
            chain[i].end = chain[i].start + chain[i].duration
        }
    }

    for (i in targetIndex + 1 until n) {
        val minAllowedStart = chain[i - 1].end
        if (chain[i].start < minAllowedStart) {
            chain[i].start = minAllowedStart
            chain[i].end = chain[i].start + chain[i].duration
        }
    }

    if (chain[0].start < 0) {
        chain[0].start = 0L
        chain[0].end = chain[0].duration

        for (i in 1 until n) {
            val minStart = chain[i - 1].end
            if (chain[i].start < minStart) {
                chain[i].start = minStart
                chain[i].end = chain[i].start + chain[i].duration
            }
        }
    }

    if (chain.last().end > DAY_MINUTES) {
        chain.last().end = DAY_MINUTES
        chain.last().start = DAY_MINUTES - chain.last().duration

        for (i in n - 2 downTo 0) {
            val maxStart = chain[i + 1].start - chain[i].duration
            if (chain[i].start > maxStart) {
                chain[i].start = maxStart
                chain[i].end = chain[i].start + chain[i].duration
            }
        }
    }

    if (chain[0].start < 0 || chain.last().end > DAY_MINUTES) {
        return null
    }

    return chain.map { it.toUpdatedItem<T>() }
}

@Suppress("UNCHECKED_CAST")
private fun <T : ScheduleItem> Interval.toUpdatedItem(): T {
    val newStart = minutesToTime(this.start)
    val updated = when (val item = this.original) {
        is ScheduleItem.Event -> {
            val newEnd = minutesToTime(this.end)
            item.copy(startTime = newStart, endTime = newEnd)
        }
        is ScheduleItem.MiniEvent -> {
            item.copy(startTime = newStart)
        }
    }
    return updated as T
}

private fun timeToMinutes(time: LocalTime): Long {
    return time.hour * 60L + time.minute
}

fun minutesToTime(minutes: Long): LocalTime {
    if (minutes >= DAY_MINUTES) return LocalTime.MIDNIGHT
    val clamped = minutes.coerceIn(0L, DAY_MINUTES - 1)
    val h = (clamped / 60).toInt()
    val m = (clamped % 60).toInt()
    return LocalTime.of(h, m)
}

fun ScheduleItem.overlapsWith(other: ScheduleItem, slotGapMinutes: Long): Boolean {
    if (this.id == other.id) return false
    val aStart = timeToMinutes(this.startTime)
    val aEnd = aStart + this.getDurationMinutes(slotGapMinutes)
    val bStart = timeToMinutes(other.startTime)
    val bEnd = bStart + other.getDurationMinutes(slotGapMinutes)
    return aStart < bEnd && aEnd > bStart
}

fun List<ScheduleItem>.findOverlappingItem(
    item: ScheduleItem,
    slotGapMinutes: Long = 45L
): ScheduleItem? {
    return this.firstOrNull { existing ->
        if (existing.id == item.id) return@firstOrNull false
        if (existing::class == item::class) {
            item.overlapsWith(existing, slotGapMinutes)
        } else false
    }
}

fun calculateTopOffset(time: LocalTime, hourHeight: Dp): Dp {
    val totalMinutes = time.hour * 60 + time.minute
    return hourHeight * (totalMinutes / 60f)
}

fun calculateDurationHeight(startTime: LocalTime, endTime: LocalTime, hourHeight: Dp): Dp {
    val durationMinutes = getEventDurationMinutes(startTime, endTime)
    return hourHeight * (durationMinutes / 60f)
}

