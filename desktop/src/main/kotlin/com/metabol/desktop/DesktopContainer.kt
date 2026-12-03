package com.metabol.desktop

import com.metabol.app.data.nutrition.ClaudeNutritionAnalyzer
import com.metabol.app.data.nutrition.HybridNutritionAnalyzer
import com.metabol.app.data.nutrition.LocalNutritionAnalyzer
import java.nio.file.Files
import java.nio.file.Path
import java.util.Properties

/**
 * Dependências da versão desktop.
 *
 * A análise por IA é opcional. A chave vem, nesta ordem, de:
 *  1. variável de ambiente `ANTHROPIC_API_KEY`;
 *  2. `config.properties` na pasta de dados (criado com um modelo na primeira execução).
 */
class DesktopContainer(val dataDir: Path = AppDirs.dataDir()) {

    val configFile: Path = dataDir.resolve("config.properties")
    private val config = loadConfig()

    val store = JsonFileStore(dataDir.resolve("metabol.json"))
    val profileStore = JsonProfileStore(dataDir.resolve("profile.json"))
    val localAnalyzer = LocalNutritionAnalyzer()

    private val apiKey: String? = System.getenv("ANTHROPIC_API_KEY")?.takeIf { it.isNotBlank() }
        ?: config.getProperty("ANTHROPIC_API_KEY")?.trim()?.takeIf { it.isNotBlank() }

    private val model: String = config.getProperty("CLAUDE_MODEL")?.trim()?.takeIf { it.isNotBlank() }
        ?: ClaudeNutritionAnalyzer.DEFAULT_MODEL

    val hybridAnalyzer = HybridNutritionAnalyzer(
        localAnalyzer,
        apiKey?.let { ClaudeNutritionAnalyzer(apiKey = it, model = model) },
    )

    private fun loadConfig(): Properties {
        val props = Properties()
        runCatching {
            Files.createDirectories(dataDir)
            if (!Files.exists(configFile)) {
                Files.writeString(
                    configFile,
                    """
                    # Metabol - configuração da versão desktop
                    # Opcional: ative a análise por IA (Claude) para alimentos fora da base local.
                    # Crie uma chave em console.anthropic.com e descomente a linha abaixo.
                    #ANTHROPIC_API_KEY=sk-ant-...
                    #CLAUDE_MODEL=${ClaudeNutritionAnalyzer.DEFAULT_MODEL}
                    """.trimIndent() + "\n",
                )
            }
            Files.newBufferedReader(configFile).use { props.load(it) }
        }
        return props
    }
}
