# Metabol — Design system e decisões de UX

<img src="icon.png" width="72" align="right" alt="Ícone do Metabol">

Este documento descreve a linguagem visual do Metabol, os tokens do design system e as decisões de UX que
guiam as telas. Os tokens moram em `app/src/main/java/com/metabol/app/ui/theme/` e são usados igualmente no
Android e no desktop (Windows/macOS).

---

## 1. Princípios

1. **Uma tarefa por tela.** Hoje acompanha o jejum, Progresso mostra a evolução, Metas planeja, Perfil configura.
2. **Ação explícita.** O usuário controla o jejum: "Iniciar jejum" e "Encerrar jejum", não só efeitos colaterais
   de registrar uma refeição.
3. **Números que significam algo.** Resultados em peso ("90 → 86,0–87,5 kg"), horas até a meta e frases-veredito
   vêm primeiro; os números técnicos ficam recolhidos em "Detalhes técnicos" e "Como chegamos nisso".
4. **Saúde com tom acolhedor.** Metas agressivas não são bloqueadas com alarme: explicamos o risco (massa
   muscular, fadiga, efeito rebote) e oferecemos um caminho seguro com um toque ("Usar N semanas").
5. **Acessível por padrão.** Contraste AA em todo texto, alvos de toque de 44 dp, rótulos de acessibilidade em
   gráficos e controles, fonte mínima de 12.

---

## 2. Identidade

- **Ícone:** o "M" do Metabol em fitas dobradas, degradê verde → ciano, sobre fundo azul-petróleo escuro
  (`#023342`).
  - Android: ícone adaptativo em `app/src/main/res/mipmap-*/ic_launcher_foreground.png`, com o fundo em
    `ic_launcher_background` (`values/colors.xml`).
  - Windows: `desktop/icons/metabol.ico`. macOS: `desktop/icons/metabol.icns`.
  - Janela e bandeja do desktop: `desktop/src/main/resources/metabol-icon.png`.
  - Documentação: `docs/icon.png`.
- **Visual:** fundo lavanda, cartões brancos com sombra difusa tingida de violeta e um único acento violeta com
  degradê para rosa (anel, barras, botão "+"). No modo escuro: fundo azul-noite e cartões elevados por tom,
  sem sombra.
- **Fonte:** a fonte do sistema (Roboto no Android, Segoe UI no Windows, SF no macOS), com números tabulares
  no cronômetro, nas kcal e nos gráficos.

---

## 3. Tokens

### Cores (`Color.kt` → `Metabol.colors`)

| Papel | Claro | Escuro | Uso |
|---|---|---|---|
| `background` | `#F5F3FC` | `#0C0C15` | fundo das telas |
| `groupedSurface` | `#FFFFFF` | `#181826` | cartões |
| `fill` / `fillSecondary` | `#EFECF9` / `#F6F4FC` | `#262637` / `#1F1F2F` | trilhos, controles segmentados |
| `separator` | `#ECE9F4` | `#2A2A3C` | linhas finas, contorno de chips |
| `label` | `#1D1B2C` | `#F7F6FB` | texto principal |
| `secondaryLabel` | `#6E6A85` (5,2:1) | `#A9A6BE` | texto de apoio |
| `tertiaryLabel` | `#BDB9CE` | `#5C5A72` | **só** formas decorativas e controles desativados, nunca texto |
| `accent` | `#8B6CF0` | `#A084FF` | anel, barras, ícones, fundo do "+" |
| `accentText` | `#6D4FE0` (5,5:1) | `#B9A6FF` | texto e botões violetas |
| `accentEnd` | `#E989D6` | `#EE92DC` | fim do degradê |
| `accentSoft` | `#F0EBFE` | `#2B2548` | seleção, botão secundário |

**Cores de significado** (fase do jejum, impacto, macros) têm duas versões: a viva para formas (pontos, barras,
anel) e uma variante escura para texto, que passa AA sobre branco:

| Cor | Forma | Texto (claro) |
|---|---|---|
| verde | `#2FBF71` | `greenText #1B7F4B` (5,0:1) |
| amarelo | `#F2B233` | `yellowText #8A6100` |
| laranja | `#FF9447` | `orangeText #A6520B` (5,5:1) |
| vermelho | `#F0506E` | `redText #C2264B` (5,7:1) |
| azul-petróleo | `#2EB8CC` | `tealText #0E7C8C` |
| rosa | `#EC6FB4` | `pinkText #B8336F` |

`Metabol.colors.readable(cor)` devolve a variante de texto automaticamente; `ImpactLevel.textColor()` e
`MetabolicPhase.textColor()` fazem o mesmo para estados.

### Tipografia (`Type.kt` → `MetabolText`)

