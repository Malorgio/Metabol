package com.metabol.desktop

import com.metabol.app.data.store.FastingSessionFactory
import com.metabol.app.data.store.LogResult
import com.metabol.app.data.store.MetabolStore
import com.metabol.app.domain.engine.MetabolicCalculator
import com.metabol.app.domain.model.FastingPlan
import com.metabol.app.domain.model.FastingSession
import com.metabol.app.domain.model.FoodCategory
import com.metabol.app.domain.model.FoodItem
import com.metabol.app.domain.model.Meal
import com.metabol.app.domain.model.MealAnalysis
import com.metabol.app.domain.model.NutritionSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

/**
 * Implementação desktop do [MetabolStore]: um arquivo JSON local, gravado de forma atômica
 * (arquivo temporário + rename) a cada alteração. Mesma semântica do repositório Room do Android.
 */
class JsonFileStore(private val file: Path) : MetabolStore {

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }
    private val mutex = Mutex()
    private val state = MutableStateFlow(load())

    override val recentMeals: Flow<List<Meal>> = state.map { s ->
        s.meals.sortedByDescending { it.timestamp }.take(50).map { it.toDomain() }
    }

    override val activeFast: Flow<FastingSession?> = state.map { s ->
        s.fasts.filter { it.endTime == null }.maxByOrNull { it.startTime }?.toDomain()
    }

    override val completedFasts: Flow<List<FastingSession>> = state.map { s ->
        s.fasts.filter { it.endTime != null }.sortedByDescending { it.startTime }.take(30).map { it.toDomain() }
    }

    override suspend fun logMeal(analysis: MealAnalysis, timestamp: Long): LogResult = update { s ->
        var nextId = s.nextId
        val mealId = nextId++
        val meal = StoredMeal(mealId, timestamp, analysis.rawInput, analysis.items.map { it.toStored() })
        val session = FastingSessionFactory.forMeal(analysis, mealId, timestamp)

        if (session == null) {
            s.copy(nextId = nextId, meals = s.meals + meal) to LogResult.FastPreserved(mealId)
        } else {
            val fastId = nextId++
            val closed = s.fasts.closeActive(timestamp)
            val stored = session.copy(id = fastId).toStored()
            s.copy(nextId = nextId, meals = s.meals + meal, fasts = closed + stored) to
                LogResult.FastStarted(mealId, stored.toDomain())
        }
    }

    override suspend fun deleteMeal(mealId: Long) = update { s ->
        val startedActive = s.fasts.any { it.endTime == null && it.mealId == mealId }
        val fasts = s.fasts.filter { it.mealId != mealId }
        val reopened = if (startedActive && fasts.none { it.endTime == null } && fasts.isNotEmpty()) {
            val latest = fasts.maxBy { it.startTime }
            fasts.map { if (it.id == latest.id) it.copy(endTime = null) else it }
        } else {
            fasts
        }
        s.copy(meals = s.meals.filter { it.id != mealId }, fasts = reopened) to Unit
    }

    override suspend fun startFast(at: Long): FastingSession = update { s ->
        val stored = FastingSessionFactory.manual(at).copy(id = s.nextId).toStored()
        s.copy(nextId = s.nextId + 1, fasts = s.fasts.closeActive(at) + stored) to stored.toDomain()
    }

    override suspend fun endFast(at: Long) = update { s -> s.copy(fasts = s.fasts.closeActive(at)) to Unit }

    /** Fecha o jejum ativo; nunca antes do próprio início. */
    private fun List<StoredFast>.closeActive(at: Long) =
        map { if (it.endTime == null) it.copy(endTime = maxOf(at, it.startTime)) else it }

    private suspend fun <T> update(block: (Snapshot) -> Pair<Snapshot, T>): T = mutex.withLock {
        val (next, result) = block(state.value)
        persist(next)
        state.value = next
        result
    }

    private suspend fun persist(snapshot: Snapshot) = withContext(Dispatchers.IO) {
        Files.createDirectories(file.toAbsolutePath().parent)
        val tmp = file.resolveSibling("${file.fileName}.tmp")
        Files.writeString(tmp, json.encodeToString(Snapshot.serializer(), snapshot))
        try {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING)
        }
    }

    private fun load(): Snapshot {
        if (!Files.exists(file)) return Snapshot()
        return try {
            json.decodeFromString(Snapshot.serializer(), Files.readString(file))
        } catch (e: Exception) {
            // Arquivo corrompido: guarda uma cópia e começa do zero em vez de travar o app.
            val backup = file.resolveSibling("${file.fileName}.corrupt-${System.currentTimeMillis()}")
            runCatching { Files.copy(file, backup) }
            System.err.println("Metabol: dados ilegíveis em $file (${e.message}); cópia salva em $backup")
            Snapshot()
        }
    }
}

@Serializable
internal data class Snapshot(
    val version: Int = 1,
    val nextId: Long = 1,
    val meals: List<StoredMeal> = emptyList(),
    val fasts: List<StoredFast> = emptyList(),
)

@Serializable
internal data class StoredMeal(
    val id: Long,
    val timestamp: Long,
    val rawInput: String,
    val items: List<StoredFood>,
) {
    fun toDomain(): Meal {
        val foods = items.map { it.toDomain() }
        return Meal(id, timestamp, rawInput, foods, MetabolicCalculator.calculate(foods))
    }
}

@Serializable
internal data class StoredFood(
    val name: String,
    val quantityLabel: String,
    val grams: Double,
    val kcal: Double,
    val carbs: Double,
    val fiber: Double,
    val protein: Double,
    val fat: Double,
    val glycemicIndex: Int,
    val insulinIndex: Int,
    val category: String,
    val containsDairy: Boolean,
    val source: String,
) {
    fun toDomain() = FoodItem(
        name = name, quantityLabel = quantityLabel, grams = grams, kcal = kcal, carbs = carbs,
        fiber = fiber, protein = protein, fat = fat, glycemicIndex = glycemicIndex,
        insulinIndex = insulinIndex, category = FoodCategory.fromString(category),
        containsDairy = containsDairy,
        source = NutritionSource.entries.firstOrNull { it.name == source } ?: NutritionSource.LOCAL_DATABASE,
    )
}

private fun FoodItem.toStored() = StoredFood(
    name, quantityLabel, grams, kcal, carbs, fiber, protein, fat, glycemicIndex, insulinIndex,
    category.name, containsDairy, source.name,
)

@Serializable
internal data class StoredFast(
    val id: Long,
    val mealId: Long?,
    val startTime: Long,
    val endTime: Long?,
    val digestionEndHours: Double,
    val fatBurningStartHours: Double,
    val ketosisStartHours: Double,
    val mealIntensity: Double,
    val glycemicLoad: Double,
    val insulinLoad: Double,
) {
    fun toDomain() = FastingSession(
        id = id, mealId = mealId, startTime = startTime, endTime = endTime,
        plan = FastingPlan(digestionEndHours, fatBurningStartHours, ketosisStartHours, mealIntensity),
        glycemicLoad = glycemicLoad, insulinLoad = insulinLoad,
    )
}

private fun FastingSession.toStored() = StoredFast(
    id, mealId, startTime, endTime, plan.digestionEndHours, plan.fatBurningStartHours,
    plan.ketosisStartHours, plan.mealIntensity, glycemicLoad, insulinLoad,
)
