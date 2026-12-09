package com.resqai.core.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TimeFormat {
    private val dateTimeFormat = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
    private val shortTimeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    fun formatDateTime(epochMs: Long): String {
        if (epochMs <= 0L) return "Never"
        return dateTimeFormat.format(Date(epochMs))
    }

    fun formatTime(epochMs: Long): String {
        if (epochMs <= 0L) return "--:--:--"
        return shortTimeFormat.format(Date(epochMs))
    }

    fun relativeTime(epochMs: Long, nowMs: Long = System.currentTimeMillis()): String {
        if (epochMs <= 0L) return "Never"
        val diffSec = ((nowMs - epochMs) / 1000L).coerceAtLeast(0L)
        return when {
            diffSec < 60L -> "${diffSec}s ago"
            diffSec < 3600L -> "${diffSec / 60L}m ago"
            diffSec < 86_400L -> "${diffSec / 3600L}h ago"
            else -> "${diffSec / 86_400L}d ago"
        }
    }
}
