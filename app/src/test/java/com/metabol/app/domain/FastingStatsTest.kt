package com.metabol.app.domain

import com.metabol.app.domain.engine.FastingEngine
import com.metabol.app.domain.engine.FastingStatsCalculator
import com.metabol.app.domain.model.FastingSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class FastingStatsTest {
    private val tz = TimeZone.getTimeZone("America/Sao_Paulo")
    private val h = 3_600_000L

    /** 3 de dezembro de 2026, 12:00 local. */
    private val now = Calendar.getInstance(tz).apply { clear(); set(2026, Calendar.DECEMBER, 3, 12, 0) }.timeInMillis

    private fun fast(endHoursAgo: Long, lengthH: Double, end: Boolean = true): FastingSession {
        val endAt = now - endHoursAgo * h
        return FastingSession(0, null, endAt - (lengthH * h).toLong(), if (end) endAt else null,
            FastingEngine.planForIntensity(0.5), 0.0, 0.0)
    }

    @Test
    fun `empty history`() {
        val s = FastingStatsCalculator.compute(emptyList(), null, 16, now, tz)
        assertEquals(0, s.currentStreakDays)
        assertNull(s.successRate)
        assertEquals(7, s.week.size)
    }

    @Test
    fun `streak counts consecutive days that reached the goal, starting yesterday if today has none`() {
        // ontem 17h, anteontem 16h, 3 dias atrás 12h (não bateu)
        val done = listOf(fast(4, 17.0), fast(28, 16.0), fast(52, 12.0))
        val s = FastingStatsCalculator.compute(done, null, 16, now, tz)
        // "4 h atrás" ainda é hoje (8:00) → hoje e ontem contam
        assertEquals(2, s.currentStreakDays)
        assertEquals(2.0 / 3, s.successRate!!, 1e-9)
        assertEquals(17.0, s.week.last().hours, 1e-9)
        assertEquals(17 * h, s.longestMillis)
    }

    @Test
    fun `active fast counts today and for the record`() {
        val active = fast(0, 20.0, end = false)
        val s = FastingStatsCalculator.compute(emptyList(), active, 16, now, tz)
        assertEquals(1, s.currentStreakDays)
        assertEquals(20 * h, s.longestMillis)
        assertNull(s.successRate)
    }
}
