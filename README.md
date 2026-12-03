# Metabol — Calorias, Carga Glicêmica, Insulina e Jejum Inteligente

App Android nativo (Kotlin + Jetpack Compose + Material 3, tema escuro) para quem segue um estilo de vida fitness:
você digita o que comeu em português ("2 pães de queijo e 1 café sem açúcar"), e o app calcula calorias, macros,
**IG médio**, **carga glicêmica**, **índice insulinêmico estimado** e inicia automaticamente um **cronômetro de jejum**
cujas metas de lipólise e cetose se ajustam ao impacto metabólico da refeição.

---

## 1. Estrutura de pastas

```
Metabol/
├── settings.gradle.kts · build.gradle.kts · gradle.properties
├── gradle/libs.versions.toml            # catálogo de versões (AGP 8.7, Kotlin 2.0.21, Compose BOM, Room 2.6)
├── gradlew · gradle/wrapper/            # Gradle 8.11.1
└── app/
    ├── build.gradle.kts                 # Compose, KSP (Room), kotlinx.serialization, SDK Anthropic
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── res/                     # tema da janela, ícone adaptativo
        │   └── java/com/metabol/app/
        │       ├── MetabolApp.kt        # Application → AppContainer
        │       ├── MainActivity.kt      # edge-to-edge + DashboardScreen
        │       ├── di/AppContainer.kt   # DI manual (Room, repositório, analisadores)
        │       ├── domain/              # ── Kotlin puro, sem Android ──
        │       │   ├── model/
        │       │   │   ├── FoodItem.kt        # FoodItem, FoodCategory, NutritionSource
        │       │   │   ├── Meal.kt            # Meal, MealAnalysis, MetabolicMetrics, ImpactLevel
        │       │   │   └── FastingSession.kt  # FastingSession, FastingPlan, FastingStatus, MetabolicPhase
        │       │   └── engine/
        │       │       ├── MetabolicCalculator.kt  # IG médio, CG, carga insulinêmica, decomposição
        │       │       └── FastingEngine.kt        # metas de jejum + fase em tempo real
        │       ├── data/
        │       │   ├── nutrition/
        │       │   │   ├── FoodData.kt                  # registro da base + unidades caseiras
        │       │   │   ├── BrazilianFoodDatabase.kt     # ~75 alimentos brasileiros (TACO + IG + FII)
        │       │   │   ├── TextNormalizer.kt            # acentos, plurais, números, Levenshtein
        │       │   │   ├── NaturalLanguageMealParser.kt # texto livre → alimentos + porções
        │       │   │   ├── NutritionAnalyzer.kt         # interface, LocalNutritionAnalyzer, HybridNutritionAnalyzer
        │       │   │   └── ClaudeNutritionAnalyzer.kt   # IA opcional (SDK oficial Anthropic, JSON estruturado)
        │       │   ├── local/                           # Room
        │       │   │   ├── entity/Entities.kt           # MealEntity, FoodItemEntity, FastingSessionEntity
        │       │   │   ├── dao/MealDao.kt · dao/FastingDao.kt
        │       │   │   ├── MetabolDatabase.kt · Converters.kt · Mappers.kt
        │       │   └── repository/MetabolRepository.kt  # salvar refeição ⇒ iniciar jejum
        │       └── ui/
        │           ├── theme/                   # Color.kt, Type.kt, Theme.kt (dark fitness)
        │           └── dashboard/
        │               ├── DashboardViewModel.kt  # StateFlow + ticker de 1 s + preview ao vivo
        │               ├── DashboardScreen.kt     # tela principal (stateful + stateless + @Preview)
        │               └── components/
        │                   ├── FastingTimerCard.kt  # anel segmentado, contagens, linha do tempo de fases
        │                   ├── QuickMealInput.kt    # input em linguagem natural + pré-visualização
        │                   ├── MealImpactCard.kt    # kcal, macros, IG/CG, barra de impacto insulínico
        │                   ├── MealHistoryItem.kt
        │                   └── Formatters.kt
        └── test/java/com/metabol/app/          # testes JVM do parser e dos motores metabólicos
```

### Arquitetura (MVVM)

