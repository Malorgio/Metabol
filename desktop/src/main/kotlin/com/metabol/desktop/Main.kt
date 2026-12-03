package com.metabol.desktop

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.res.loadImageBitmap
import androidx.compose.ui.res.useResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Notification
import androidx.compose.ui.window.Tray
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberTrayState
import androidx.compose.ui.window.rememberWindowState
import com.metabol.app.domain.model.MetabolicPhase
import com.metabol.app.ui.dashboard.common.DashboardActions
import com.metabol.app.ui.dashboard.common.DashboardContent
import com.metabol.app.ui.dashboard.common.DashboardPresenter
import com.metabol.app.ui.theme.MetabolTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.SharingStarted
import java.awt.Dimension

fun main() {
    if (AppDirs.isMac) {
        System.setProperty("apple.awt.application.name", "Metabol")
        // Barra de título segue o modo claro/escuro do macOS, como o resto do app.
        System.setProperty("apple.awt.application.appearance", "system")
    }

    val container = DesktopContainer()
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    val presenter = DashboardPresenter(
        scope = appScope,
        store = container.store,
        localAnalyzer = container.localAnalyzer,
        analyzer = container.hybridAnalyzer,
        profileStore = container.profileStore,
        // No desktop o cronômetro continua rodando com a janela minimizada (para notificar fases).
        started = SharingStarted.Eagerly,
    )

    val actions = DashboardActions(
        onInputChange = presenter::onInputChange,
        onSubmit = { presenter.submitMeal(it) },
        onDeleteMeal = presenter::deleteMeal,
        onSaveProfile = presenter::saveProfile,
        onStartFast = { presenter.startFast(it) },
        onEndFast = presenter::endFast,
        onSaveFastingGoal = presenter::saveFastingGoal,
    )

    application {
        val windowState = rememberWindowState(width = 1280.dp, height = 900.dp, position = WindowPosition.PlatformDefault)
        val trayState = rememberTrayState()
        val icon = remember { BitmapPainter(useResource("metabol-icon.png", ::loadImageBitmap)) }
        var visible by remember { mutableStateOf(true) }
        val state by presenter.uiState.collectAsState()

        // Notificação do sistema quando o corpo entra em uma nova fase metabólica.
        var lastPhase by remember { mutableStateOf<MetabolicPhase?>(null) }
        val phase = state.fasting?.currentPhase
        LaunchedEffect(phase, state.fasting?.session?.id) {
            val previous = lastPhase
            lastPhase = phase
            if (phase != null && previous != null && phase.ordinal > previous.ordinal) {
                val text = when (phase) {
                    MetabolicPhase.GLUCOSE_DROP -> "Digestão concluída: a insulina está voltando ao basal."
                    MetabolicPhase.FAT_BURNING -> "Lipólise ativa — você entrou na fase de queima de gordura! 🔥"
                    MetabolicPhase.KETOSIS -> "Cetose leve alcançada. Hidrate-se e mantenha eletrólitos."
                    MetabolicPhase.DIGESTION -> return@LaunchedEffect
                }
                trayState.sendNotification(Notification(phase.title, text, Notification.Type.Info))
            }
        }

        fun quit() {
            appScope.cancel()
            exitApplication()
        }

        Tray(
            state = trayState,
            icon = icon,
            tooltip = state.fasting?.let { "Metabol · ${it.currentPhase.title}" } ?: "Metabol",
            onAction = { visible = true },
            menu = {
                Item("Abrir Metabol", onClick = { visible = true })
                Item("Sair", onClick = ::quit)
            },
        )

        Window(
            // Fechar esconde na bandeja: o cronômetro continua e as notificações de fase chegam.
            onCloseRequest = { visible = false },
            visible = visible,
            state = windowState,
            title = "Metabol — Calorias, Insulina e Jejum",
            icon = icon,
        ) {
            LaunchedEffect(Unit) { window.minimumSize = Dimension(420, 640) }

            val snackbar = remember { SnackbarHostState() }
            LaunchedEffect(state.message) {
                state.message?.let { msg ->
                    presenter.onMessageShown()
                    snackbar.showSnackbar(msg)
                }
            }

            MetabolTheme {
                DashboardContent(
                    state = state,
                    snackbarHostState = snackbar,
                    actions = actions,
                )
            }
        }
    }
}
