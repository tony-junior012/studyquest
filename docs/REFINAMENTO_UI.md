# StudyQuest — Refinamento de interface e experiência

Data: 04/12/2026. Escopo: só a camada `view` e uma consulta nova no `SessaoFocoController`. As regras de XP,
Energia, níveis, limites e conclusão não foram alteradas. O esquema do banco também não mudou.

## Como a avaliação foi feita

A interface foi executada contra um MySQL 9.6 temporário (porta 3399, só com o perfil de demonstração). As telas foram
renderizadas a partir dos componentes Swing reais, em 1100×680 (tamanho mínimo da janela), 1366×768 e 1920×1080.
Os fluxos foram percorridos por um roteiro que clica nos botões e responde aos diálogos de verdade.

**Limitações da avaliação:**

- O IntelliJ IDEA não foi operado pelo agente. Os testes rodaram com o mesmo JUnit 4.12 e classpath do módulo.
- A sessão do Windows estava bloqueada durante a validação, então não houve captura da tela física. As capturas em
  `docs/capturas/` vêm do desenho real dos componentes (`printAll`), que é o mesmo código de pintura usado na tela.
- As medições de animação leem o estado dos componentes numa janela aberta de verdade.

## Problemas observados antes do refinamento

| # | Onde | Problema observado | Correção |
|---|---|---|---|
| 1 | Missões em 1100 px | A caixa "Todos os status" quebrava a linha e ficava cortada pela metade. As colunas Categoria, Dificuldade e Prazo apareciam truncadas ("Cate…", "02/12/2026 …"). | A barra de filtros usa um layout que desce as ações para uma segunda linha quando falta espaço (`LinhaAdaptavel`). As colunas ganharam larguras mínimas. A coluna Categoria foi incorporada a Disciplina ("Lazer" aparece no lugar da disciplina). Texto cortado mostra o valor completo na dica. |
| 2 | Caixas de seleção e campos numéricos | Desenho do Metal (seta preta em bloco, bordas quadradas, realce azul no valor), destoando dos campos de texto arredondados. | `CaixaSelecaoUI` e `CampoNumericoUI` passam a usar a mesma borda dos campos, com realce ao passar o mouse e foco na cor da marca. Caixas de seleção e botões de opção ganharam ícones no tema (`IconeEscolha`). |
| 3 | Prazo da missão | Digitação livre de "dd/mm/aaaa hh:mm", sem calendário. | Seletor de data com calendário (`CampoData` + `Calendario`) mais hora e minuto em campos limitados a 0–23 e 0–59 (`CampoDataHora`). O valor continua `LocalDateTime` e é gravado em `DATETIME`. |
| 4 | Histórico do Modo Foco | Só três períodos fixos numa caixa ("Hoje", "Últimos 7 dias", "Últimos 30 dias"), sem escolher datas. | Datas inicial e final com calendário, atalhos Hoje / 7 dias / 30 dias (o atalho em uso fica destacado), validação de intervalo invertido junto aos campos e a linha "Período aplicado: …". |
| 5 | Painel em 1366×768 | O conteúdo excedia a área e surgia barra de rolagem. O botão "Nova missão" ficava mais alto (52 px) que nas outras telas (36 px). | O botão não é mais esticado pelo layout. A lista de próximas entregas foi limitada a 5 itens, com espaçamento mais compacto. O painel cabe sem rolagem. |
| 6 | Formulário "Nova missão" | Passava da altura máxima do diálogo: a mensagem de erro do prazo ficava escondida sob a rolagem. | Categoria e Dificuldade ficam lado a lado, campos sem validação não reservam a linha de erro e a explicação da recompensa muda conforme a escolha ("vale 60 XP se concluída no prazo"). O formulário cabe inteiro. |
| 7 | Campo numérico desabilitado | Durante uma sessão de foco, a duração mostrava uma caixa branca dentro de um campo cinza. | O editor interno ficou transparente; o campo inteiro usa a cor de desabilitado. |
| 8 | Barra lateral | O nome longo do estudante quebrava diferente de uma tela para outra (às vezes cortado). | Largura de quebra fixa. |
| 9 | Carregamento | "Carregando…" piscava em toda troca de tela, mesmo em consultas de poucos milissegundos. | O aviso só aparece se a consulta passar de 250 ms e vem com um indicador giratório. Até lá o conteúdo anterior permanece. |

## Linguagem visual (consolidada)

O refinamento manteve a identidade existente: o logo e o ícone não foram alterados.