```
DashboardScreen ──eventos──▶ DashboardViewModel ──▶ HybridNutritionAnalyzer ──▶ parser local ─┐
      ▲                            │                                        └─▶ Claude (opcional)
      └──── StateFlow<UiState> ◀───┤
                                   └──▶ MetabolRepository ──▶ Room (meals, food_items, fasting_sessions)
                                              │
                                              └──▶ MetabolicCalculator / FastingEngine (domínio puro)
```

* **Domínio puro** (`domain/`): sem dependências Android, 100% testável na JVM.
* **Fonte única de verdade**: as métricas são sempre recalculadas a partir dos itens salvos.
* O `ViewModel` combina refeições + jejum ativo + um ticker de 1 s ⇒ o cronômetro e a fase atual se
  atualizam em tempo real, e a fase é recalculada a partir do relógio (sobrevive a fechar o app).

---

## 2. Modelos de dados e lógica metabólica

| Modelo | Papel |
|---|---|
| `FoodItem` | alimento porcionado: gramas, kcal, carbo, fibra, proteína, gordura, **IG**, **FII**, categoria, laticínio? |
| `Meal` | refeição salva: texto original, itens, `MetabolicMetrics` |
| `MetabolicMetrics` | totais, IG médio, CG + nível, carga insulinêmica + nível, score 0..1, % carbo × % proteína |
| `FastingSession` | jejum: início, fim (null = ativo), `FastingPlan` (marcos em horas) |
| `FastingStatus` | estado ao vivo: decorrido, fase atual, progresso, tempo até lipólise/cetose |

### Fórmulas (`MetabolicCalculator`)

* **Carboidrato disponível** = carboidrato − fibra
* **Carga glicêmica (CG)** = Σ IGᵢ × carbo disponívelᵢ / 100 → < 10 baixa · 10–19 média · ≥ 20 alta
* **IG médio** = CG × 100 / Σ carbo disponível (média ponderada pelos carboidratos)
* **Carga insulinêmica (CI)** = Σ FIIᵢ / 100 × kcalᵢ / 4 → "gramas-equivalentes de glicose"
  * O **Food Insulin Index** (Holt et al., 1997) mede a insulina de porções de 1000 kJ em relação à glicose.
    Como kcal/4 converte a energia do item em gramas de glicose isoenergética, a CI captura o efeito de
    **proteínas e laticínios**, que o IG ignora. < 20 baixo · 20–39 moderado · ≥ 40 alto.
* **Origem do estímulo**: carbo = CG; proteína = Σ proteínaᵢ × fator (laticínios/whey 1,2 · carnes/ovos/peixes 0,6 · vegetais 0,35).
* **Não quebra o jejum**: ≤ 25 kcal e CI ≤ 2 (café preto, chá, água) — o cronômetro continua.

Exemplos reais calculados pelo app:

| Refeição | kcal | CG | CI | Impacto insulínico | Cetose leve em |
|---|---|---|---|---|---|
| 2 pães de queijo e 1 café sem açúcar | 183 | 10,6 | 38,6 | moderado (23% vindo do queijo) | ~13,6 h |
| 1 café sem açúcar | 1 | 0 | 0 | — não quebra o jejum | — |
| 3 ovos mexidos com 1 fatia de queijo | 410 | 0 | 33,5 | moderado (100% proteína) | ~13,1 h |
| 1 scoop de whey com 1 banana | 189 | 9,3 | 46,9 | **alto** (CG baixa, mas whey é muito insulinogênico) | ~13,8 h |
| arroz com feijão, 1 bife e salada | 543 | 30,7 | 82,3 | alto | ~15,9 h |

### Motor de jejum (`FastingEngine`)

Intensidade da refeição `s = clamp(0,45·CG/40 + 0,40·CI/60 + 0,15·kcal/1000, 0, 1)`, que desloca os marcos:

| Fase | Começa em (refeição leve → pesada) |
|---|---|
| 1. Digestão / Pico de Insulina | 0 h |
| 2. Queda Glicêmica | 2 h → 4 h |
| 3. Queima de Gordura (lipólise) | 5 h → 10 h |
| 4. Cetose Leve | 12 h → 16 h |

