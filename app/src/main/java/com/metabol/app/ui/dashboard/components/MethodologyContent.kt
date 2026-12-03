package com.metabol.app.ui.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metabol.app.data.nutrition.BrazilianFoodDatabase
import com.metabol.app.domain.engine.FastingEngine
import com.metabol.app.domain.engine.WeightProjectionEngine
import com.metabol.app.domain.model.ActivityLevel
import com.metabol.app.domain.model.FastingProtocol
import com.metabol.app.domain.engine.MetabolicCalculator
import com.metabol.app.domain.model.MetabolicPhase
import com.metabol.app.ui.theme.Metabol
import com.metabol.app.ui.theme.MetabolText
import com.metabol.app.ui.theme.Shape
import com.metabol.app.ui.theme.Spacing
import com.metabol.app.ui.theme.color

/**
 * Aba "Método": explica como o app chega a cada número. Os limites e marcos vêm das
 * constantes de [MetabolicCalculator] e [FastingEngine], então o texto acompanha o código.
 */
@Composable
fun MethodologyContent(modifier: Modifier = Modifier) {
    val mc = MetabolicCalculator
    val fe = FastingEngine
    val wp = WeightProjectionEngine
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.section)) {
        GroupSection(title = "Como funciona", contentPadding = 0.dp) {
            Step(1, "Você descreve a refeição", "Texto livre, como “2 pães de queijo e 1 café sem açúcar”.")
            Hairline(startInset = 52.dp)
            Step(2, "O app reconhece alimentos e porções", "Cada item é comparado a uma base local de ${BrazilianFoodDatabase.foods.size} alimentos brasileiros, com medidas caseiras (unidade, fatia, colher, concha…).")
            Hairline(startInset = 52.dp)
            Step(3, "Calcula o impacto metabólico", "Calorias, macros, índice e carga glicêmica e a carga insulinêmica estimada.")
            Hairline(startInset = 52.dp)
            Step(4, "Inicia o jejum com metas próprias", "Quanto mais intensa a refeição, mais tarde começam a queima de gordura e a cetose.")
        }

        GroupSection(
            title = "Carboidrato e índice glicêmico",
            footer = "O IG mede a velocidade com que um carboidrato eleva a glicose (glicose pura = 100). A carga glicêmica combina essa velocidade com a quantidade ingerida.",
        ) {
            Formula("Carbo disponível = carboidratos − fibras")
            Explain("A fibra não é absorvida como glicose e por isso não entra nas contas glicêmicas.")
            Divider()
            Formula("CG = Σ (IG × carbo disponível) ÷ 100")
            Explain("Soma de cada alimento da refeição.")
            Ranges(
                "Carga glicêmica",
                "Baixa" to "< ${mc.GL_LOW_MAX.fmt0()}",
                "Moderada" to "${mc.GL_LOW_MAX.fmt0()}–${(mc.GL_MODERATE_MAX - 1).fmt0()}",
                "Alta" to "≥ ${mc.GL_MODERATE_MAX.fmt0()}",
            )
            Divider()
            Formula("IG médio = CG × 100 ÷ carbo disponível total")
            Explain("Média do IG ponderada pela quantidade de carboidrato de cada item.")
            Ranges("IG médio", "Baixo" to "≤ 55", "Moderado" to "56–69", "Alto" to "≥ 70")
        }

        GroupSection(
            title = "Índice insulinêmico",
            footer = "O IG ignora proteínas e laticínios, que também elevam a insulina. Por isso o app usa o Food Insulin Index (FII), medido em porções de 1000 kJ comparadas a 1000 kJ de glicose.",
        ) {
            Formula("CI = Σ (FII ÷ 100) × (kcal ÷ 4)")
            Explain("Carga insulinêmica em gramas-equivalentes de glicose: kcal ÷ 4 converte a energia do alimento em gramas de glicose com a mesma energia.")
            Ranges(
                "Carga insulinêmica",
                "Baixa" to "< ${mc.INSULIN_LOW_MAX.fmt0()}",
                "Moderada" to "${mc.INSULIN_LOW_MAX.fmt0()}–${(mc.INSULIN_MODERATE_MAX - 1).fmt0()}",
                "Alta" to "≥ ${mc.INSULIN_MODERATE_MAX.fmt0()}",
            )
            Explain("O medidor vai de 0 a ${mc.INSULIN_SCALE_MAX.fmt0()} g-equivalentes.")
            Divider()
            Formula("Origem do estímulo:\ncarbo = CG\nproteína = Σ gramas × fator")
            Explain("Fator por grama de proteína: laticínios e whey 1,2 · carnes, peixes e ovos 0,6 · demais 0,35. Mostra se a insulina vem mais do carboidrato ou da proteína.")
            Divider()
            Formula("FII estimado = (carbo disp. × IG ÷ 100 + proteína × fator) ÷ (kcal ÷ 4) × 100")
            Explain("Usado só para alimentos sem FII tabelado (por exemplo, os identificados pela IA). Limitado a 0–160.")
        }

        GroupSection(
            title = "Jejum",
            footer = "A intensidade é limitada entre 0 e 1. Os marcos são interpolados linearmente entre a refeição mais leve (0) e a mais pesada (1).",
        ) {
            Formula("Intensidade = 0,45 × CG ÷ 40\n+ 0,40 × CI ÷ 60\n+ 0,15 × kcal ÷ 1000")
            Explain("Pesa mais a carga glicêmica e a insulinêmica; o tamanho da refeição entra com peso menor.")
            Divider()
            Formula("Marco = leve + (pesada − leve) × intensidade")
            Spacer(Modifier.height(Spacing.s))
            MilestoneHeader()
            Milestone(MetabolicPhase.GLUCOSE_DROP, "Fim da digestão", fe.MIN_DIGESTION_H, fe.MAX_DIGESTION_H)
            Hairline()
            Milestone(MetabolicPhase.FAT_BURNING, "Queima de gordura", fe.MIN_FAT_BURNING_H, fe.MAX_FAT_BURNING_H)
            Hairline()
            Milestone(MetabolicPhase.KETOSIS, "Cetose leve", fe.MIN_KETOSIS_H, fe.MAX_KETOSIS_H)
            Divider()
            Formula("Não quebra o jejum: kcal ≤ ${mc.FASTING_SAFE_MAX_KCAL.fmt0()} e CI ≤ ${mc.FASTING_SAFE_MAX_INSULIN_LOAD.fmt0()}")
            Explain("Nesse caso (café ou chá puros, água) o registro entra no histórico sem reiniciar o cronômetro. Qualquer outra refeição encerra o jejum atual e começa um novo.")
        }

        GroupSection(title = "Fases", contentPadding = 0.dp) {
            MetabolicPhase.entries.forEachIndexed { i, phase ->
                if (i > 0) Hairline(startInset = 36.dp)
                Row(Modifier.padding(horizontal = Spacing.rowInset, vertical = Spacing.s), verticalAlignment = Alignment.Top) {
                    Dot(phase.color(), modifier = Modifier.padding(top = 7.dp))
                    Spacer(Modifier.width(Spacing.s))
                    Column {
                        Text(phase.title, style = MetabolText.body, color = Metabol.colors.label)
                        Text(phase.description, style = MetabolText.footnote, color = Metabol.colors.secondaryLabel)
                    }
                }
            }
        }

        GroupSection(
            title = "Projeção de peso",
            footer = "Estimativas lineares: não consideram adaptação metabólica, mudanças de composição corporal nem variações de retenção hídrica ao longo do tempo.",
        ) {
            Formula("TMB (homens) = 10 × peso + 6,25 × altura − 5 × idade + 5\nTMB (mulheres) = … − 161")
            Explain("Equação de Mifflin-St Jeor: peso em kg, altura em cm, idade em anos.")
            Divider()
            Formula("GET = TMB × fator de atividade")
            Explain(ActivityLevel.entries.joinToString(" · ") { "${it.label} ${it.factor.toString().replace('.', ',')}" })
            Divider()
            Formula("Déficit diário = GET × % do protocolo")
            Explain(FastingProtocol.entries.joinToString(" · ") { "${it.label} ${(it.minDeficit * 100).toInt()}–${(it.maxDeficit * 100).toInt()}%" } +
                ". O jejum restringe o horário; o déficit vem do que se come na janela.")
            Divider()
            Formula("Perda = déficit × dias ÷ ${wp.KCAL_PER_KG_FAT.kcal()} + água (0,5–1,5 kg)")
            Explain("Cerca de 7.700 kcal acumuladas equivalem a 1 kg de gordura. A água vem da redução do glicogênio nos primeiros dias.")
            Divider()
            Formula("Meta: déficit = kg × ${wp.KCAL_PER_KG_FAT.kcal()} ÷ prazo em dias")
            Explain("Seguro: ${wp.HEALTHY_DEFICIT_MIN.kcal()}–${wp.HEALTHY_DEFICIT_MAX.kcal()} kcal/dia (0,5–1 kg por semana). " +
                "A meta é considerada agressiva acima de ${wp.AGGRESSIVE_DEFICIT_LIMIT.kcal()} kcal/dia ou se o consumo ficar abaixo de " +
                "${wp.INTAKE_FLOOR_FEMALE.kcal()} kcal (mulheres) / ${wp.INTAKE_FLOOR_MALE.kcal()} kcal (homens); nesse caso o app propõe um prazo realista.")
        }

        GroupSection(
            title = "Fontes e limites",
            footer = "Estimativas educacionais para adultos saudáveis. A resposta real varia com sensibilidade à insulina, atividade física, sono e reservas de glicogênio. Não substituem orientação médica ou nutricional, especialmente para diabéticos e gestantes.",
        ) {
            Source("Composição dos alimentos", "TACO, Tabela Brasileira de Composição de Alimentos (NEPA/UNICAMP).")
            Divider()
            Source("Índice glicêmico", "International Tables of Glycemic Index (Atkinson et al., 2021).")
            Divider()
            Source("Índice insulinêmico", "Food Insulin Index (Holt et al., 1997; Bell, 2014). Alguns valores são estimados por similaridade de composição.")
            Divider()
            Source("Itens não encontrados", "Sem IA, são ignorados e avisados antes do registro. Com a análise por IA ativada, são identificados pelo Claude e passam pelas mesmas fórmulas.")
        }
    }
}

