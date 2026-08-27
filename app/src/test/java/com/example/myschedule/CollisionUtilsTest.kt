package com.example.myschedule

import com.example.myschedule.domain.AppIconType
import com.example.myschedule.domain.ScheduleItem
import com.example.myschedule.presentation.util.resolveCollisions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalTime

class ResolveCollisionsTest {
    @Test
    fun `when center is less than 0, target sets to 00-00 and pushes others down`() {
        val target = createEvent(id = "target", start = LocalTime.of(1, 0), end = LocalTime.of(2, 0))
        val existing = createEvent(id = "existing", start = LocalTime.of(0, 30), end = LocalTime.of(1, 30))

        val result = resolveCollisions(
            targetItem = target,
            allItems = listOf(target, existing),
            rawStartMin = -100L
        )

        assertNotNull(result)
        assertEquals(2, result!!.size)

        val resTarget = result.first { it.id == "target" }
        assertEquals(LocalTime.of(0, 0), resTarget.startTime)
        assertEquals(LocalTime.of(1, 0), resTarget.endTime)

        val resExisting = result.first { it.id == "existing" }
        assertEquals(LocalTime.of(1, 0), resExisting.startTime)
        assertEquals(LocalTime.of(2, 0), resExisting.endTime)
    }

    @Test
    fun `when center is greater than 1440, target sets to 24-00 and pushes others up`() {
        val target = createEvent(id = "target", start = LocalTime.of(20, 0), end = LocalTime.of(21, 0))
        val existing = createEvent(id = "existing", start = LocalTime.of(22, 30), end = LocalTime.of(23, 30))

        val result = resolveCollisions(
            targetItem = target,
            allItems = listOf(target, existing),
            rawStartMin = 1430L
        )

        assertNotNull(result)
        assertEquals(2, result!!.size)

        val resTarget = result.first { it.id == "target" }
        assertEquals(LocalTime.of(23, 0), resTarget.startTime)
        assertEquals(LocalTime.MIDNIGHT, resTarget.endTime)

        // Existing подвинулся вверх перед target (22:00..23:00)
        val resExisting = result.first { it.id == "existing" }
        assertEquals(LocalTime.of(22, 0), resExisting.startTime)
        assertEquals(LocalTime.of(23, 0), resExisting.endTime)
    }

    @Test
    fun `when no overlapping items, returns target at proposed position`() {
        val target = createEvent(id = "target", start = LocalTime.of(10, 0), end = LocalTime.of(11, 0))
        val other = createEvent(id = "other", start = LocalTime.of(14, 0), end = LocalTime.of(15, 0))

        val result = resolveCollisions(
            targetItem = target,
            allItems = listOf(target, other),
            rawStartMin = 600L
        )

        assertNotNull(result)
        assertEquals(1, result!!.size)
        assertEquals(LocalTime.of(10, 0), result[0].startTime)
    }

    @Test
    fun `when collision occurs and gap above is available, target fits right above obstacle`() {
        val obstacle = createEvent(id = "obstacle", start = LocalTime.of(10, 0), end = LocalTime.of(11, 0))
        val target = createEvent(id = "target", start = LocalTime.of(9, 0), end = LocalTime.of(10, 0))

        val result = resolveCollisions(
            targetItem = target,
            allItems = listOf(target, obstacle),
            rawStartMin = 580L
        )

        assertNotNull(result)
        assertEquals(1, result!!.size)

        val resTarget = result[0]
        assertEquals(LocalTime.of(9, 0), resTarget.startTime)
        assertEquals(LocalTime.of(10, 0), resTarget.endTime)
    }

    @Test
    fun `when collision occurs and gap below is available, target fits right after obstacle`() {
        val obstacle = createEvent(id = "obstacle", start = LocalTime.of(10, 0), end = LocalTime.of(11, 0))
        val target = createEvent(id = "target", start = LocalTime.of(15, 0), end = LocalTime.of(16, 0))

        val result = resolveCollisions(
            targetItem = target,
            allItems = listOf(target, obstacle),
            rawStartMin = 620L
        )

        assertNotNull(result)
        assertEquals(1, result!!.size)

        val resTarget = result[0]
        assertEquals(LocalTime.of(11, 0), resTarget.startTime)
        assertEquals(LocalTime.of(12, 0), resTarget.endTime)
    }

