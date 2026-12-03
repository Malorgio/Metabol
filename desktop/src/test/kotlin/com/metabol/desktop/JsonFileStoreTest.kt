package com.metabol.desktop

import com.metabol.app.data.nutrition.LocalNutritionAnalyzer
import com.metabol.app.data.store.LogResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

class JsonFileStoreTest {

    private val analyzer = LocalNutritionAnalyzer()
    private val file = Files.createTempDirectory("metabol").resolve("metabol.json")

    @Test
    fun `meal starts a fast, black coffee keeps it, data survives restart`() = runBlocking {
        val store = JsonFileStore(file)
        val r1 = store.logMeal(analyzer.analyzeSync("2 pães de queijo"), 1_000)
        assertTrue(r1 is LogResult.FastStarted)
        val r2 = store.logMeal(analyzer.analyzeSync("1 café sem açúcar"), 2_000)
        assertTrue(r2 is LogResult.FastPreserved)

        val reopened = JsonFileStore(file)
        assertEquals(2, reopened.recentMeals.first().size)
        assertEquals(1_000L, reopened.activeFast.first()!!.startTime)
        assertEquals("Pão de queijo", reopened.recentMeals.first().last().items.first().name)
    }

    @Test
    fun `new meal closes previous fast and deleting it reopens the previous one`() = runBlocking {
        val store = JsonFileStore(file)
        store.logMeal(analyzer.analyzeSync("2 ovos"), 1_000)
        val second = store.logMeal(analyzer.analyzeSync("1 banana"), 5_000) as LogResult.FastStarted
        assertEquals(1, store.completedFasts.first().size)
        assertEquals(5_000L, store.activeFast.first()!!.startTime)

        store.deleteMeal(second.mealId)
        val active = store.activeFast.first()
        assertNotNull(active)
        assertEquals(1_000L, active!!.startTime)
        assertNull(active.endTime)
        assertTrue(store.completedFasts.first().isEmpty())
    }

    @Test
    fun `corrupt file does not crash`() = runBlocking {
        Files.createDirectories(file.parent)
        Files.writeString(file, "{ isto não é json")
        val store = JsonFileStore(file)
        assertTrue(store.recentMeals.first().isEmpty())
    }
}
