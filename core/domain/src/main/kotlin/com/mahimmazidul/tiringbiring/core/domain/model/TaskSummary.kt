package com.mahimmazidul.tiringbiring.core.domain.model

data class TaskSummary(
    val total: Int,
    val completed: Int,
) {
    val remaining: Int get() = (total - completed).coerceAtLeast(0)

    val completionFraction: Float
        get() = if (total == 0) EMPTY_FRACTION else completed.toFloat() / total

    companion object {
        const val EMPTY_FRACTION = 0f
        val Empty = TaskSummary(total = 0, completed = 0)
    }
}