    @Test
    fun `when gap is insufficient, solveCascade pushes items away in both directions`() {
        val b = createEvent(id = "B", start = LocalTime.of(10, 0), end = LocalTime.of(11, 0))
        val c = createEvent(id = "C", start = LocalTime.of(11, 0), end = LocalTime.of(12, 0))
        val target = createEvent(id = "target", start = LocalTime.of(15, 0), end = LocalTime.of(16, 0))

        val result = resolveCollisions(
            targetItem = target,
            allItems = listOf(target, b, c),
            rawStartMin = 620L
        )

        assertNotNull(result)
        assertEquals(3, result!!.size)

        val resB = result.first { it.id == "B" }
        val resTarget = result.first { it.id == "target" }
        val resC = result.first { it.id == "C" }

        assertEquals(LocalTime.of(9, 0), resB.startTime)
        assertEquals(LocalTime.of(10, 0), resB.endTime)

        assertEquals(LocalTime.of(10, 0), resTarget.startTime)
        assertEquals(LocalTime.of(11, 0), resTarget.endTime)

        assertEquals(LocalTime.of(11, 0), resC.startTime)
        assertEquals(LocalTime.of(12, 0), resC.endTime)
    }

    @Test
    fun `cascade 4 objects - inserting target into the MIDDLE pushes items up and down`() {
        val a = createEvent(id = "A", start = LocalTime.of(10, 0), end = LocalTime.of(11, 0))
        val b = createEvent(id = "B", start = LocalTime.of(11, 0), end = LocalTime.of(12, 0))
        val c = createEvent(id = "C", start = LocalTime.of(12, 0), end = LocalTime.of(13, 0))

        val target = createEvent(id = "target", start = LocalTime.of(18, 0), end = LocalTime.of(19, 0))

        val result = resolveCollisions(
            targetItem = target,
            allItems = listOf(target, a, b, c),
            rawStartMin = 675L
        )

        assertNotNull(result)
        assertEquals(4, result!!.size)

        val resA = result.first { it.id == "A" }
        val resB = result.first { it.id == "B" }
        val resTarget = result.first { it.id == "target" }
        val resC = result.first { it.id == "C" }

        assertEquals(LocalTime.of(9, 0), resA.startTime)
        assertEquals(LocalTime.of(10, 0), resA.endTime)

        assertEquals(LocalTime.of(10, 0), resB.startTime)
        assertEquals(LocalTime.of(11, 0), resB.endTime)

        assertEquals(LocalTime.of(11, 0), resTarget.startTime)
        assertEquals(LocalTime.of(12, 0), resTarget.endTime)

        assertEquals(LocalTime.of(12, 0), resC.startTime)
        assertEquals(LocalTime.of(13, 0), resC.endTime)
    }

    @Test
    fun `cascade 4 objects - inserting target at TOP EDGE (00-00) pushes all 3 items down`() {
        val a = createEvent(id = "A", start = LocalTime.of(0, 0), end = LocalTime.of(1, 0))
        val b = createEvent(id = "B", start = LocalTime.of(1, 0), end = LocalTime.of(2, 0))
        val c = createEvent(id = "C", start = LocalTime.of(2, 0), end = LocalTime.of(3, 0))

        val target = createEvent(id = "target", start = LocalTime.of(10, 0), end = LocalTime.of(11, 0))

        val result = resolveCollisions(
            targetItem = target,
            allItems = listOf(target, a, b, c),
            rawStartMin = 0L
        )

        assertNotNull(result)
        assertEquals(4, result!!.size)

        val resTarget = result.first { it.id == "target" }
        val resA = result.first { it.id == "A" }
        val resB = result.first { it.id == "B" }
        val resC = result.first { it.id == "C" }

        assertEquals(LocalTime.of(0, 0), resTarget.startTime)
        assertEquals(LocalTime.of(1, 0), resTarget.endTime)

        assertEquals(LocalTime.of(1, 0), resA.startTime)
        assertEquals(LocalTime.of(2, 0), resA.endTime)

        assertEquals(LocalTime.of(2, 0), resB.startTime)
        assertEquals(LocalTime.of(3, 0), resB.endTime)

        assertEquals(LocalTime.of(3, 0), resC.startTime)
        assertEquals(LocalTime.of(4, 0), resC.endTime)
    }

