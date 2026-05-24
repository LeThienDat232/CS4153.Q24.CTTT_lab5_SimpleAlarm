package com.example.alarm23520252

import kotlinx.serialization.Serializable
import java.util.Calendar

@Serializable
data class Alarm(
    val id: Long,
    val hour: Int,
    val minute: Int,
    val label: String,
    val daysOfWeek: Set<Int> = emptySet(),
    val enabled: Boolean = true
) {
    fun formattedTime(): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
        }
        val h12 = cal.get(Calendar.HOUR).let { if (it == 0) 12 else it }
        val ampm = if (hour < 12) "AM" else "PM"
        return "%d:%02d %s".format(h12, minute, ampm)
    }

    fun daysSummary(): String {
        if (daysOfWeek.isEmpty()) return "Once"
        val order = listOf(
            Calendar.MONDAY to "M",
            Calendar.TUESDAY to "Tu",
            Calendar.WEDNESDAY to "W",
            Calendar.THURSDAY to "Th",
            Calendar.FRIDAY to "F",
            Calendar.SATURDAY to "Sa",
            Calendar.SUNDAY to "Su"
        )
        return order.joinToString(" ") { (day, label) ->
            if (day in daysOfWeek) label else "·"
        }
    }
}
