# StudyQuest — Validação integrada

Data: 04/12/2026. Fluxo validado: interface Swing → controllers → regras do domínio (`MotorGamificacao`, `Usuario`,
`Tarefa`) → DAOs → JDBC → MySQL.

**Ambiente:** JDK 8 (Temurin 1.8.0_514), JUnit 4.12 + hamcrest 1.3, driver `lib/mysql-connector-j-26.10.0.jar`.
Os testes usaram um **MySQL 9.6 temporário e isolado** (porta 3399, pasta temporária). O banco do dia a dia não
recebeu nenhum dado de teste.

**Referência das regras:** tabela de gamificação de `DOCUMENTACAO.md`:

- Estudo no prazo: dificuldade × 20 XP e Energia +5.
- Estudo com atraso: 50 % do XP e Energia −15.
- Lazer: 0 XP e Energia +10.
- Foco: 1 XP por minuto, sem efeito na Energia.
- Níveis em 100, 300, 600… XP.

Nenhum valor de XP, Energia, limite ou condição foi alterado nesta etapa.

## Cenários executados

Os cenários **C01–C15** são automatizados em `test/studyquest/dao/CenariosProdutoIntegracaoTest.java`. O **P1**
usou dois processos Java separados. Os cenários **F1–F10** passaram pela interface real: botões clicados e
diálogos modais respondidos por um roteiro, contra o banco temporário.

