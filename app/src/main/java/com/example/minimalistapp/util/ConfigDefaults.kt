package com.example.minimalistapp.util

import com.example.minimalistapp.data.local.ConfigEntity

object ConfigDefaults {

    val DEFAULT = ConfigEntity(
        analysisWindowMinutes = 5,
        microWakeThresholdSec = 15,
        minSleepGapMinutes = 1
    )
}
