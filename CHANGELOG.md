# Changelog

Todas as mudanças relevantes do Metabol. Datas no formato AAAA-MM-DD.

## [Não lançado] — 2026-12-03

### Auditoria de UX
- **Meta de jejum:** o anel mede o progresso até o protocolo escolhido (14:10, 16:8, 18:6 ou 20:4), com as
  fases como marcadores e "Meta batida ✓".
- **Iniciar e encerrar jejum** manualmente ("Agora" ou 1–3 h atrás); encerrar comemora a meta ou mostra quanto faltou.
- **Horário da refeição:** Agora, 30 min, 1 h ou 2 h atrás; o jejum começa nesse horário.
- **Navegação:** Hoje · Progresso · + · Metas · Perfil. O "+" abre uma folha de ações; Análise e Como
  calculamos viraram páginas de detalhe.
- **Registrar:** refeições recentes com um toque e campo de texto fixo acima do teclado.
- **Análise:** frase-veredito no topo, detalhes técnicos recolhidos e "Apagar refeição" no fim. Sem lixeira nos cartões.
- **Progresso:** gráfico da semana Jejum | Calorias com a linha da meta; sequência atual, melhor sequência,
  jejuns concluídos e taxa de sucesso (`FastingStatsCalculator`).
- **Metas:** resumo do perfil, entradas por chips e −/+, resultado em peso com gráfico, medidor de ritmo semanal
  com a zona saudável e ações "Usar N semanas" / "Começar protocolo".
- **Perfil:** steppers, atividade com exemplos, meta de jejum e acesso à metodologia.
- **Acessibilidade:** todo texto com contraste AA; grade de 8 pt; raios 12/16/24; escala tipográfica com mínimo 12.
- **Correção:** apagar uma refeição não reabre um jejum encerrado pelo usuário; encerrar nunca grava fim anterior ao início.

### Visual e identidade
- Novo visual lavanda suave, cartões brancos com sombra violeta e degradê violeta → rosa.
- Novo ícone "M" (verde → ciano sobre azul-petróleo) no Android (adaptativo), Windows, macOS e na documentação.

### Funcionalidades
- **Projeção de peso** (Metas): previsão por protocolo e meta por prazo com trava de segurança clínica
  (Mifflin-St Jeor, GET, 7.700 kcal/kg, déficit seguro de 500–1.000 kcal/dia).
- **Metodologia:** fórmulas, fases e fontes, com limites lidos das constantes do código.
- Organização em abas, redesenho seguindo as Human Interface Guidelines e confirmação ao apagar.
- **Versão desktop** para Windows e macOS (Compose Multiplatform) com bandeja e notificações de fase.

### Base
- Análise de refeições em português (parser local + IA opcional), CG, IG médio, carga insulinêmica e
  cronômetro de jejum com fases ajustadas à refeição.