@Composable
private fun Step(n: Int, title: String, text: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.rowInset, vertical = Spacing.s), verticalAlignment = Alignment.Top) {
        Text(
            "$n",
            style = MetabolText.subheadline,
            fontWeight = FontWeight.SemiBold,
            color = Metabol.colors.onAccent,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .width(24.dp)
                .clip(Shape.capsule)
                .background(Metabol.colors.accent)
                .padding(vertical = 2.dp),
        )
        Spacer(Modifier.width(Spacing.s))
        Column {
            Text(title, style = MetabolText.body, color = Metabol.colors.label)
            Text(text, style = MetabolText.footnote, color = Metabol.colors.secondaryLabel)
        }
    }
}

@Composable
private fun Formula(text: String) {
    Text(
        text,
        style = MetabolText.subheadline.copy(fontFamily = FontFamily.Monospace, letterSpacing = 0.sp),
        color = Metabol.colors.label,
        modifier = Modifier
            .fillMaxWidth()
            .clip(Shape.small)
            .background(Metabol.colors.fillSecondary)
            .padding(horizontal = Spacing.s, vertical = 10.dp),
    )
}

@Composable
private fun Explain(text: String) {
    Text(text, style = MetabolText.footnote, color = Metabol.colors.secondaryLabel, modifier = Modifier.padding(top = Spacing.xs))
}

