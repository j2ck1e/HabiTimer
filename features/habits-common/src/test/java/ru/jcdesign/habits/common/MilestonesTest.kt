package ru.jcdesign.habits.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MilestonesTest {

    private val dayMs = 86_400_000L

    @Test
    fun `fresh habit targets first day milestone`() {
        val now = 1_700_000_000_000L
        val result = calculateMilestoneProgress(
            startTimeMillis = now - (dayMs / 2),
            nowMillis = now,
        )

        assertEquals(0L, result.elapsedDays)
        assertEquals(1, result.targetDays)
        assertEquals(1L, result.remainingDays)
        assertEquals(50, result.percent)
        assertEquals(5, result.visibleNodes.size)
        assertEquals(MilestoneStatus.ACTIVE, result.visibleNodes.first().status)
    }

    @Test
    fun `42 day streak targets 60 day milestone with completed prior nodes`() {
        val now = 1_700_000_000_000L
        val result = calculateMilestoneProgress(
            startTimeMillis = now - (42L * dayMs),
            nowMillis = now,
        )

        assertEquals(42L, result.elapsedDays)
        assertEquals(60, result.targetDays)
        assertEquals(18L, result.remainingDays)
        assertEquals(70, result.percent)
        assertEquals(listOf(14, 30, 60, 90, 180), result.visibleNodes.map { it.days })
        assertEquals(
            listOf(
                MilestoneStatus.COMPLETED,
                MilestoneStatus.COMPLETED,
                MilestoneStatus.ACTIVE,
                MilestoneStatus.UPCOMING,
                MilestoneStatus.UPCOMING,
            ),
            result.visibleNodes.map { it.status },
        )
    }

    @Test
    fun `200 day streak targets 270 day milestone within year ladder`() {
        val now = 1_700_000_000_000L
        val result = calculateMilestoneProgress(
            startTimeMillis = now - (200L * dayMs),
            nowMillis = now,
        )

        assertEquals(270, result.targetDays)
        assertEquals(70L, result.remainingDays)
        assertEquals(listOf(60, 90, 180, 270, 365), result.visibleNodes.map { it.days })
        assertEquals(MilestoneStatus.ACTIVE, result.visibleNodes[3].status)
    }

    @Test
    fun `multi-year streak advances milestone in 365 day steps`() {
        val now = 1_700_000_000_000L
        val result = calculateMilestoneProgress(
            startTimeMillis = now - (400L * dayMs),
            nowMillis = now,
        )

        assertEquals(400L, result.elapsedDays)
        assertEquals(730, result.targetDays)
        assertEquals(330L, result.remainingDays)
        assertTrue(result.visibleNodes.any { it.days == 730 && it.status == MilestoneStatus.ACTIVE })
    }

    @Test
    fun `future start time clamps cleanly to zero progress`() {
        val now = 1_700_000_000_000L
        val result = calculateMilestoneProgress(
            startTimeMillis = now + dayMs,
            nowMillis = now,
        )

        assertEquals(0L, result.elapsedDays)
        assertEquals(1, result.targetDays)
        assertEquals(0, result.percent)
        assertEquals(0f, result.progress)
    }
}
