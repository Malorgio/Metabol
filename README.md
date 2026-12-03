<p align="center">
  <img src="docs/icon.png" width="112" alt="Ícone do Metabol">
</p>

<h1 align="center">Metabol</h1>
<p align="center"><b>Calorias, carga glicêmica, insulina e jejum inteligente</b><br>
Android · Windows · macOS</p>

App nativo (Kotlin + Jetpack Compose / Compose Multiplatform + Material 3, modo claro e escuro do sistema) para
quem segue um estilo de vida fitness: você digita o que comeu em português ("2 pães de queijo e 1 café sem
açúcar"), e o app calcula calorias, macros, **IG médio**, **carga glicêmica**, **índice insulinêmico estimado** e
inicia automaticamente um **cronômetro de jejum** que mede o progresso até a sua meta (14:10 a 20:4), com as
fases metabólicas ajustadas ao impacto da refeição. Também projeta a **perda de peso** com cada protocolo, com
trava de segurança clínica.

<p align="center">
  <img src="docs/screenshots/hoje.png" width="200" alt="Tela Hoje">
  <img src="docs/screenshots/progresso.png" width="200" alt="Tela Progresso">
  <img src="docs/screenshots/metas.png" width="200" alt="Tela Metas">
  <img src="docs/screenshots/analise.png" width="200" alt="Tela Análise">
</p>
<p align="center">
  <img src="docs/screenshots/registrar.png" width="200" alt="Tela Registrar refeição">
  <img src="docs/screenshots/perfil.png" width="200" alt="Tela Perfil">
  <img src="docs/screenshots/hoje-escuro.png" width="200" alt="Tela Hoje no modo escuro">
  <img src="docs/screenshots/primeiro-uso.png" width="200" alt="Primeiro uso, sem dados">
</p>
<p align="center">
  <img src="docs/screenshots/desktop.png" width="820" alt="Versão desktop com barra lateral">
</p>

**Documentação:** este README (estrutura, fórmulas, telas, como rodar) ·
[`docs/DESIGN.md`](docs/DESIGN.md) (design system, tokens e decisões de UX) ·
[`CHANGELOG.md`](CHANGELOG.md) (histórico de versões).

---

## 1. Estrutura de pastas

```
Metabol/
├── settings.gradle.kts · build.gradle.kts · gradle.properties
├── gradle/libs.versions.toml            # catálogo de versões (AGP 8.7, Kotlin 2.0.21, Compose BOM, Room 2.6)
├── gradlew · gradle/wrapper/            # Gradle 8.11.1
├── .github/workflows/build.yml          # CI: APK + instaladores Windows (MSI/EXE) e macOS (DMG)
├── docs/                                # icon.png, screenshots/, DESIGN.md (design system e UX)
├── CHANGELOG.md
├── desktop/                             # ── versão Windows / macOS (Compose Multiplatform) ──
│   ├── build.gradle.kts                 # reutiliza o código compartilhado de app/ + empacotamento nativo
│   ├── icons/                           # metabol.ico (Windows), metabol.icns (macOS), metabol.png
│   └── src/main/kotlin/com/metabol/desktop/
│       ├── Main.kt                      # janela, ícone na bandeja, notificações de fase do jejum
│       ├── JsonFileStore.kt             # refeições e jejuns em JSON (gravação atômica)
│       ├── JsonProfileStore.kt          # perfil e meta de jejum em JSON
│       ├── DesktopContainer.kt          # DI + config da IA (env ou config.properties)
│       └── AppDirs.kt                   # pastas de dados por sistema
│   └── src/main/resources/metabol-icon.png  # ícone da janela e da bandeja
└── app/
    ├── build.gradle.kts                 # Compose, KSP (Room), kotlinx.serialization, SDK Anthropic
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── res/                     # tema da janela, ícone adaptativo (mipmap-*/ic_launcher_foreground.png)
        │   └── java/com/metabol/app/
        │       ├── MetabolApp.kt        # Application → AppContainer
        │       ├── MainActivity.kt      # edge-to-edge + DashboardScreen
        │       ├── di/AppContainer.kt   # DI manual (Room, repositório, analisadores)
        │       ├── domain/              # ── Kotlin puro, sem Android ──
        │       │   ├── model/
        │       │   │   ├── FoodItem.kt        # FoodItem, FoodCategory, NutritionSource
        │       │   │   ├── Meal.kt            # Meal, MealAnalysis, MetabolicMetrics, ImpactLevel
        │       │   │   ├── FastingSession.kt  # FastingSession, FastingPlan, FastingStatus, MetabolicPhase
        │       │   │   └── WeightProjection.kt# UserProfile, FastingProtocol, WeightForecast, WeightGoalResult
        │       │   └── engine/
        │       │       ├── MetabolicCalculator.kt    # IG médio, CG, carga insulinêmica, decomposição
        │       │       ├── FastingEngine.kt          # metas de jejum + fase em tempo real
        │       │       ├── FastingStats.kt           # sequência, recorde, taxa de sucesso, semana
        │       │       └── WeightProjectionEngine.kt # TMB, GET, previsão e meta com trava clínica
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
        │       │   ├── store/                           # interfaces compartilhadas com o desktop
        │       │   │   ├── MetabolStore.kt              # refeições + jejuns (iniciar/encerrar)
        │       │   │   └── ProfileStore.kt              # perfil + meta de jejum
        │       │   └── repository/
        │       │       ├── MetabolRepository.kt         # Room: salvar refeição ⇒ iniciar jejum
        │       │       └── PreferencesProfileStore.kt   # perfil e meta em SharedPreferences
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
        │                   ├── DesignSystem.kt      # primitivos: Group, StatTile, chips, botões, alerta…
        │                   ├── FastingTimerCard.kt  # Hoje: anel da meta, iniciar/encerrar, fases
        │                   ├── QuickMealInput.kt    # Registrar: quando, recentes, compositor fixo
        │                   ├── MealImpactCard.kt    # Análise: veredito, macros, impacto insulínico
        │                   ├── MealHistoryItem.kt   # cartões de refeição + gráficos da semana
        │                   ├── ProjectionContent.kt # Metas e Perfil (steppers, medidor de ritmo)
        │                   ├── MethodologyContent.kt# Como calculamos (fórmulas e fontes)
        │                   └── Formatters.kt
        └── test/java/com/metabol/app/          # testes JVM: parser, motores, projeção, estatísticas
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
* O `DashboardPresenter` (compartilhado; no Android vive dentro do `ViewModel`) combina refeições + jejum ativo +
  perfil + meta + um ticker de 1 s ⇒ o cronômetro e a fase atual se atualizam em tempo real, e a fase é
  recalculada a partir do relógio (sobrevive a fechar o app).
* Persistência atrás de interfaces (`MetabolStore`, `ProfileStore`): Room + SharedPreferences no Android,
  arquivos JSON no desktop.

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
| 1. Digerindo (pico de insulina) | 0 h |
| 2. Insulina baixando | 2 h → 4 h |
| 3. Queimando gordura (lipólise) | 5 h → 10 h |
| 4. Cetose leve | 12 h → 16 h |

Ao registrar uma refeição que não é "segura para jejum", o repositório encerra o jejum ativo e inicia um novo
(transação Room), a partir do horário escolhido ("Agora", 30 min, 1 h ou 2 h atrás). Também é possível
**iniciar** um jejum sem refeição (usa intensidade média, `FastingEngine.MANUAL_INTENSITY`) e **encerrá-lo**
manualmente. Apagar a refeição que iniciou o jejum em andamento reabre o jejum anterior; um jejum encerrado
pelo usuário nunca é reaberto.

O anel da tela Hoje mede o progresso até a **meta** (`FastingProtocol.fastingHours`); as fases aparecem como
marcadores sobre ele. `FastingStatsCalculator` calcula a sequência de dias que bateram a meta, o recorde, a taxa
de sucesso e as horas de jejum de cada um dos últimos 7 dias.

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

O app tem **quatro abas** no celular (Hoje · Progresso · **+** · Metas · Perfil). O botão "+" central abre uma
folha de ações: **Registrar refeição** e **Iniciar jejum** (ou **Encerrar jejum**, se houver um em andamento).
A partir de 900 dp a navegação vira barra lateral com o botão "Novo registro". O conteúdo fica numa coluna de
leitura de até 640 dp.

1. **Hoje** — o anel mede o progresso até a **meta de jejum** escolhida (ex.: 16h no 16:8), com marcadores das
   fases e "faltam Xh" / "Meta batida ✓". Sem jejum ativo: "Iniciar jejum agora" e "Comecei mais cedo"
   (1, 2 ou 3 h atrás). Com jejum: fase atual em verbo curto ("Insulina baixando"), horário da meta e
   "Encerrar jejum" (pede confirmação e mostra quanto faltou ou comemora a meta batida). Abaixo: sequência
   atual, recorde, tempo até queimar gordura e até a cetose leve, cronograma das fases e a última refeição.
2. **Registrar** (página) — "Quando você comeu?" (Agora · 30 min · 1 h · 2 h atrás), **Recentes**, sugestões e
   pré-visualização ao vivo; o campo de texto fica **fixo no rodapé**, acima do teclado. Ao registrar, abre a análise.
3. **Análise** (página, aberta de qualquer refeição) — frase-veredito no topo ("Impacto moderado: você volta a
   queimar gordura por volta das 22:35"), kcal e macros, medidor de impacto insulínico, "Detalhes técnicos"
   recolhidos, alimentos e **"Apagar refeição"** no fim (com confirmação). O "ⓘ" abre a metodologia.
4. **Progresso** — gráfico da semana com alternância **Jejum | Calorias** (horas de jejum por dia com a linha
   tracejada da meta), blocos de sequência atual, melhor sequência, jejuns concluídos e taxa de sucesso, e a
   lista de refeições com filtros (Todas · Manhã · Tarde · Noite). Os cartões não têm lixeira.
5. **Metas** — resumo do perfil com "Editar" e dois modos, com entradas por chips + ajuste fino (sem digitar):
   - *Quanto vou perder?*: protocolo + prazo → resultado **em peso** ("90 → 86,0–87,5 kg") com gráfico da
     faixa, consumo diário na janela e botão "Usar 18:6 como meta de jejum".
   - *Quero perder X kg*: medidor do **ritmo semanal** com a zona saudável (0,5–1 kg/semana) destacada; se viável,
     "Começar protocolo X"; se agressivo, explica os riscos com tom acolhedor e oferece "Usar N semanas".
   Os números técnicos ficam em "Como chegamos nisso". Cálculos em `domain/engine/WeightProjectionEngine.kt`.
6. **Perfil** — idade, altura e peso com botões −/+, sexo, nível de atividade com exemplos, **meta de jejum**
   (14:10 a 20:4, define o anel) e o acesso a **Como calculamos** (metodologia: fórmulas, fases e fontes).

Estatísticas de jejum (sequência, recorde, taxa de sucesso, semana) em `domain/engine/FastingStats.kt`.

O código está em `app/src/main/java/com/metabol/app/ui/dashboard/`. `DashboardContent` recebe o estado e
cuida só da navegação; as ações chegam num único `DashboardActions`. Aceita `initialTab` para previews.

### Design system (`ui/theme/`)

Visual claro e suave: fundo lavanda, cartões brancos com cantos de 22 dp e sombra difusa tingida de
violeta, um único acento violeta com degradê para rosa (anel, barras, botão "+"), chips em cápsula e ícones
em quadrados tingidos. Todo texto passa no contraste WCAG AA (4,5:1): cores vivas só em formas, e cada cor
de significado tem uma variante escura para texto (`greenText`, `redText`, `accentText`…). No modo escuro, fundo azul-noite e cartões elevados por tom, sem sombra. Tudo em
Compose, sem fontes ou bibliotecas extras.

| Token | Arquivo | Conteúdo |
|---|---|---|
| Cores | `Color.kt` | `MetabolPalette` semântica (fundo, cartão, preenchimentos, separador, sombra, 3 níveis de texto, acento + fim do degradê + tom suave, destrutivo e cores de significado), versões clara e escura. Acesso: `Metabol.colors`. |
| Tipografia | `Type.kt` | `MetabolText`: escala enxuta (28/34 título, 20 seção, 17 corpo, 15 apoio, 13 nota, 12 legenda; mínimo 12) + números tabulares. |
| Espaçamento e forma | `Dimens.kt` | `Spacing` (grade de 8 pt: 8/16/24/32), `Shape` (12 · 16 · 24 · cápsula), `Size` (toque mínimo 44, botão 52, quadrado de ícone 44). |
| Componentes | `components/DesignSystem.kt` | `Group`/`GroupSection`, `StatTile`/`StatGrid`, `IconTile`, `FilterChips`, `PrimaryButton`, `SecondaryButton`, `Pill`, `ConfirmAlert`. |
| Tema | `Theme.kt` | `MetabolTheme` segue o modo do sistema e mapeia os tokens para o Material 3. |

Regras: componentes não usam hexadecimais nem números soltos; cores de significado (fase, impacto, macro)
só comunicam estado; o violeta é a cor de ação e de destaque; **um botão principal por tela**; um único
componente de chip (`FilterChips`) para filtros e escolhas.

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
* Metas diárias de macros e registro de peso ao longo do tempo (comparar com a projeção).
* Integração com Health Connect (passos/treinos aceleram a depleção de glicogênio).
* Expandir a base local (TACO completa) com busca FTS no Room.

---

> ⚠️ Os valores são **estimativas educacionais** (IG, CG e índice insulinêmico variam entre pessoas e preparos).
> Não substituem orientação médica ou nutricional, especialmente para diabéticos, gestantes e pessoas em uso de
> medicação hipoglicemiante.
