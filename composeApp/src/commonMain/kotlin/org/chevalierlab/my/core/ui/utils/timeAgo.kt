package org.chevalierlab.my.core.ui.utils

import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

fun timeAgo(timestamp: String): String {
    if (timestamp.isBlank()) return ""
    return try {
        val dateTime: Instant = Instant.parse(timestamp)
        val now: Instant = Clock.System.now()
        val duration: Duration = now - dateTime

        when {
            duration.inWholeMinutes < 1 -> "Baru saja"
            duration.inWholeMinutes < 60 -> "${duration.inWholeMinutes} mnt lalu"
            duration.inWholeHours < 24 -> "${duration.inWholeHours} jam lalu"
            duration.inWholeDays < 7 -> "${duration.inWholeDays} hari lalu"
            duration.inWholeDays < 30 -> "${duration.inWholeDays / 7} minggu lalu"
            duration.inWholeDays < 365 -> "${duration.inWholeDays / 30} bulan lalu"
            else -> "${duration.inWholeDays / 365} tahun lalu"
        }
    } catch (_: Exception) {
        timestamp
    }
}