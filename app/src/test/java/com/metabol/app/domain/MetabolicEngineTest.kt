package com.metabol.app.domain

import com.metabol.app.data.nutrition.LocalNutritionAnalyzer
import com.metabol.app.domain.engine.FastingEngine
import com.metabol.app.domain.engine.MetabolicCalculator
import com.metabol.app.domain.model.FastingSession
import com.metabol.app.domain.model.FoodCategory
import com.metabol.app.domain.model.ImpactLevel
import com.metabol.app.domain.model.MetabolicPhase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MetabolicEngineTest {

    private val analyzer = LocalNutritionAnalyzer()

    @Test
    fun `pao de queijo has dairy driven insulin response`() {
        val m = analyzer.analyzeSync("2 pães de queijo e 1 café sem açúcar").metrics
        assertEquals(182.5, m.totalKcal, 1.0)
        assertTrue(m.hasDairy)
        // CG baixa/moderada, mas carga insulinêmica proporcionalmente maior que a CG
        assertTrue(m.insulinLoad > m.glycemicLoad)
        assertEquals(ImpactLevel.MODERATE, m.insulinImpact)
        assertFalse(m.isFastingSafe)
    }

    @Test
    fun `black coffee does not break the fast`() {
        val m = analyzer.analyzeSync("1 café sem açúcar").metrics
        assertTrue(m.isFastingSafe)
    }

    @Test
    fun `glycemic load formula`() {
        val m = analyzer.analyzeSync("100g de arroz").metrics
        // 28.1 - 1.6 = 26.5 g disponíveis × IG 73 / 100
        assertEquals(19.3, m.glycemicLoad, 0.1)
        assertEquals(73.0, m.averageGlycemicIndex, 0.1)
    }

    @Test
    fun `heavy meal pushes ketosis toward 16h`() {
        val light = FastingEngine.plan(analyzer.analyzeSync("2 ovos").metrics)
        val heavy = FastingEngine.plan(
            analyzer.analyzeSync("2 pratos de arroz, feijão, 2 latas de refrigerante e 2 fatias de bolo").metrics,
        )
        assertTrue(light.ketosisStartHours in 12.0..13.0)
        assertTrue(heavy.ketosisStartHours > 15.0)
        assertTrue(heavy.fatBurningStartHours > light.fatBurningStartHours)
    }

    @Test
    fun `status walks through the phases`() {
        val plan = FastingEngine.plan(analyzer.analyzeSync("2 pães de queijo").metrics)
        val session = FastingSession(1, 1, startTime = 0, endTime = null, plan = plan, glycemicLoad = 0.0, insulinLoad = 0.0)
        val h = 3_600_000L
        assertEquals(MetabolicPhase.DIGESTION, FastingEngine.status(session, h).currentPhase)
        assertEquals(MetabolicPhase.GLUCOSE_DROP, FastingEngine.status(session, (plan.digestionEndHours * h).toLong() + 1).currentPhase)
        assertEquals(MetabolicPhase.FAT_BURNING, FastingEngine.status(session, (plan.fatBurningStartHours * h).toLong() + 1).currentPhase)
        val keto = FastingEngine.status(session, 20 * h)
        assertEquals(MetabolicPhase.KETOSIS, keto.currentPhase)
        assertEquals(0L, keto.millisToKetosis)
        assertEquals(1f, keto.progressToKetosis)
    }

    @Test
    fun `estimated insulin index keeps glucose at 100`() {
        assertEquals(100, MetabolicCalculator.estimateInsulinIndex(400.0, 100.0, 0.0, 100, FoodCategory.SWEET, false))
    }
}
