package com.metabol.app.ui.theme

import androidx.compose.ui.graphics.Color
import com.metabol.app.domain.model.ImpactLevel
import com.metabol.app.domain.model.MetabolicPhase

object MetabolColors {
    val Background = Color(0xFF090D12)
    val Surface = Color(0xFF121820)
    val SurfaceHigh = Color(0xFF1A222D)
    val SurfaceHighest = Color(0xFF232D3A)
    val Outline = Color(0xFF2E3A49)
    val OnSurface = Color(0xFFE8EEF5)
    val OnSurfaceMuted = Color(0xFF8A99AB)

    /** Verde-limão "energia" — cor de marca. */
    val Primary = Color(0xFFB8FF3C)
    val OnPrimary = Color(0xFF0E1A00)
    val Secondary = Color(0xFF38D6FF)
    val Tertiary = Color(0xFFFF8A3D)
    val Error = Color(0xFFFF5C6C)

    // Macronutrientes
    val Carbs = Color(0xFFFFC24B)
    val Protein = Color(0xFF38D6FF)
    val Fat = Color(0xFFFF7AB8)

    // Impacto
    val ImpactLow = Color(0xFF3DDC84)
    val ImpactModerate = Color(0xFFFFC24B)
    val ImpactHigh = Color(0xFFFF5C6C)

    // Fases metabólicas
    val PhaseDigestion = Color(0xFFFF8A3D)
    val PhaseGlucoseDrop = Color(0xFFFFC24B)
    val PhaseFatBurning = Color(0xFF3DDC84)
    val PhaseKetosis = Color(0xFFA78BFA)
}

fun ImpactLevel.color(): Color = when (this) {
    ImpactLevel.LOW -> MetabolColors.ImpactLow
    ImpactLevel.MODERATE -> MetabolColors.ImpactModerate
    ImpactLevel.HIGH -> MetabolColors.ImpactHigh
}

fun MetabolicPhase.color(): Color = when (this) {
    MetabolicPhase.DIGESTION -> MetabolColors.PhaseDigestion
    MetabolicPhase.GLUCOSE_DROP -> MetabolColors.PhaseGlucoseDrop
    MetabolicPhase.FAT_BURNING -> MetabolColors.PhaseFatBurning
    MetabolicPhase.KETOSIS -> MetabolColors.PhaseKetosis
}