- **Paleta:** teal profundo (marca e foco), âmbar (XP) e neutros de papel. Energia em verde, âmbar ou vermelho por
  faixa.
- **Tipografia e espaçamento:** Segoe UI, base de 8 px.
- **Superfícies:** brancas com borda de 1 px, sem sombras nem gradientes.
- **Estados interativos:** todos os campos (texto, data, seleção e número) compartilham a mesma borda
  (`BordaCampo`):
  - neutra em repouso;
  - escurece ao passar o mouse;
  - teal com foco, inclusive quando o foco está num filho do campo composto;
  - vermelha com erro.
- **Botões:** primário, secundário, perigo e discreto. O botão discreto marcado indica um filtro ou atalho ativo.

## Datas e horários

| Campo | Controle | Tipo em Java | Banco |
|---|---|---|---|
| Prazo da missão | Calendário (dia) + hora + minuto | `LocalDateTime` | `DATETIME` |
| Histórico do foco: início e fim | Calendário (dia), sem horário | `LocalDate` | Consulta `data_hora_inicio >= início 00:00 AND < dia seguinte ao fim 00:00` |

O calendário funciona assim:

- Mostra o mês e o ano em português ("Dezembro de 2026"), com a semana começando no domingo.
- Navega com ‹ › por mês e « » por ano.
- Destaca o dia de hoje com contorno e a data escolhida com preenchimento.
- Tem o botão "Hoje".
- Funciona pelo teclado:
  - setas mudam o dia;
  - PageUp e PageDown mudam o mês, e com Shift mudam o ano;
  - Home vai para hoje;
  - Enter escolhe a data;
  - Esc fecha o calendário;
  - Alt+↓ ou F4 abre o calendário a partir do campo.

Digitar a data continua possível, com validação estrita: 31/02 é recusado em vez de virar 28/02.

Nenhuma restrição nova foi inventada. Datas passadas continuam aceitas no prazo, como antes, e o domínio segue sendo
quem valida. Os componentes foram escritos em Swing puro (cerca de 700 linhas: calendário, campo de data e campo de data e hora), sem biblioteca externa: um campo de data
não justifica uma dependência nova.

A nova consulta `SessaoFocoController.listarPorUsuarioEDatas(usuarioId, LocalDate, LocalDate)`:

- recusa datas ausentes ou um fim anterior ao início, com `RegraNegocioException`;
- reaproveita a consulta parametrizada existente do DAO.

## Animações

Todas as animações rodam em `javax.swing.Timer`, na Event Dispatch Thread, e só mudam o que é desenhado.

| Animação | Duração | Quando ocorre |
|---|---|---|
| Troca de tela | ~200 ms: esmaecimento + 6 px de deslocamento | Ao mudar de tela pela navegação |
| Barras de XP e Energia | 650 ms, desacelerando | Só quando o valor relido do banco mudou após uma operação bem-sucedida. Na primeira exibição a barra aparece direto. Ao subir de nível, recomeça do zero em vez de "voltar". |
| Avisos de sucesso/erro | 160 ms de esmaecimento | Quando o aviso surge, já com o resultado confirmado |
| Anel do Modo Foco | Atualização a cada 100 ms | O tempo vem sempre do relógio do `CronometroPomodoro`. Durante a gravação, o anel mostra "registrando…". |
| Indicador de carregamento | Giro contínuo | Só em consultas com mais de 250 ms |

**Reduzir animações** (Perfil → Preferências) ou `-Dstudyquest.animacoes=false` desliga as transições: tudo aparece
direto no estado final. A escolha é guardada nas preferências do usuário do sistema operacional, não no banco.

### Segunda rodada: movimento e interação

Esta rodada deixou a interface mais viva. Os efeitos são só visuais: rodam depois da confirmação do banco e não mudam
nenhuma regra, valor, cronômetro nem ordem de operação.

