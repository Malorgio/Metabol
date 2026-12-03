package com.metabol.app.ui.dashboard.components

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

internal val PtBr: Locale = Locale("pt", "BR")

private val clockFormatter = DateTimeFormatter.ofPattern("HH:mm", PtBr)
private val dayFormatter = DateTimeFormatter.ofPattern("dd/MM", PtBr)

/** 49_330_000 → "13:42:10" */
fun formatElapsed(ms: Long): String {
    val totalSec = ms / 1000
    return "%02d:%02d:%02d".format(totalSec / 3600, (totalSec % 3600) / 60, totalSec % 60)
}

/** 8_100_000 → "2h 15m"; 2_700_000 → "45m" */
fun formatShortDuration(ms: Long): String {
    val totalMin = (ms + 59_999) / 60_000
    val h = totalMin / 60
    val m = totalMin % 60
    return when {
        h == 0L -> "${m}m"
        m == 0L -> "${h}h"
        else -> "${h}h ${m}m"
    }
}

fun formatClock(epochMs: Long): String =
    clockFormatter.format(Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()))

fun formatDayTime(epochMs: Long, now: Long = System.currentTimeMillis()): String {
    val zone = ZoneId.systemDefault()
    val date = Instant.ofEpochMilli(epochMs).atZone(zone).toLocalDate()
    val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
    val day = when (date) {
        today -> "Hoje"
        today.minusDays(1) -> "Ontem"
        else -> dayFormatter.format(date)
    }
    return "$day, ${formatClock(epochMs)}"
}

fun Double.fmt0(): String = String.format(PtBr, "%.0f", this)
fun Double.fmt1(): String = String.format(PtBr, "%.1f", this)
fun formatHours(h: Double): String = if (h % 1.0 == 0.0) "${h.toInt()}h" else "${h.fmt1()}h"

private val longDateFormatter = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", PtBr)

/** → "quarta-feira, 3 de dezembro" */
fun formatLongDate(epochMs: Long): String =
    longDateFormatter.format(Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()))