| ID | Cenário | Passos | Esperado | Observado | Status |
|---|---|---|---|---|---|
| C01 | CRUD de disciplina com dependência | Cadastrar → consultar → editar (nome, carga, período) → criar missão vinculada → excluir disciplina → excluir missão → excluir disciplina | Dados gravados e relidos; exclusão bloqueada enquanto houver missão; depois permitida | Igual ao esperado | OK |
| C02 | Disciplina com entradas inválidas | Nome vazio; professor só com espaços; carga "abc", vazia, 0; período 0 e 13; nome com 101 caracteres; usuário, disciplina e exclusão com ID inexistente; edição com período 99 | Mensagem específica para cada caso; nada gravado; edição inválida preserva o valor anterior | Igual; o nome longo gera "um dos textos é maior que o permitido" | OK |
| C03 | CRUD de missão: categoria, dificuldade, prazo e evidência | Criar Estudo (prazo em texto "20/12/2099 23:59", dificuldade 4) → mudar para Lazer sem disciplina → tentar voltar a Estudo sem disciplina → Estudo com disciplina → evidência arquivo → link → evidência em branco → remover → excluir | Valores relidos iguais; Estudo exige disciplina; evidência em branco rejeitada sem apagar a anterior; remoção limpa | Igual ao esperado | OK |
| C04 | Missão com entradas inválidas | Título vazio; dificuldade 0, 6 e "x"; categoria "Trabalho"; Estudo sem disciplina; prazo nulo, "abc", vazio, **"31/02/2099"**, "10/13/2099"; título com 151 caracteres; disciplina, usuário e missão inexistentes | Todas rejeitadas com mensagem; nada gravado | **1ª execução: "31/02/2099" foi aceita e gravada como 28/02/2099.** Após a correção D1, todas rejeitadas | OK (corrigido) |
| C05 | Conclusão no prazo, com atraso, Lazer e no limite | Estudo dificuldade 5 no prazo → Estudo dificuldade 4 vencida (status Atrasada) → Lazer → Estudo dificuldade 1 concluída exatamente no prazo | +100 XP, nível 2, Energia 100 (teto) → +40 XP, Energia 85 → +0 XP, Energia 95 → +20 XP, Energia 100; data de conclusão e marcador gravados | XP 100/140/140/160; nível 2; limite 300; Energia 100/85/95/100 | OK |
| C06 | Limites de Energia e vários níveis | 8 missões de Estudo dificuldade 5 concluídas com atraso | 8 × 50 = 400 XP → nível 3 (limite 600); Energia 100 − 8 × 15 fica em 0, sem negativo | XP 400, nível 3, limite 600, Energia 0 | OK |
| C07 | Recompensa da missão só uma vez | Concluir → concluir de novo → reaplicar recompensa → reaplicar com novas instâncias (como ao reabrir) → editar prazo da concluída → recompensar missão aberta | Só a primeira concede XP; as demais são recusadas; XP permanece 60 | Igual ao esperado | OK |
| C08 | Conclusão atômica | Concluir com usuário inexistente; depois com o usuário correto | Rollback: missão continua Pendente, sem data de conclusão nem marcador; depois conclui normalmente | Igual ao esperado | OK |
| C09 | Sessões de foco e XP | Registrar 25 min, Pomodoro padrão (25 min) e 240 min → listar → reaplicar recompensa de sessão relida → consultar por período | 25 + 25 + 240 = 290 XP; Energia inalterada; marcador gravado; reaplicação recusada; período correto | Igual (290 XP, nível 2, Energia 100) | OK |
| C10 | Sessão de foco inválida | Duração 0 e 241; início nulo; missão inexistente; usuário inexistente | Rejeitadas; sessão do usuário inexistente desfeita por rollback; 0 XP | Igual ao esperado | OK |
| C11 | Filtros refletem gravações | Filtrar por disciplina e status → mover missão de disciplina → concluir a atrasada → filtrar de novo | Resultados mudam conforme o banco; ordem: abertas por prazo, concluídas por último | Igual ao esperado | OK |
| C12 | Persistência após fechar e reabrir (conexão) | Gravar missão com acentos, prazo, evidência, conclusão e sessão → fechar a conexão → ler com novas instâncias | Todos os campos iguais; XP 130, nível 2 | Igual ao esperado | OK |
| C13 | Banco indisponível | Apontar para porta sem servidor → operar → restaurar → operar | Mensagem "Não foi possível conectar…" sem URL, host, porta ou usuário; reconecta sozinho | Igual ao esperado | OK |
| C14 | Conexão derrubada durante o uso | `KILL` da conexão do sistema por outra sessão → operação seguinte | Operação seguinte funciona sem reiniciar | **1ª execução: falhou ("comunicação com o banco falhou") e continuaria falhando até reiniciar o programa.** Após a correção D2, funciona | OK (corrigido) |
| C15 | Perfil | Editar nome → nome em branco → cadastrar sem nome → nome com 101 caracteres → usuário inexistente → excluir com disciplina → excluir sem vínculos | Validações com mensagem; banco preservado; exclusão bloqueada com vínculos e permitida sem | Igual ao esperado | OK |
| P1 | Fechar e reabrir o programa (processos distintos) | Processo 1 grava perfil, disciplina, missão com evidência, conclusão e sessão de 45 min; processo 2 lê | Processo 2 vê tudo: XP 60 + 45 = 105, nível 2; recompensa repetida bloqueada | `xp=105 nivel=2 energia=100`, status Concluída, evidência, sessão de 45 min; "A recompensa desta tarefa já foi aplicada." | OK |
| F1 | Interface: banco fora do ar na entrada | Abrir a entrada com banco inacessível → religar → "Tentar novamente" | Estado de erro amigável sem detalhes técnicos; lista volta | Igual ao esperado | OK |
| F2 | Interface: criar perfil | "Criar perfil" vazio → nome válido | Erro junto ao campo; perfil gravado | Igual ao esperado | OK |
| F3 | Interface: diálogos de disciplina e missão | Preencher "Nova disciplina" e "Nova missão" e confirmar | Registros gravados; aviso de sucesso | Igual ao esperado | OK |
| F4 | Interface: data inexistente | "Nova missão" com prazo 31/02/2027 | Erro junto ao campo; nada gravado | Igual ao esperado | OK |
| F5 | Interface: excluir disciplina com missão | Selecionar → Excluir | Bloqueado com orientação | Igual ao esperado | OK |
| F6 | Interface: concluir missão | Selecionar → Concluir → confirmar | +60 XP; aviso com a recompensa; Concluir/Editar desabilitados | Igual ao esperado | OK |
| F7 | Interface: filtros | Status Pendente / Concluída / Todos | 0 / 1 / todas as linhas | Igual ao esperado | OK |
| F8 | Interface: queda da conexão | `KILL` da conexão → navegar para outra tela | Tela carrega normalmente | Igual ao esperado (após D2) | OK |
| F9 | Interface: banco cai e volta | Banco inacessível → abrir Missões → religar → "Tentar novamente" | Erro amigável; recuperação | Igual ao esperado | OK |
| F10 | Interface: Pomodoro completo | Duração 1 min → Iniciar → aguardar 62 s | Sessão gravada, +1 XP, cronômetro parado | Igual ao esperado | OK |

**Suítes JUnit:** executadas fora da IDE, com `JUnitCore` e o mesmo classpath do módulo.

- Sem banco: **25/25**. Inclui os **6 testes originais** de `StudyQuestTest`, sem alteração, além de
  `RestauracaoPersistenciaTest` (9), `CronometroPomodoroTest` (7) e `MensagensTest` (3).
- Com o banco de teste: **56/56**. Somam-se `PersistenciaIntegracaoTest` (10), `OperacoesInterfaceIntegracaoTest` (6)
  e `CenariosProdutoIntegracaoTest` (15).
- Depois dos testes, o banco temporário ficou apenas com os dados de demonstração.

## Defeitos encontrados e corrigidos

