package ru.jcdesign.habits.common

import kotlin.math.roundToInt

private const val MILLIS_PER_DAY = 86_400_000L
private const val DAYS_PER_YEAR = 365
private const val PERCENT_SCALE = 100f
private const val MAX_PERCENT = 100
private const val VISIBLE_MILESTONE_COUNT = 5
private const val ACTIVE_CENTER_OFFSET = 2

private const val MILESTONE_1_DAY = 1
private const val MILESTONE_3_DAYS = 3
private const val MILESTONE_7_DAYS = 7
private const val MILESTONE_14_DAYS = 14
private const val MILESTONE_30_DAYS = 30
private const val MILESTONE_60_DAYS = 60
private const val MILESTONE_90_DAYS = 90
private const val MILESTONE_180_DAYS = 180
private const val MILESTONE_270_DAYS = 270
private const val MILESTONE_365_DAYS = 365

val DEFAULT_MILESTONES_DAYS: List<Int> = listOf(
    MILESTONE_1_DAY,
    MILESTONE_3_DAYS,
    MILESTONE_7_DAYS,
    MILESTONE_14_DAYS,
    MILESTONE_30_DAYS,
    MILESTONE_60_DAYS,
    MILESTONE_90_DAYS,
    MILESTONE_180_DAYS,
    MILESTONE_270_DAYS,
    MILESTONE_365_DAYS,
)

enum class MilestoneStatus {
    COMPLETED,
    ACTIVE,
    UPCOMING,
}

data class MilestoneNodeUi(
    val days: Int,
    val status: MilestoneStatus,
)

data class MilestoneProgressUi(
    val elapsedDays: Long,
    val targetDays: Int,
    val remainingDays: Long,
    val progress: Float,
    val percent: Int,
    val visibleNodes: List<MilestoneNodeUi>,
)

fun HabitUi.milestoneProgress(nowMillis: Long = System.currentTimeMillis()): MilestoneProgressUi =
    calculateMilestoneProgress(startTimeMillis = startTimeMillis, nowMillis = nowMillis)

fun calculateMilestoneProgress(
    startTimeMillis: Long,
    nowMillis: Long,
): MilestoneProgressUi {
    val elapsedMillis = maxOf(nowMillis - startTimeMillis, 0L)
    val elapsedDays = elapsedMillis / MILLIS_PER_DAY
    val elapsedDaysExact = elapsedMillis.toDouble() / MILLIS_PER_DAY.toDouble()

    val targetDays = DEFAULT_MILESTONES_DAYS.firstOrNull { it > elapsedDays }
        ?: (((elapsedDays / DAYS_PER_YEAR) + 1) * DAYS_PER_YEAR).toInt()

    val progress = (elapsedDaysExact / targetDays.toDouble()).toFloat().coerceIn(0f, 1f)
    val percent = (progress * PERCENT_SCALE).roundToInt().coerceIn(0, MAX_PERCENT)
    val remainingDays = maxOf(targetDays - elapsedDays, 1L)

    return MilestoneProgressUi(
        elapsedDays = elapsedDays,
        targetDays = targetDays,
        remainingDays = remainingDays,
        progress = progress,
        percent = percent,
        visibleNodes = buildVisibleMilestoneNodes(elapsedDays = elapsedDays, targetDays = targetDays),
    )
}

private fun buildVisibleMilestoneNodes(
    elapsedDays: Long,
    targetDays: Int,
): List<MilestoneNodeUi> {
    val ladder = if (targetDays > DAYS_PER_YEAR) {
        DEFAULT_MILESTONES_DAYS + listOf(targetDays, targetDays + DAYS_PER_YEAR)
    } else {
        DEFAULT_MILESTONES_DAYS
    }
    val activeIndex = ladder.indexOf(targetDays).coerceAtLeast(0)
    val maxStart = (ladder.size - VISIBLE_MILESTONE_COUNT).coerceAtLeast(0)
    val startIndex = (activeIndex - ACTIVE_CENTER_OFFSET).coerceIn(0, maxStart)
    val window = ladder.subList(startIndex, minOf(startIndex + VISIBLE_MILESTONE_COUNT, ladder.size))

    return window.map { days ->
        val status = when {
            days <= elapsedDays -> MilestoneStatus.COMPLETED
            days == targetDays -> MilestoneStatus.ACTIVE
            else -> MilestoneStatus.UPCOMING
        }
        MilestoneNodeUi(days = days, status = status)
    }
}
