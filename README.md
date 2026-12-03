# Metabol — Calorias, Carga Glicêmica, Insulina e Jejum Inteligente

App nativo para **Android, Windows e macOS** (Kotlin + Jetpack Compose / Compose Multiplatform + Material 3, modo claro e escuro do sistema) para quem segue um estilo de vida fitness:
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
├── .github/workflows/build.yml          # CI: APK + instaladores Windows (MSI/EXE) e macOS (DMG)
├── desktop/                             # ── versão Windows / macOS (Compose Multiplatform) ──
│   ├── build.gradle.kts                 # reutiliza o código compartilhado de app/ + empacotamento nativo
│   ├── icons/                           # metabol.ico (Windows), metabol.icns (macOS), metabol.png
│   └── src/main/kotlin/com/metabol/desktop/
│       ├── Main.kt                      # janela, ícone na bandeja, notificações de fase do jejum
│       ├── JsonFileStore.kt             # persistência em JSON (gravação atômica)
│       ├── DesktopContainer.kt          # DI + config da IA (env ou config.properties)
│       ├── AppDirs.kt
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
        │           ├── theme/                   # design system: Color.kt, Type.kt, Dimens.kt, Theme.kt
        │           └── dashboard/
        │               ├── common/                # compartilhado Android + desktop
        │               │   ├── DashboardPresenter.kt  # estado, ticker de 1 s, preview ao vivo, ações
        │               │   └── DashboardContent.kt    # navegação em abas (barra inferior ou lateral)
        │               ├── DashboardViewModel.kt  # Android: hospeda o presenter no viewModelScope
        │               ├── DashboardScreen.kt     # Android: liga ViewModel → DashboardContent + @Preview
        │               └── components/
        │                   ├── TabIcons.kt          # ícones de linha das abas
        │                   ├── MethodologyContent.kt# aba Metodologia (fórmulas e fontes)
        │                   ├── DesignSystem.kt      # primitivos: GroupSection, Group, Hairline, Pill, Metric, botão, alerta
        │                   ├── FastingTimerCard.kt  # anel de progresso, contagens, cronograma de fases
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

## 3. Navegação e telas

O app é organizado em **abas**, uma função por tela. No celular, a barra inferior tem Jejum, Histórico,
Projeção e Método, com um **botão "+" flutuante no centro** para registrar refeição; a partir de 900 dp vira
barra lateral com o botão "Registrar refeição" no topo. O conteúdo fica numa coluna de leitura de até 640 dp.

1. **Jejum** — data em cápsula, cartão do cronômetro com **anel em degradê** até a cetose e a fase atual,
   grade 2 × 2 de estatísticas (tempo até queima de gordura e cetose, início do jejum, jejuns concluídos),
   cronograma das fases com o **horário real** de início e a última refeição.
2. **Registrar** (botão "+") — campo de texto livre, sugestões e **pré-visualização ao vivo** (itens, kcal, CG,
   impacto insulínico). Ao registrar, o app abre a análise da refeição.
3. **Análise** (tela de detalhe, com voltar e apagar no topo) — kcal e barra de macros, grade com carga
   glicêmica, IG médio, carga insulinêmica e proteína, **medidor de impacto insulínico**, origem do estímulo
   e a lista de **alimentos**.
4. **Histórico** — gráfico de **calorias da semana**, filtros por período (Todas · Manhã · Tarde · Noite) e um
   cartão por refeição com etiquetas de impacto e CG; tocar abre a análise. Apagar pede **confirmação** e,
   se a refeição iniciou o jejum em andamento, avisa que o cronômetro também será apagado.
5. **Projeção** — perfil (idade, sexo, altura, peso, atividade; salvo só no aparelho) e dois modos:
   - *Previsão*: protocolo 14:10, 16:8, 18:6 ou 20:4 por N dias → perda estimada (gordura + água), déficit e
     consumo diário na janela alimentar, com aviso se ficar abaixo do mínimo calórico.
   - *Meta por prazo*: perder X kg em Y dias → protocolo e teto calórico; se a meta exigir mais de 1.100 kcal/dia
     de déficit ou consumo abaixo de 1.200 kcal (mulheres) / 1.500 kcal (homens), mostra os riscos e uma
     contraproposta segura (0,5–1 kg/semana) com o prazo ideal em semanas.
   Cálculos em `domain/engine/WeightProjectionEngine.kt` (Mifflin-St Jeor, GET, 7.700 kcal/kg).
6. **Metodologia** — como o app funciona, todas as fórmulas (CG, IG médio, carga insulinêmica, origem do
   estímulo, FII estimado, intensidade e marcos do jejum, regra de "não quebra o jejum", projeção de peso), fases e fontes.
   Os limites exibidos vêm das constantes do código, então nunca ficam desatualizados.

O código está em `app/src/main/java/com/metabol/app/ui/dashboard/`. `DashboardContent` recebe o estado e
cuida só da navegação entre abas; aceita `initialTab` para previews.

### Design system (`ui/theme/`)

Visual claro e suave: fundo lavanda, cartões brancos com cantos de 22 dp e sombra difusa tingida de
violeta, um único acento violeta com degradê para rosa (anel, barras, botão "+"), chips em cápsula e ícones
em quadrados tingidos. No modo escuro, fundo azul-noite e cartões elevados por tom, sem sombra. Tudo em
Compose, sem fontes ou bibliotecas extras.