| Estilo | Tamanho / altura | Peso | Uso |
|---|---|---|---|
| `largeTitle` | 28 / 34 | Bold | título da aba |
| `title1` / `numeralLarge` | 32 / 40 | Bold, tabular | kcal, resultado em peso |
| `title2` / `title3` | 20 / 28 | Bold / SemiBold | títulos de seção |
| `headline` | 17 / 24 | SemiBold | títulos de cartão |
| `body` | 17 / 24 | Regular | texto, campos |
| `callout` / `subheadline` | 15 / 20 | Regular | apoio |
| `footnote` | 13 / 18 | Regular | notas, legendas longas |
| `caption1` / `caption2` | 12 / 16 | Medium / Regular | eixos de gráfico (mínimo) |
| `TimerDisplay` | 48 / 56 | Medium, tabular | cronômetro dentro do anel |

### Espaçamento, forma e tamanho (`Dimens.kt`)

- **Grade de 8 pt:** `Spacing` 4 (ajuste fino) · 8 · 16 (padding de cartão) · 24 (cartão hero) · 32 (entre seções).
- **Raios (`Shape`):** 12 (pequeno: chips internos, notas) · 16 (cartões, botões) · 24 (cartão hero, diálogos) · cápsula.
- **Tamanhos (`Size`):** toque mínimo 44 · botão 52 · quadrado de ícone 44 · ícone pequeno 16.
- Conteúdo limitado a 640 dp de largura; barra lateral a partir de 900 dp.

---

## 4. Componentes (`ui/dashboard/components/DesignSystem.kt`)

| Componente | Regra |
|---|---|
| `Group` / `GroupSection` | cartão branco com sombra suave; seção = título + cartão + rodapé opcional |
| `PrimaryButton` | **um por tela**, preenchido com `accentText`, 52 dp |
| `SecondaryButton` | ações de apoio (ex.: "Encerrar jejum"), fundo `accentSoft` |
| `TextAction` | link de texto com área de toque de 44 dp ("Comecei mais cedo", "Editar") |
| `FilterChips` | **único** componente de chip: filtros, protocolo, prazo, horário da refeição |
| `Segmented` | alternância de 2 modos (Jejum \| Calorias, Quanto vou perder? \| Quero perder X kg), 44 dp |
| `StepperRow` | número com − / + e digitação opcional (idade, altura, peso, prazo) |
| `StatTile` / `StatGrid` | grade 2 × 2 de indicadores; `highlighted` tinge o mais importante |
| `IconTile` | ícone de linha em quadrado tingido |
| `Pill` | status curto ("Não quebra o jejum", "Sua meta já é 16:8 ✓"), no máximo um por bloco |
| `ConfirmAlert` | confirmação; `destructive = false` para ações não destrutivas (encerrar jejum) |

Ícones: uma única família de ícones de linha (`TabIcons.kt`, traço de 1,8 dp).

---

## 5. Navegação

```
Hoje · Progresso · [ + ] · Metas · Perfil
                     │
                     ├─ Registrar refeição  → página Registrar → Análise
                     ├─ Iniciar jejum       → Agora / 1 h / 2 h / 3 h atrás
                     └─ Encerrar jejum      → confirmação com o tempo vs. a meta
```

- **Análise** abre a partir de qualquer cartão de refeição; seu "ⓘ" leva a **Como calculamos**.
- **Como calculamos** também é acessível pelo Perfil.
- Páginas de detalhe têm cabeçalho com "voltar"; a aba de origem continua destacada na barra.

---

## 6. Decisões da auditoria de UX

A auditoria (nota inicial 6,5/10) apontou seis problemas críticos. Como cada um foi resolvido:

| # | Problema | Solução |
|---|---|---|
| C1 | O anel media até a cetose, desconectado do protocolo do usuário | Anel mede até a **meta de jejum** (Perfil/Metas); fases viram marcadores; "Meta batida ✓" |
| C2 | Não havia como iniciar/encerrar o jejum sem registrar refeição | "Iniciar jejum agora", "Comecei mais cedo" e "Encerrar jejum" (com comemoração) |
| C3 | Refeição sempre registrada "agora" | Chips "Agora · 30 min · 1 h · 2 h atrás"; o jejum começa nesse horário |
| C4 | Texto secundário e violeta abaixo de 4,5:1 | Novos tokens `secondaryLabel`, `accentText` e variantes `*Text` |
| C5 | Metas pedia digitação e mostrava só kcal | Chips + steppers, resultado em peso com gráfico, medidor de ritmo, ações "Usar…" |
| C6 | Lixeira em todo cartão (risco de toque acidental) | Apagar só dentro da Análise, no fim, com confirmação |

Também: nomes de fase em verbos curtos ("Insulina baixando", "Queimando gordura"), veredito no topo da
análise, estados vazios com próxima ação, Progresso com sequência/recorde/taxa de sucesso e o campo de
registro fixo acima do teclado.