    @Test
    fun `cascade 4 objects - inserting target at BOTTOM EDGE (24-00) pushes all 3 items up`() {
        val a = createEvent(id = "A", start = LocalTime.of(21, 0), end = LocalTime.of(22, 0))
        val b = createEvent(id = "B", start = LocalTime.of(22, 0), end = LocalTime.of(23, 0))
        val c = createEvent(id = "C", start = LocalTime.of(23, 0), end = LocalTime.MIDNIGHT)

        val target = createEvent(id = "target", start = LocalTime.of(10, 0), end = LocalTime.of(11, 0))

        val result = resolveCollisions(
            targetItem = target,
            allItems = listOf(target, a, b, c),
            rawStartMin = 1411L
        )

        assertNotNull(result)
        assertEquals(4, result!!.size)

        val resA = result.first { it.id == "A" }
        val resB = result.first { it.id == "B" }
        val resC = result.first { it.id == "C" }
        val resTarget = result.first { it.id == "target" }

        assertEquals(LocalTime.of(20, 0), resA.startTime)
        assertEquals(LocalTime.of(21, 0), resA.endTime)

        assertEquals(LocalTime.of(21, 0), resB.startTime)
        assertEquals(LocalTime.of(22, 0), resB.endTime)

        assertEquals(LocalTime.of(22, 0), resC.startTime)
        assertEquals(LocalTime.of(23, 0), resC.endTime)

        assertEquals(LocalTime.of(23, 0), resTarget.startTime)
        assertEquals(LocalTime.MIDNIGHT, resTarget.endTime)
    }

    @Test
    fun `resolveCollisions ignores items of different class`() {
        val target = createEvent(id = "target", start = LocalTime.of(10, 0), end = LocalTime.of(11, 0))
        val mini = createMiniEvent(id = "mini", start = LocalTime.of(10, 0))

        val result = resolveCollisions(
            targetItem = target,
            allItems = listOf(target, mini),
            rawStartMin = 600L
        )

        assertNotNull(result)
        assertEquals(1, result!!.size)
        assertEquals(LocalTime.of(10, 0), result[0].startTime)
    }

    @Test
    fun `resolveCollisions returns null if cascade overflows bounds after clamping`() {
        val events = (0..23).map { hour ->
            createEvent(
                id = "e_$hour",
                start = LocalTime.of(hour, 0),
                end = if (hour == 23) LocalTime.of(23, 59) else LocalTime.of(hour + 1, 0)
            )
        }.toMutableList()

        val newTarget = createEvent(id = "new", start = LocalTime.of(12, 0), end = LocalTime.of(14, 0))
        events.add(newTarget)

        val result = resolveCollisions(
            targetItem = newTarget,
            allItems = events,
            rawStartMin = 720L
        )

        assertNull(result)
    }



    private fun createEvent(id: String, start: LocalTime, end: LocalTime): ScheduleItem.Event {
        return ScheduleItem.Event(
            id = id,
            title = id,
            iconType = AppIconType.entries.first(),
            startTime = start,
            endTime = end,
            colorHex = 0xFFFFFFFF
        )
    }
    private fun createMiniEvent(id: String, start: LocalTime): ScheduleItem.MiniEvent {
        return ScheduleItem.MiniEvent(
            id = id,
            title = id,
            iconType = AppIconType.entries.first(),
            startTime = start
        )
    }
}