| Token | Arquivo | Conteúdo |
|---|---|---|
| Cores | `Color.kt` | `MetabolPalette` semântica (fundo, cartão, preenchimentos, separador, sombra, 3 níveis de texto, acento + fim do degradê + tom suave, destrutivo e cores de significado), versões clara e escura. Acesso: `Metabol.colors`. |
| Tipografia | `Type.kt` | `MetabolText`: escala Large Title 34 → Caption 2 11 + números tabulares para cronômetro e kcal. |
| Espaçamento e forma | `Dimens.kt` | `Spacing` (grade de 4 pt), `Shape` (cartão 22, controle 16, pequeno 12, cápsula), `Size` (toque mínimo 44, botão 54, quadrado de ícone 44). |
| Componentes | `components/DesignSystem.kt` | `Group`/`GroupSection`, `StatTile`/`StatGrid`, `IconTile`, `FilterChips`, `PrimaryButton`, `SecondaryButton`, `Pill`, `ConfirmAlert`. |
| Tema | `Theme.kt` | `MetabolTheme` segue o modo do sistema e mapeia os tokens para o Material 3. |

Regras: componentes não usam hexadecimais nem números soltos; cores de significado (fase, impacto, macro)
só comunicam estado; o violeta é a cor de ação e de destaque.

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

## 5. Versão Windows e macOS

A versão desktop usa **Compose Multiplatform** e reaproveita, sem cópia, o mesmo código do Android: domínio,
base de alimentos, parser, IA, presenter, tema e todos os componentes visuais. Só a persistência muda
(arquivo JSON em vez de Room). Em janelas largas a tela usa **duas colunas**; ao estreitar, volta a uma.

Extras do desktop:
* **Ícone na bandeja (Windows) / barra de menus (macOS)** mostrando a fase atual do jejum. Fechar a janela
  apenas a esconde ali — o cronômetro continua. Clique no ícone para reabrir; use **Sair** no menu dele para encerrar.
* **Notificações do sistema** ao entrar em *Queda Glicêmica*, *Queima de Gordura* e *Cetose Leve*.
* **Enter** registra a refeição; **Shift+Enter** quebra a linha.

### Baixar os instaladores prontos (recomendado)

Cada push roda o workflow **Build** (aba *Actions* do GitHub), que gera:

| Artefato | Conteúdo |
|---|---|
| `Metabol-windows` | `Metabol-1.0.0.msi` e `Metabol-1.0.0.exe` (Windows 10/11, 64 bits) |
| `Metabol-macos` | `Metabol-1.0.0.dmg` (Mac com Apple Silicon: M1/M2/M3/M4) |
| `Metabol-android` | `app-debug.apk` |

Para publicar uma *Release* com todos os instaladores anexados: `git tag v1.0.0 && git push origin v1.0.0`.

> O instalador não é assinado. **Windows**: no aviso do SmartScreen clique em *Mais informações → Executar assim mesmo*.
> **macOS**: na primeira vez, clique com o botão direito no app → *Abrir* (ou `xattr -cr /Applications/Metabol.app`).
> O runtime Java já vem embutido — não é preciso instalar Java.

### Rodar/empacotar a partir do código

Requer JDK 17+ (o do Android Studio serve) e o Android SDK instalado (o build inclui o módulo Android).

```bash
./gradlew :desktop:run                              # abre o app
./gradlew :desktop:test                             # testes (parser, motores, armazenamento)
./gradlew :desktop:packageDistributionForCurrentOS  # gera o instalador do SO atual
```

No Windows use `gradlew.bat`. Os instaladores ficam em `desktop/build/compose/binaries/main/`
(`msi/`, `exe/`, `dmg/`). O `jpackage` só gera instaladores do sistema em que está rodando: o MSI/EXE
precisa ser gerado no Windows e o DMG no macOS — por isso o CI usa máquinas de cada sistema.
Para Mac Intel, gere o DMG em um Mac Intel com `packageDistributionForCurrentOS`.

### Dados e IA no desktop

| Sistema | Pasta de dados |
|---|---|
| Windows | `%APPDATA%\Metabol\` |
| macOS | `~/Library/Application Support/Metabol/` |

* `metabol.json` — refeições e jejuns (gravação atômica; um arquivo corrompido é copiado e o app continua).
* `config.properties` — criado na 1ª execução. Descomente `ANTHROPIC_API_KEY=...` para ativar a IA
  (ou defina a variável de ambiente `ANTHROPIC_API_KEY`).

---

## Próximos passos sugeridos

* Notificações no Android (WorkManager) ao entrar em lipólise/cetose (o desktop já notifica).
* Assinatura de código (Authenticode no Windows, notarização Apple no macOS) para remover os avisos de instalação.
* Metas diárias de macros e perfil (peso, objetivo, sensibilidade à insulina) para personalizar os marcos.
* Integração com Health Connect (passos/treinos aceleram a depleção de glicogênio).
* Expandir a base local (TACO completa) com busca FTS no Room.

---

> ⚠️ Os valores são **estimativas educacionais** (IG, CG e índice insulinêmico variam entre pessoas e preparos).
> Não substituem orientação médica ou nutricional, especialmente para diabéticos, gestantes e pessoas em uso de
> medicação hipoglicemiante.
