package com.example.minimalistapp.domain.model

data class SleepSession(
    val start: Long,
    val end: Long,
    val durationMillis: Long
)