Ao registrar uma refeição que não é "segura para jejum", o repositório encerra o jejum ativo e inicia um novo
(transação Room). Apagar a refeição que iniciou o jejum reabre o jejum anterior.

### Analisador de linguagem natural

`NaturalLanguageMealParser` funciona offline: normaliza o texto (acentos, plurais, "150g" → "150 g", "½"),
procura o **apelido mais longo** de cada alimento ("café com leite" vence "café"; "pão de queijo" vence "pão" e
"queijo"), aplica quantidades (números, "meia", "duas"...), unidades caseiras (colher de sopa/chá, xícara, concha,
fatia, scoop, lata...), tamanhos ("banana grande"), negação ("pão **sem** manteiga"), peso após o alimento
("arroz 200g") e tolera erros de digitação ("bananna").

Trechos não reconhecidos são enviados — só eles — ao **Claude** (`ClaudeNutritionAnalyzer`), que devolve JSON
validado por *structured outputs*. Sem chave configurada, o app funciona 100% offline.

---

## 3. Tela principal (`DashboardScreen`)

De cima para baixo:

1. **Jejum Inteligente** — anel com os segmentos coloridos de cada fase, tempo decorrido `HH:MM:SS`, % até a
   cetose, contagem para lipólise e cetose, barra de linha do tempo (Digestão → Queda → Lipólise → Cetose) e a
   lista de fases com o **horário real** em que cada uma começa.
2. **Diário de Refeições** — campo de texto livre, sugestões de exemplo e **pré-visualização ao vivo** (itens,
   kcal, CG, impacto insulínico) enquanto você digita.
3. **Última refeição** — kcal, barra de macros, cards de IG médio e CG, **barra de impacto insulínico**
   (baixo/moderado/alto) com marcador animado, origem do estímulo (carbo × proteína/laticínios) e alerta
   explicativo para laticínios (o caso do pão de queijo).
4. **Histórico** — refeições anteriores com nível de insulina e botão de remover.

O código está em `app/src/main/java/com/metabol/app/ui/dashboard/`. `DashboardContent` não tem estado e tem
`@Preview` com dados de exemplo.

---

## 4. Como rodar no Android Studio

1. **Requisitos**: Android Studio Ladybug (2024.2) ou mais novo, JDK 17 (já vem com o Studio), Android SDK 35.
2. `File ▸ Open…` e selecione a pasta `Metabol/`. Aguarde o *Gradle Sync* (baixa dependências na 1ª vez).
3. Selecione um emulador (API 26+) ou um aparelho com depuração USB e clique em **Run ▶** (`app`).
4. Testes: clique com o botão direito em `app/src/test` ▸ *Run Tests*, ou `./gradlew testDebugUnitTest`.
5. Pré-visualização: abra `DashboardScreen.kt` e use a aba **Split/Design** para ver `DashboardPreview`.

### (Opcional) Ativar a análise por IA

Crie/edite `local.properties` na raiz (o arquivo já é ignorado pelo git):

```properties
ANTHROPIC_API_KEY=sk-ant-...
```

Crie a chave em console.anthropic.com. O modelo padrão é `claude-opus-5-5` (em `app/build.gradle.kts`,
campo `CLAUDE_MODEL`). A chamada usa esforço baixo (extração simples) e o *fallback* no servidor em caso de recusa.

> **Produção:** não distribua um APK com a chave embutida — qualquer pessoa pode extraí-la. Mova a chamada do
> `ClaudeNutritionAnalyzer` para um backend seu e faça o app chamar esse endpoint.

---

## Próximos passos sugeridos

* Notificações (WorkManager) ao entrar em lipólise/cetose.
* Metas diárias de macros e perfil (peso, objetivo, sensibilidade à insulina) para personalizar os marcos.
* Integração com Health Connect (passos/treinos aceleram a depleção de glicogênio).
* Expandir a base local (TACO completa) com busca FTS no Room.

---

> ⚠️ Os valores são **estimativas educacionais** (IG, CG e índice insulinêmico variam entre pessoas e preparos).
> Não substituem orientação médica ou nutricional, especialmente para diabéticos, gestantes e pessoas em uso de
> medicação hipoglicemiante.