| ID | Defeito | Causa | Correção | Retestes |
|---|---|---|---|---|
| D1 | Data inexistente ("31/02/2099 10:00") aceita como 28/02/2099 ao criar missão por texto | `BaseController.FORMATO_DATA_HORA` usava `yyyy` com o resolvedor padrão (SMART), que ajusta o dia | Padrão `dd/MM/uuuu HH:mm` com `ResolverStyle.STRICT`; o formato aceito e o exibido continuam iguais | C04, F4, suítes completas |
| D2 | Após uma queda da conexão (servidor reiniciado, rede, tempo ocioso), toda operação falhava até reiniciar o programa | `Conexao.getConexao()` só reabria se `isClosed()`; a conexão quebrada continuava "aberta" | Fora de transação, testa `isValid(2)` e reabre se a conexão não responde; dentro de transação não troca a conexão (a falha leva ao rollback) | C13, C14, F8, F9, suítes completas |
| D3 | Erros inesperados podiam mostrar texto interno ao usuário ("Erro inesperado …: <mensagem da exceção>") | `BaseController` embute `e.getMessage()` em exceções não previstas | Na interface, `Mensagens.de` mostra mensagem genérica e registra o detalhe no console; `BaseController` (código do grupo) não foi alterado | `MensagensTest` |

## Revisão técnica

| Item | Resultado |
|---|---|
| Datas como texto | Nenhuma. `data_limite`, `data_conclusao` e `data_hora_inicio` são `DATETIME`, gravadas com `setObject(LocalDateTime)` e lidas com `getObject(…, LocalDateTime.class)`. As colunas `VARCHAR` são só nome, professor, título e evidência. |
| Singleton | `Conexao.getInstancia()` (sincronizado, construtor privado) com uma única `Connection` compartilhada. |
| DAO/Repository | Interfaces em `controller.repositorio`, implementações JDBC em `dao`. Controllers dependem só das interfaces; a interface gráfica só dos controllers (`ContextoApp`). Nenhum SQL fora de `dao`. |
| Recursos JDBC | Todos os `PreparedStatement`/`ResultSet` em try-with-resources. A conexão compartilhada só é fechada por `fecharConexao()` ao sair. SQL sempre parametrizado, inclusive no filtro dinâmico (fragmentos fixos). |
| Exceções | `SQLException` → `PersistenciaException` com mensagem amigável por código (1451, 1452, 1406, 3819/4025, SQLState 08). Regras → `RegraNegocioException`. A tela nunca mostra stack trace, URL ou credencial. |
| Integridade referencial | Todas as FKs com `ON DELETE RESTRICT`. CHECKs de energia, XP, dificuldade, duração, período e coerência status/conclusão/recompensa. |
| Transações | Conclusão + recompensa e sessão + XP rodam em `TransacaoJDBC` (commit único ou rollback), comprovado em C08 e C10. |
| Credenciais no Git | Nenhuma no histórico. `config/database.properties`, `.idea/`, `*.iml`, `build/`, `dist/` e `out/` estão no `.gitignore`. O modelo `config/database.properties.example` tem senha vazia. |

## Não realizado nesta etapa

| Item | Motivo |
|---|---|
| Executar os testes pela interface do IntelliJ IDEA | O agente não opera a IDE. Os testes foram executados com o mesmo JUnit 4.12 e classpath do `.iml`. A equipe deve confirmar com *clique direito em `test` → Run 'All Tests'* (README, seção 5). |
| Testes no MySQL 8 do dia a dia (porta 3306) | Proibido gravar dados de teste no banco real. Usado MySQL 9.6 temporário. |
| Reexecução em MariaDB (XAMPP) | Nenhum SQL mudou desde a validação anterior em MariaDB 10.4 (25/25). Os cenários novos não foram rodados lá. |
| "Abrir evidência" (abre arquivo ou navegador do sistema) | Depende de aplicativos externos; não automatizado. |
| "Encerrar" sessão de foco antes do fim (registrar/descartar) pela interface | Não automatizado. A contagem está coberta por `CronometroPomodoroTest` e o registro de minutos parciais por C09. |
| Editar missão, editar/excluir perfil pela interface | Cobertos pelos controllers (C03, C15), não pelo roteiro da interface. |
| Leitor de tela / acessibilidade assistiva | Não testado; só rótulos acessíveis e navegação por teclado foram implementados. |

## Divergências e limitações registradas (não alteradas)

- **"Bônus de XP" do foco:** a regra documentada e implementada é 1 XP por minuto registrado. Não existe outro
  bônus; nada foi acrescentado.
- **Posse dos registros:** os controllers não conferem se a missão ou disciplina informada pertence ao usuário
  (por exemplo, `concluirTarefaComRecompensa(usuarioId, tarefaId)`). A interface só oferece os registros do
  próprio estudante, então o problema não aparece no uso normal. Não há requisito documentado; fica para decisão
  do grupo. `[CONFIRMAR COM O GRUPO]`
- **Status "Atrasada":** é recalculado ao abrir Painel, Missões e Modo Foco, não em tempo real numa tela que já
  está aberta.
- **Custo da verificação de conexão (D2):** um *ping* (`isValid`) por operação fora de transação. É desprezível
  para uma aplicação desktop de um usuário.