@Composable
private fun ColumnScope.Divider() {
    Spacer(Modifier.height(Spacing.m))
    Hairline()
    Spacer(Modifier.height(Spacing.m))
}

@Composable
private fun Ranges(label: String, vararg ranges: Pair<String, String>) {
    val c = Metabol.colors
    val colors = listOf(c.impactLow, c.impactModerate, c.impactHigh)
    Spacer(Modifier.height(Spacing.s))
    Text(label, style = MetabolText.footnote, color = c.secondaryLabel)
    Spacer(Modifier.height(Spacing.xxs))
    Row(Modifier.fillMaxWidth()) {
        ranges.forEachIndexed { i, (name, range) ->
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Dot(colors[i], size = 6.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(name, style = MetabolText.caption1, color = c.secondaryLabel)
                }
                Text(range, style = MetabolText.headline.copy(fontFeatureSettings = "tnum"), color = c.label)
            }
        }
    }
}

@Composable
private fun MilestoneHeader() {
    Row(Modifier.fillMaxWidth().padding(bottom = Spacing.xxs)) {
        Text("Marco", style = MetabolText.footnote, color = Metabol.colors.secondaryLabel, modifier = Modifier.weight(1f))
        Text("Leve", style = MetabolText.footnote, color = Metabol.colors.secondaryLabel, modifier = Modifier.width(56.dp), textAlign = TextAlign.End)
        Text("Pesada", style = MetabolText.footnote, color = Metabol.colors.secondaryLabel, modifier = Modifier.width(64.dp), textAlign = TextAlign.End)
    }
}

@Composable
private fun Milestone(phase: MetabolicPhase, label: String, light: Double, heavy: Double) {
    ListRow {
        Dot(phase.color())
        Spacer(Modifier.width(Spacing.s))
        Text(label, style = MetabolText.subheadline, color = Metabol.colors.label, modifier = Modifier.weight(1f))
        Text(formatHours(light), style = MetabolText.subheadline.copy(fontFeatureSettings = "tnum"), color = Metabol.colors.label, modifier = Modifier.width(56.dp), textAlign = TextAlign.End)
        Text(formatHours(heavy), style = MetabolText.subheadline.copy(fontFeatureSettings = "tnum"), color = Metabol.colors.label, modifier = Modifier.width(64.dp), textAlign = TextAlign.End)
    }
}

@Composable
private fun Source(title: String, text: String) {
    Text(title, style = MetabolText.subheadline, fontWeight = FontWeight.SemiBold, color = Metabol.colors.label)
    Text(text, style = MetabolText.footnote, color = Metabol.colors.secondaryLabel, modifier = Modifier.padding(top = 2.dp))
}
