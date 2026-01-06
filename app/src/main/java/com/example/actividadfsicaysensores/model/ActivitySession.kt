package com.example.actividadfsicaysensores.model

import java.time.LocalDateTime
import java.util.Date

data class ActivitySession(
    val name: String,
    val duration: Double, // in minutes
    val dateTime: Date = Date()
)