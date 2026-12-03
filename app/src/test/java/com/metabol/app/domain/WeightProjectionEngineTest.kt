package com.metabol.app.domain

import com.metabol.app.domain.engine.WeightProjectionEngine
import com.metabol.app.domain.model.ActivityLevel
import com.metabol.app.domain.model.BiologicalSex
import com.metabol.app.domain.model.FastingProtocol
import com.metabol.app.domain.model.UserProfile
import com.metabol.app.domain.model.WeightGoalResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WeightProjectionEngineTest {

    private val man = UserProfile(age = 30, sex = BiologicalSex.MALE, heightCm = 180.0, weightKg = 90.0, activity = ActivityLevel.MODERATE)
    private val woman = UserProfile(age = 35, sex = BiologicalSex.FEMALE, heightCm = 165.0, weightKg = 70.0, activity = ActivityLevel.SEDENTARY)

    @Test
    fun `Mifflin-St Jeor and activity factor`() {
        // 10×90 + 6,25×180 − 5×30 + 5 = 1880
        assertEquals(1880.0, WeightProjectionEngine.bmr(man), 0.01)
        assertEquals(1880.0 * 1.55, WeightProjectionEngine.tdee(man), 0.01)
        // 10×70 + 6,25×165 − 5×35 − 161 = 1395,25
        assertEquals(1395.25, WeightProjectionEngine.bmr(woman), 0.01)
    }

    @Test
    fun `forecast 16-8 for 30 days adds water loss to fat loss`() {
        val f = WeightProjectionEngine.forecast(man, FastingProtocol.P16_8, 30)
        val tdee = 2914.0
        assertEquals(tdee * 0.20, f.dailyDeficit.min, 0.01)
        assertEquals(tdee * 0.25, f.dailyDeficit.max, 0.01)
        assertEquals(tdee * 0.20 * 30 / 7700 + 0.5, f.totalLossKg.min, 0.001)
        assertEquals(tdee * 0.25 * 30 / 7700 + 1.5, f.totalLossKg.max, 0.001)
        assertTrue(!f.intakeBelowFloor)
    }

    @Test
    fun `forecast flags intake below the clinical floor`() {
        val f = WeightProjectionEngine.forecast(woman, FastingProtocol.P20_4, 30)
        // GET ≈ 1674; 35% de déficit deixa ≈ 1088 kcal < 1200
        assertTrue(f.intakeBelowFloor)
    }

    @Test
    fun `10 kg in 30 days is aggressive and gets a realistic counter-proposal`() {
        val g = WeightProjectionEngine.goal(man, 10.0, 30)
        assertTrue(g is WeightGoalResult.Aggressive)
        g as WeightGoalResult.Aggressive
        assertEquals(10 * 7700.0 / 30, g.requiredDailyDeficit, 0.01) // ≈ 2567 kcal/dia
        assertTrue(g.exceedsMaxDeficit)
        val c = g.counterProposal
        assertNotNull(c)
        c!!
        assertEquals(500.0, c.healthyDailyDeficit.min, 0.01)
        assertEquals(1000.0, c.healthyDailyDeficit.max, 0.01)
        assertEquals(500.0 * 30 / 7700, c.lossInPeriodKg.min, 0.001)
        assertEquals(1000.0 * 30 / 7700, c.lossInPeriodKg.max, 0.001)
        assertEquals(11..22, c.idealWeeks) // 77 000 kcal ÷ 1000 = 77 dias; ÷ 500 = 154 dias
    }

    @Test
    fun `safe goal suggests the mildest protocol that reaches the deficit`() {
        val g = WeightProjectionEngine.goal(man, 3.0, 30) // 770 kcal/dia
        assertTrue(g is WeightGoalResult.Viable)
        g as WeightGoalResult.Viable
        // GET 2914: 14:10 alcança até 583 kcal, 16:8 até 729, 18:6 até 874 → 18:6
        assertEquals(FastingProtocol.P18_6, g.protocol)
        assertEquals(2914.0 - 770.0, g.maxDailyIntake, 0.01)
        assertEquals(0.7, g.weeklyLossKg, 0.001)
    }

    @Test
    fun `counter-proposal respects the intake floor for small energy budgets`() {
        val g = WeightProjectionEngine.goal(woman, 5.0, 30) as WeightGoalResult.Aggressive
        val c = g.counterProposal!!
        // GET ≈ 1674; piso 1200 → déficit máximo ≈ 474 (menor que 500)
        assertEquals(1674.3 - 1200, c.healthyDailyDeficit.max, 0.1)
        assertTrue(c.dailyIntake >= 1200 - 0.01)
    }
}
