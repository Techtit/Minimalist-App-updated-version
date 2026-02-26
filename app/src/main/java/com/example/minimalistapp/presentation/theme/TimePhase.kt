package com.example.minimalistapp.presentation.theme

sealed class TimePhase(val key: String) {
    data object Morning : TimePhase("morning")
    data object Afternoon : TimePhase("afternoon")
    data object Evening : TimePhase("evening")
    data object Night : TimePhase("night")

    companion object {
        fun fromHour(hour: Int): TimePhase = when (hour) {
            in 5..11 -> Morning
            in 12..16 -> Afternoon
            in 17..20 -> Evening
            else -> Night
        }

        fun fromKey(key: String): TimePhase = when (key) {
            "morning" -> Morning
            "afternoon" -> Afternoon
            "evening" -> Evening
            "night" -> Night
            else -> fromHour(java.time.LocalTime.now().hour)
        }

        val all: List<TimePhase> = listOf(Morning, Afternoon, Evening, Night)
    }
}
