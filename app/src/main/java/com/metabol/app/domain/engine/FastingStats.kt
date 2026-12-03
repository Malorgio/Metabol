package com.metabol.app.domain.engine

import com.metabol.app.domain.model.FastingSession
import java.util.Calendar
import java.util.TimeZone

/** Horas de jejum em um dia (o jejum conta no dia em que terminou; o ativo conta hoje). */
data class DayFasting(val dayStart: Long, val hours: Double, val isToday: Boolean)

/** Resumo para a tela de progresso e os blocos da tela inicial. */
data class FastingStats(
    /** Dias seguidos com pelo menos um jejum que bateu a meta (hoje entra assim que bater). */
    val currentStreakDays: Int,
    val bestStreakDays: Int,
    /** Jejum mais longo já registrado (inclui o atual). */
    val longestMillis: Long,
    val completedCount: Int,
    /** Fração dos jejuns concluídos que bateram a meta; `null` sem jejuns concluídos. */
    val successRate: Double?,
    /** Últimos 7 dias, do mais antigo para hoje. */
    val week: List<DayFasting>,
) {
    companion object {
        val EMPTY = FastingStats(0, 0, 0, 0, null, emptyList())
    }
}

object FastingStatsCalculator {

    private const val HOUR_MS = 3_600_000L
    private const val DAY_MS = 86_400_000L

    fun compute(
        completed: List<FastingSession>,
        active: FastingSession?,
        goalHours: Int,
        now: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): FastingStats {
        val goalMs = goalHours * HOUR_MS
        val done = completed.filter { it.endTime != null }
        fun duration(s: FastingSession) = (s.endTime ?: now) - s.startTime
        fun dayOf(t: Long): Long = Calendar.getInstance(timeZone).apply {
            timeInMillis = t
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val today = dayOf(now)

        // Dia de término → maior duração naquele dia.
        val byDay = HashMap<Long, Long>()
        done.forEach { s -> byDay.merge(dayOf(s.endTime!!), duration(s), ::maxOf) }
        active?.let { byDay.merge(today, duration(it), ::maxOf) }

        val goalDays = byDay.filterValues { it >= goalMs }.keys.toSortedSet()
        fun prevDay(d: Long) = dayOf(d - DAY_MS / 2)

        // Sequência atual: conta a partir de hoje (se já bateu) ou de ontem.
        var cursor = if (today in goalDays) today else prevDay(today)
        var current = 0
        while (cursor in goalDays) { current++; cursor = prevDay(cursor) }

        var best = 0
        var run = 0
        var last: Long? = null
        goalDays.forEach { d ->
            run = if (last != null && prevDay(d) == last) run + 1 else 1
            best = maxOf(best, run)
            last = d
        }

        val week = (6 downTo 0).map { back ->
            var d = today
            repeat(back) { d = prevDay(d) }
            DayFasting(d, (byDay[d] ?: 0L) / HOUR_MS.toDouble(), back == 0)
        }

        return FastingStats(
            currentStreakDays = current,
            bestStreakDays = maxOf(best, current),
            longestMillis = (done.map(::duration) + listOfNotNull(active?.let(::duration))).maxOrNull() ?: 0L,
            completedCount = done.size,
            successRate = if (done.isEmpty()) null else done.count { duration(it) >= goalMs }.toDouble() / done.size,
            week = week,
        )
    }
}
