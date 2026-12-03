package com.metabol.desktop

import java.nio.file.Path
import java.nio.file.Paths

/** Pastas de dados padrão de cada sistema operacional. */
object AppDirs {
    private val os = System.getProperty("os.name").lowercase()
    val isMac = os.contains("mac")
    val isWindows = os.contains("win")

    /**
     * - Windows: `%APPDATA%\Metabol`
     * - macOS:   `~/Library/Application Support/Metabol`
     * - Linux:   `~/.local/share/metabol`
     */
    fun dataDir(): Path {
        val home = System.getProperty("user.home")
        return when {
            isWindows -> Paths.get(System.getenv("APPDATA") ?: Paths.get(home, "AppData", "Roaming").toString(), "Metabol")
            isMac -> Paths.get(home, "Library", "Application Support", "Metabol")
            else -> Paths.get(System.getenv("XDG_DATA_HOME") ?: Paths.get(home, ".local", "share").toString(), "metabol")
        }
    }
}