| Elemento | Comportamento |
|---|---|
| Celebração ao concluir (missão ou Pomodoro) | Confete sai do botão (ou do mostrador do Modo Foco). Uma ficha "+N XP" voa em curva até a barra de XP. Uma ficha de Energia (verde ou vermelha) voa até a barra de Energia. As barras só são relidas do banco quando a ficha chega e então dão um brilho. |
| Novo nível | Cartão central com medalha âmbar, raios girando e confete. Fecha com clique, Enter, Esc ou Espaço, ou sozinho após 3,6 s. Só aparece se o resultado gravado indicar subida de nível. |
| Navegação lateral | A pílula do item ativo desliza até o novo item (260 ms, com leve elástico). Os números da lateral contam até o valor novo. |
| Botões | Mudam de cor suavemente no hover e encolhem para 96% ao pressionar, voltando com elástico. |
| Tabelas | A linha sob o mouse ganha um realce leve. Uma missão aberta pelo Painel é selecionada e pisca em âmbar. |
| Painel | Os blocos entram em sequência. Os números (nível, Energia, minutos, contadores) contam até o valor. Cada próxima entrega é clicável, inclusive pelo teclado, e abre a missão em Missões. |
| Modo Foco | Halo que "respira" enquanto o tempo corre. O arco muda de cor ao pausar e tem um ponto âmbar na ponta. |
| Calendário | A grade desliza para o lado ao trocar de mês. |
| Estados vazios e de erro | Ilustração desenhada em código: uma prancheta que flutua devagar com estrela cintilante, ou um plugue desconectado em caso de erro. |

Com "Reduzir animações" ligado, não há confete nem voo: as barras atualizam na hora e o cartão de nível aparece
parado. Todos os efeitos são `javax.swing.Timer` na EDT, numa camada transparente (glass pane) que só fica visível
e só tem timer ativo enquanto há efeito na tela. Nenhuma biblioteca externa foi adicionada.

Verificação desta rodada:

- JUnit 30/30 sem banco e 62/62 com banco de teste.
- Fluxos F1–F12 todos OK. No F6, a barra de XP termina em 60/100 lido do banco, mesmo com a ficha voando.
- Medição das animações OK.
- Quadros capturados da janela real, com e sem animações.
- Depois de fechar o cartão de nível, a camada de efeitos fica invisível e inativa.

## Validação após o refinamento

| Verificação | Resultado |
|---|---|
| JUnit sem banco | **30/30**: os 6 originais de `StudyQuestTest` sem alteração, mais `CamposDataTest` (5 novos) |
| JUnit com banco de teste | **62/62**, incluindo o novo `c16`: período inclui os dias inteiros, exclui os vizinhos, muda o resultado e recusa intervalo invertido ou datas ausentes |
| Fluxos reais da interface (F1–F12) | **26/26 verificações OK** (lista abaixo) |
| Animações numa janela aberta | Barra no meio do caminho aos 110 ms (0,36) e exatamente 0,80 no fim. Transição em andamento aos 50 ms e concluída aos 450 ms. Com "Reduzir animações", estado final imediato. |
| Redimensionamento | Todas as telas renderizadas em 1100×680, 1366×768 e 1920×1080, sem conteúdo cortado. Na menor largura, as ações de Missões descem uma linha. |

Fluxos F1–F12:

- **F1–F2:** entrada com banco fora do ar e recuperação; criação de perfil.
- **F3:** prazo escolhido no calendário real (abrir → seta → Enter) e gravado como hoje+2 às 23:59.
- **F4:** 31/02 recusado junto ao campo.
- **F5:** exclusão de disciplina com missão bloqueada.
- **F6:** conclusão com +60 XP; a barra termina no valor do banco.
- **F7:** filtros de status.
- **F8–F9:** queda da conexão e banco fora do ar, com recuperação.
- **F10:** Pomodoro de 1 minuto completo, +1 XP.
- **F11:** histórico por datas: intervalo invertido apontado e não consultado; ontem–hoje = 1 sessão; mês passado = 0; atalho Hoje = 1.
- **F12:** Reduzir animações liga e desliga.

## Não realizado

- Execução e inspeção dentro do IntelliJ IDEA e captura da tela física (motivos na seção "Como a avaliação foi feita").
- Leitor de tela: os campos novos têm nomes e descrições acessíveis, mas não foram testados com NVDA ou Narrador.
- Escala de tela acima de 100% (DPI alto) não foi verificada.
- As referências `pbakaus/impeccable`, `emilkowalski/skills` e `miqdadbadjuber/anti-slop` não foram consultadas nesta
  etapa. As decisões partiram dos problemas observados nas telas e da linguagem visual já existente.

## Capturas

As telas finais estão em `docs/capturas/`:

- painel;
- missões, em 1366 e em 1100 px;
- nova missão, com e sem erros;
- calendário;
- disciplinas;
- Modo Foco, em repouso e pausado;
- histórico com período inválido;
- perfil com preferências;
- estado vazio.

Quadros da segunda rodada (14 a 19):

- confete e fichas de XP/Energia;
- cartão de novo nível;
- hover e destaque de linha;
- Modo Foco rodando;
- calendário trocando de mês;
- estado vazio ilustrado.
