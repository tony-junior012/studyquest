# Roteiro do Vídeo 2 — Apresentação técnica do StudyQuest (IntelliJ IDEA)

Roteiro para a equipe gravar em reunião online, com o projeto aberto no IntelliJ IDEA. Quem grava, edita e entrega o
vídeo é a equipe; este arquivo organiza a sequência, as telas e as falas.

**Duração:** o professor não informou duração. As estimativas por bloco são só referência de ensaio.
`[CONFIRMAR COM O PROFESSOR]` limite de tempo e formato de envio.

Todas as referências `Arquivo.java:linha` foram conferidas na árvore de trabalho. **Se alguém alterar o código antes
da gravação, as linhas podem deslocar-se**: reconfirmem os breakpoints no ensaio (seção 6.2).

| Marca | Significado |
|---|---|
| **Fala** | Texto sugerido, em linguagem natural. Adaptem, mantendo os fatos. |
| **Tela** | O que o operador faz no IntelliJ, em ordem. |
| `[CONFERIR NO ENSAIO]` | Comportamento que depende da versão do IntelliJ/driver/SO e que deve ser confirmado antes de gravar. |
| `[CONFIRMAR COM O GRUPO]` | Informação que o repositório não permite afirmar. |

---

## 1. Divisão da apresentação

### 1.1 Divisão do desenvolvimento: só o que está confirmado

O que o repositório **comprova**:

- `DOCUMENTACAO.md`, seção 7 (fase de modelagem): Ana Carolina = `Tarefa`; Miguel = `MotorGamificacao`; Nicolli =
  `Usuario` (e a justificativa de `SessaoFoco`); Tony = `Disciplina`, `SessaoFoco`, `Validacao` e a integração no `Main`.
  Revisão cruzada: Ana → Miguel → Nicolli → Tony → Ana.
- Autoria nos arquivos: `@author Nicolli` nos controllers e nas interfaces de `controller/repositorio`;
  `@author Ana Carolina LK` em `StudyQuestTest`.
- Histórico do Git: Miguel (c67d145, "Funcionalidades de dominio"); Nicolli (11961c7, "Controller/ Regras de aplicacao
  (MVC)"); Ana Carolina (156f4e3, "Infraestrutura e ajustes finos": `util/Conexao` e testes); os demais commits
  (persistência, SQL, interface gráfica, testes de integração, documentação) estão no nome de Tony Júnior.

O que o repositório **não** comprova: quem escreveu cada linha da persistência, da interface e dos testes, ou se houve
trabalho em dupla. Autoria de commit não é o mesmo que autoria de ideia. `[CONFIRMAR COM O GRUPO]` a descrição final
das contribuições antes de falar. **Na fala, usem apenas o que cada pessoa confirmar sobre si.**

### 1.2 Divisão da fala por assunto — **sugestão**

Distribuição para equilibrar o tempo, **não** é registro de quem desenvolveu.

| Apresentador (sugestão) | Blocos | ≈ min |
|---|---|---|
| Ana Carolina | T1 Visão geral e MVC, T9 Testes | ≈ 8 |
| Miguel | T2 Model e regras de gamificação | ≈ 5 |
| Nicolli | T3 Controllers, repositórios e exceções, T10 Divisão de responsabilidades | ≈ 8 |
| Tony | T0 Abertura, T4 DAO/JDBC/SQL/Singleton, T5 View e threads, T6 Bibliotecas, T7–T8 Debug, T11 Encerramento | ≈ 22 |

Observação: o debug (T7–T8) é longo. Sugere-se **uma pessoa opera o IntelliJ**, e a **fala passa de membro em membro
por camada** (tabela 7.4), para todos participarem sem trocar de máquina.

---

## 2. Checklist de preparação

### 2.1 Reunião, áudio e tela
- [ ] Operador e ordem de fala definidos; microfones testados; todos no mudo exceto quem fala.
- [ ] Compartilhar a **tela inteira**, não só uma janela: a aplicação Swing e o IntelliJ são janelas diferentes e o
      operador alternará entre elas.
- [ ] Resolução 1920 × 1080 (ou 1366 × 768 com fonte maior).
- [ ] No IntelliJ: *Settings → Editor → Font* para 16–18 pt (código legível no vídeo); tema claro ou escuro, mas
      contraste alto; ocultar painéis desnecessários (*View → Appearance → Distraction Free Mode* é opcional).
- [ ] Notificações do sistema e do IntelliJ desligadas; mensageiros fechados; sem abas pessoais.
- [ ] Gravação iniciada e **testada** (30 s: imagem, áudio, legibilidade).

### 2.2 Credenciais e privacidade (obrigatório)
- [ ] **Nunca** abrir `config/database.properties` na gravação. Na árvore do projeto, **fechar a pasta `config/`** ou
      deixar visível só `database.properties.example` (senha vazia). `[CONFERIR NO ENSAIO]` que o arquivo real não
      está em nenhuma aba aberta do editor (*File → Recent Files* não deve listá-lo).
- [ ] **Não expandir** objetos `Connection`/`ConnectionImpl` na janela *Variables* do debugger: internamente podem
      conter dados da conexão. Use *Evaluate* só para as expressões listadas neste roteiro.
- [ ] Ao mostrar a configuração, dizer: "a senha vive em um arquivo local, ignorado pelo Git; no repositório fica só o
      modelo".
- [ ] Cliente MySQL aberto (para o debug) com a sessão já autenticada **antes** da gravação, sem senha na tela e sem
      histórico visível.

### 2.3 Projeto e banco
- [ ] Projeto aberto no IntelliJ (módulo `studyquest`, JDK instalado), compilando sem erros.
- [ ] Biblioteca do driver configurada: `lib/mysql-connector-j-26.10.0.jar` (README, seção 3).
- [ ] Configuração de execução: **Main class** `studyquest.view.Aplicacao`, **Working directory** = pasta `studyquest`,
      para o programa achar `config/database.properties`.
- [ ] Banco `studyquest` no MySQL/MariaDB em execução, criado com `sql/01_create_tables.sql`.
- [ ] **Perfil de debug**, criado antes da gravação (pode ser pela própria interface):
  - Perfil `Aluno Debug` (nível 1, 0 XP, Energia 100).
  - Disciplina `Programação Orientada a Objetos` (60 h, período 2).
  - **Missão A** `Modelar entidades do trabalho`: Estudo, dificuldade **5**, prazo **futuro** → conclusão no prazo
    vale **100 XP** e leva o perfil ao **nível 2** (limite do nível 1 = 100 XP).
  - **Missão B (reserva)** `Revisar diagrama de classes`: dificuldade 3, prazo futuro.
  - **Missão C (opcional, atrasada)** `Resumo de limites`: dificuldade 2, prazo no passado, para um segundo debug.
- [ ] Executar o debug **uma vez no ensaio com outro perfil**: concluir missão é irreversível.
- [ ] Anotar o `id` da Missão A e o `id` do perfil `Aluno Debug` (aparecem nas consultas SQL; use o cliente MySQL para
      descobrir: `SELECT id, nome FROM usuario;` e `SELECT id, titulo FROM tarefa;`).

### 2.4 Atalhos do IntelliJ (variam por sistema/keymap `[CONFERIR NO ENSAIO]`)
| Ação | Windows/Linux | macOS |
|---|---|---|
| Alternar breakpoint | Ctrl+F8 | ⌘F8 |
| Step Over | F8 | F8 |
| Step Into | F7 | F7 |
| Smart Step Into | Shift+F7 | ⇧F7 |
| Step Out | Shift+F8 | ⇧F8 |
| Resume | F9 | ⌥⌘R |
| Evaluate Expression | Alt+F8 | ⌥F8 |

Vale conferir em *Settings → Keymap* e, se o teclado do notebook exigir Fn, usar os botões da janela *Debug*.

### 2.5 Plano de recuperação
- Se um breakpoint não parar: conferir se está **habilitado** (não silenciado; botão *Mute Breakpoints* da janela
  Debug) e se foi colocado numa linha com código executável (círculo vermelho sólido, não cinza/com ✗).
- Se o debug se perder: *Stop*, recarregar o perfil `Aluno Debug` e usar a **Missão B** (reserva); ajustar a conta de XP
  (dificuldade 3 = 60 XP, **não sobe de nível**). Para o level-up repetir com outra missão dificuldade 5.
- Se a gravação falhar no meio do debug: não tentar "retomar a pausa"; regravar o bloco T7 inteiro com missão reserva.

---

## 3. Visão geral da sequência

| Bloco | Tema | Apresentador (sug.) | ≈ min |
|---|---|---|---|
| T0 | Abertura e escopo do vídeo | Tony | 1 |
| T1 | Visão geral: estrutura do projeto e MVC | Ana Carolina | 4 |
| T2 | Model: domínio e regras | Miguel | 5 |
| T3 | Controllers, repositórios (interfaces) e exceções | Nicolli | 5 |
| T4 | DAO, JDBC, SQL, Singleton e datas | Tony | 5 |
| T5 | View e threads | Tony | 3 |
| T6 | Bibliotecas e justificativas | Tony | 2 |
| T7 | **Debug completo**: Concluir missão | todos, por camada | 12–15 |
| T8 | (Opcional) Debug do caminho de exceção | Tony | 3 |
| T9 | Testes | Ana Carolina | 4 |
| T10 | Divisão de responsabilidades | Nicolli | 2 |
| T11 | Encerramento | Tony | 1 |

---

## 4. Roteiro dos blocos T0–T6

### T0 — Abertura (≈ 1 min) — Tony (sugestão)

**Tela:** IntelliJ com a árvore do projeto fechada na raiz `studyquest`.

**Fala**
> "Neste segundo vídeo mostramos o StudyQuest por dentro, no IntelliJ: a arquitetura MVC, as classes e suas
> responsabilidades, o caminho de uma operação da tela até o banco de dados e de volta, as decisões técnicas, os testes
> e um debug completo de uma operação real."

**Passagem:** "Passo a palavra para Ana Carolina, que apresenta a estrutura do projeto e o MVC."

---

### T1 — Visão geral e MVC (≈ 4 min) — Ana Carolina (sugestão)

**Tela**
1. Expandir `src/` e mostrar os pacotes em ordem: `studyquest.model`, `studyquest.controller`,
   `studyquest.controller.repositorio`, `studyquest.dao`, `studyquest.view` (e `view.componentes`),
   `studyquest.util`, `studyquest.application`.
2. Abrir `docs/ARQUITETURA.md` (renderizado) e mostrar o diagrama de camadas.

**Fala**
> "O projeto segue MVC. O **Model**, em `studyquest.model`, guarda as entidades e as regras de negócio: `Usuario`,
> `Disciplina`, `Tarefa`, `SessaoFoco` e o `MotorGamificacao`, sem nenhuma dependência de Swing ou JDBC."
>
> "O **Controller**, em `studyquest.controller`, são os casos de uso. Eles orquestram o model e falam com o banco **só**
> por **interfaces** que estão em `controller.repositorio`, como `TarefaRepositorio`."
>
> "A persistência fica em `studyquest.dao`: classes como `TarefaDAO` e `UsuarioDAO` que implementam essas interfaces
> usando **JDBC**. O controller não sabe que existe MySQL."
>
> "A **View**, em `studyquest.view`, é a interface Swing. Ela só chama controllers, nunca o DAO diretamente."
> "`studyquest.util` tem a conexão e as exceções."
>
> "A montagem de tudo acontece em um único ponto, a classe `ContextoApp`: ela cria os DAOs, injeta nos controllers e
> entrega para a interface. O ponto de entrada gráfico é `studyquest.view.Aplicacao`; o `Main` do pacote `application`
> é uma demonstração por console."

3. Mostrar rapidamente `ContextoApp.java` (o construtor/atributos que criam `TarefaDAO`, `UsuarioDAO`,
   `TransacaoJDBC`, controllers) `[CONFERIR NO ENSAIO]` os nomes dos campos antes de ler em voz alta.

**Fala (decisão de projeto)**
> "Não usamos herança nem polimorfismo no domínio: as entidades são classes independentes. A herança aparece só onde
> faz sentido técnico, nas exceções e no `BaseController`."

**Passagem:** "O Miguel mostra o modelo e as regras."

---

### T2 — Model e regras de gamificação (≈ 5 min) — Miguel (sugestão)

**Tela:** abrir, nesta ordem, só trechos curtos.
1. `model/Tarefa.java`: método `concluir` (linhas ~193–200) e a validação `validarDisciplinaDaCategoria` (~244).
2. `model/Validacao.java`: métodos de validação reutilizados pelas entidades.
3. `model/MotorGamificacao.java`: `calcularXpTarefa` (42), `aplicarConclusaoTarefa` (68), `aplicarEnergiaTarefa` (117).
4. `model/Usuario.java`: `ganharXp` (64), `atualizarNivel` (95) e `calcularLimiteXp` (109).

**Fala**
> "O domínio protege as próprias regras. Uma `Tarefa` de Estudo exige disciplina; o `concluir` registra a data e muda o
> status para Concluída. As validações ficam nas entidades e na classe `Validacao`, de modo que nenhum dado inválido
> chega ao banco, mesmo que a tela falhe."
>
> "O `MotorGamificacao` concentra as regras do jogo: o XP de uma missão é a dificuldade vezes 20, pela metade se
> entregue com atraso; Energia sobe 5 no prazo, cai 15 com atraso, e Lazer recupera 10 sem dar XP. O foco rende 1 XP por
> minuto. O nível sobe em 100, 300 e 600 de XP, pela fórmula de `calcularLimiteXp`."
>
> "O motor é uma classe de métodos estáticos, sem estado, o que a torna fácil de testar."
>

**Passagem:** "A Nicolli explica a camada de aplicação."

---

### T3 — Controllers, repositórios e exceções (≈ 5 min) — Nicolli (sugestão)

**Tela**
1. `controller/repositorio/TarefaRepositorio.java` (interface). Mostrar a assinatura de `buscarPorId`, `atualizar`, `filtrar`.
2. `controller/BaseController.java`: método `executar` (a partir da linha ~36) e os `catch`.
3. `controller/GamificacaoController.java`: `concluirTarefaComRecompensa` (85–95).
4. `util/StudyQuestException.java`, `dao/PersistenciaException.java`, `controller/RegraNegocioException.java`, `controller/RecursoNaoEncontradoException.java`.
5. `view/Mensagens.java`: método `de(Throwable)` (35).

**Fala**
> "As interfaces de repositório são o contrato entre a lógica e a persistência. É o que permite testar os controllers
> com repositórios em memória e trocar a implementação sem tocar na regra."
>
> "O `BaseController.executar` é um ponto único de tratamento de erros. Se a operação lança `RegraNegocioException`,
> uma regra violada, ou `StudyQuestException`, falha de persistência, a exceção segue adiante com a mensagem original.
> Se vier `IllegalArgumentException` ou `IllegalStateException` do domínio, é convertida em `RegraNegocioException`. Qualquer
> outro erro vira 'Erro inesperado ao processar a operação'. Nunca vaza um stack trace para o usuário."
>
> "Na ponta, `Mensagens.de` transforma a exceção em texto para a tela; se não for um erro esperado, mostra uma mensagem
> genérica e registra o detalhe no log de erro."
>
> "As validações acontecem em camadas: a tela valida campos, o controller converte e valida tipos e datas, o domínio
> valida as regras e o banco tem restrições `CHECK` e chaves estrangeiras como última defesa."

**Passagem:** "O Tony mostra a camada de dados."

---

### T4 — DAO, JDBC, SQL, Singleton e datas (≈ 5 min) — Tony (sugestão)

**Tela**
1. `util/Conexao.java`: `getInstancia()`, construtor privado, `getConexao()` (reconexão com `isValid`). **Mostrar só o
   código; não abrir o arquivo de configuração.**
2. `dao/TransacaoJDBC.java`: método `executar` (17–47) e `desfazer` (55).
3. `dao/TarefaDAO.java`: constante `SQL_ATUALIZAR`, `atualizar` (75), `buscarPorId` (88), `consultar` (200), `mapear` (221).
4. `sql/01_create_tables.sql`: tabela `tarefa` com `CHECK` e `FOREIGN KEY ... ON DELETE RESTRICT`.
5. `config/database.properties.example` (somente o modelo).

**Fala**
> "`Conexao` é um **Singleton**: construtor privado, uma única instância pelo `getInstancia`, sincronizada, e uma única
> `Connection` compartilhada. Antes de entregar a conexão, ele confere se ela ainda é válida e reconecta se necessário."
>
> "A configuração tem prioridade: propriedades da JVM, depois variáveis de ambiente, depois o arquivo local de
> configuração, e por fim valores padrão. A senha **não está no código nem no repositório**: o arquivo real é ignorado
> pelo Git e o que versionamos é só o modelo `.example`."
>
> "Os DAOs usam `PreparedStatement` com parâmetros `?`, o que evita injeção de SQL. O `mapear` converte a linha do
> banco em objeto de domínio, chamando o método `restaurar`, que reconstrói a entidade sem repetir validações de criação."
>
> "As **datas** são `DATETIME` no banco e `LocalDateTime` no Java, lidas e gravadas com `setObject` e `getObject`. O
> histórico de foco usa `LocalDate`. Nada de datas guardadas como texto."
>
> "As **transações** são do `TransacaoJDBC`: desliga o auto-commit, executa a operação, faz `commit`; se algo falhar,
> `rollback`. Se já existe uma transação aberta, a operação **participa** dela em vez de abrir outra. Isso garante que
> uma recompensa de XP e a atualização da missão sejam atômicas."
>
> "No banco, `CHECK` e chaves estrangeiras `ON DELETE RESTRICT` protegem a integridade: por isso o sistema não deixa
> excluir disciplina com missões."

---

### T5 — View e threads (≈ 3 min) — Tony (sugestão)

**Tela**
1. `view/ContextoApp.java`: método `executar` (a partir da linha ~64): `banco.submit`, `SwingUtilities.invokeLater`.
2. `view/PainelTarefas.java`: `concluirSelecionada` (330).
3. `view/componentes/` (lista de componentes próprios: `Botao`, `BarraProgresso`, `Aviso`, seletor de data...).

**Fala**
> "A interface nunca fala com o banco na thread de desenho. O `ContextoApp.executar` roda a consulta em uma **thread
> única dedicada**, chamada `studyquest-banco`, e devolve o resultado à thread da interface com `invokeLater`. Assim a
> janela não congela, e como há só uma thread de banco, a conexão compartilhada do Singleton não é usada em paralelo."
>
> "Os componentes visuais, como o calendário e as barras, são nossos, feitos em Swing."

---

### T6 — Bibliotecas e justificativas (≈ 2 min) — Tony (sugestão)

**Tela:** `docs/ARQUITETURA.md`, tabela de bibliotecas; depois a pasta `lib/` (só o JAR do driver).

**Fala**
> "Dependências externas, só duas. O **MySQL Connector/J 26.10.0**, o driver JDBC para conversar com o MySQL. E o
> **JUnit 4.12 com Hamcrest 1.3**, apenas para testes, que ficam fora do repositório, porque usamos o que o IntelliJ
> fornece. Todo o resto é do próprio JDK: Swing e AWT para a interface, JDBC, `java.time` para datas, `java.util.concurrent`
> para a thread de banco e `java.util.prefs` para a preferência de animações."
>
> "A escolha de Swing com JDBC puro, sem frameworks, mantém o foco nos conceitos da disciplina: orientação a objetos,
> MVC, DAO, Singleton e tratamento de exceções."

---

## 5. Preparação específica do debug

### 5.1 Configurações
1. Ter a configuração de execução `Aplicacao` (seção 2.3). Iniciar em modo **Debug** (ícone de inseto), **sem**
   breakpoints ativos: clicar em *Mute Breakpoints* na janela Debug, ou criar os breakpoints só depois que a aplicação
   subir.
2. Abrir a tela de entrada, escolher `Aluno Debug` → ir em **Missões** → selecionar a **Missão A**.
3. Deixar o cliente MySQL aberto com duas consultas prontas (substituir `<id>` pelos valores anotados):
   ```sql
   SELECT id, titulo, status, data_conclusao, recompensa_aplicada FROM tarefa WHERE id = <id>;
   SELECT id, nome, xp_total, energia FROM usuario WHERE id = <id>;
   ```
   **Só executar `SELECT`** nesta sessão. Não rodar `UPDATE` nem `DELETE` com a transação pausada: causaria espera
   por bloqueio.
4. Estado "antes" a mostrar no cliente: Missão A com status `PENDENTE`, `data_conclusao` NULL,
   `recompensa_aplicada` 0; usuário com `xp_total` 0 e `energia` 100.

### 5.2 Opções de breakpoint
- Em linhas com expressão lambda o IntelliJ pergunta *Line* ou *Lambda*: escolher **Line**.
- Para os breakpoints que disparam na thread `studyquest-banco`, usar **Suspend: Thread** (clique direito no
  breakpoint → *Suspend → Thread*), para a janela do aplicativo continuar respondendo `[CONFERIR NO ENSAIO]`.
- Breakpoints de `ContextoApp` e `BaseController` disparam em **toda** operação (listar, filtrar, abrir tela). Por isso:
  navegar com os breakpoints **silenciados**, e só **reativar (unmute)** antes de clicar em **Concluir missão**. Depois
  do fluxo, silenciar de novo e dar *Resume*.
- Para não perder tempo, dá para trabalhar com uma **versão enxuta (≈ 9 breakpoints)** marcada na tabela 7.2.
  Os demais são opcionais.

---

## 6. Dados e confirmações para o debug

### 6.1 Cálculo esperado (Missão A, dificuldade 5, no prazo, perfil novo)

| Item | Antes | Depois |
|---|---|---|
| Status da missão | PENDENTE | CONCLUIDA |
| `recompensa_aplicada` | 0 | 1 |
| XP total | 0 | 100 (5 × 20) |
| Nível | 1 (limite 100) | 2 (próximo limite 300) |
| Energia | 100 | 100 (+5, limitada ao teto de 100) → variação de energia **0** |
| Aviso na tela | — | "Missão concluída: +100 XP (Energia atual: 100). Você subiu para o nível 2!" (a variação de Energia é omitida quando é 0) |
| Celebração | — | Painel "Nível 2!" com confete |

### 6.2 Ensaio dos breakpoints (obrigatório antes de gravar)
- [ ] Cada linha da tabela 7.2 existe e mostra código executável.
- [ ] Rodou o fluxo inteiro uma vez em outro perfil e anotou os valores reais das variáveis.
- [ ] `ps.toString()` no *Evaluate* mostra o SQL com valores `[CONFERIR NO ENSAIO]` (depende do driver). Se não mostrar,
      usar a constante `SQL_ATUALIZAR` e comentar os parâmetros.
- [ ] Confirmou que a consulta "depois do commit" mostra os novos valores.

---

## 7. T7 — Debug completo: "Concluir missão" (≈ 12–15 min) — por camada

### 7.1 Por que este fluxo
> "Escolhemos concluir uma missão porque ela atravessa **todas** as camadas: o clique na tela, a troca de thread, o
> controller, a transação, o DAO com SQL, as regras do domínio e a volta para a interface com a animação."

### 7.2 Breakpoints, na ordem de execução

> **Enxuta** = parar nestes se o tempo apertar. Os outros são opcionais.

| # | Local | Enxuta | O que observar (Variables) | Fala resumida |
|---|---|---|---|---|
| 1 | `PainelTarefas.java:331` (`final Tarefa t = selecionada();`) | ✔ | `t`: `id`, `titulo`, `status` PENDENTE, `dificuldade` 5; thread `AWT-EventQueue-0` | "Clique tratado na thread da interface." |
| 2 | `PainelTarefas.java:342` (`final int usuarioId = ...`) |  | `agora`; confirmação já aceita | "Depois da confirmação, vai ao controller." |
| 3 | `ContextoApp.java:66` (`T resultado = operacao.get();`) | ✔ | Frame **Threads**: agora `studyquest-banco` | "Primeira troca de thread." |
| 4 | `BaseController.java:28` (`return acao.get();`) |  | `acao` | "Ponto único de tratamento de erros." |
| 5 | `TransacaoJDBC.java:25` (`conexao.setAutoCommit(false);`) | ✔ | `iniciouAqui` = true; **não expandir `conexao`** | "Abre a transação." |
| 6 | `GamificacaoController.java:87` (`Tarefa tarefa = tarefaRepositorio.buscarPorId(tarefaId);`) |  | `tarefaRepositorio` é `TarefaDAO` (`getClass()`) | "O controller conhece só a interface." |
| 7 | `TarefaDAO.java:90` (`return encontradas.isEmpty() ? null : ...`) |  | `encontradas`: 1 `Tarefa` com status PENDENTE | "Linha do banco virou objeto." |
| 8 | `GamificacaoController.java:91` (`tarefa.concluir(dataConclusao);`) | ✔ | Antes: `status` PENDENTE; depois (Step Over): CONCLUIDA e `dataConclusao` preenchida | "Regra do domínio muda o objeto." |
| 9 | `TarefaDAO.java:79` (`if (ps.executeUpdate() == 0) {`) | ✔ | `ps` (via Evaluate: `ps.toString()`); **no cliente MySQL a missão ainda aparece PENDENTE** | "1º UPDATE. Ainda não confirmado." |
| 10 | `GamificacaoController.java:93` (`return aplicarRecompensaTarefa(...)`) |  | **Step Into** | "Chama a recompensa, dentro da mesma transação." |
| 11 | `TransacaoJDBC.java:31` (`return operacao.get();`) |  | `iniciouAqui` = false | "Participa da transação existente." |
| 12 | `GamificacaoController.java:63` (`int xpPrevisto = ...`) | ✔ | `usuario`: `xpTotal` 0, `energia` 100; `tarefa` já CONCLUIDA | "Recarrega o usuário e a tarefa." |
| 13 | `MotorGamificacao.java:49` (`int xpBase = ...`) |  | `xpBase` = 100 | "XP = dificuldade 5 × 20." |
| 14 | `MotorGamificacao.java:76` (`boolean subiuDeNivel = ...`) |  | `usuario.xpTotal` 0 | "Aplica o XP." |
| 15 | `Usuario.java:67` (`this.xpTotal += xp;`) | ✔ | `xp` = 100; depois do passo: `xpTotal` 100, `nivel` muda de 1 para 2, limite de 100 para 300 | "Nível sobe." |
| 16 | `MotorGamificacao.java:121` (`recuperarEnergia(...)`) |  | `energia` fica em 100 (teto) | "Energia limitada a 100." |
| 17 | `GamificacaoController.java:68` e `:69` |  | `usuarioRepositorio.atualizar(...)` e `tarefaRepositorio.atualizar(...)` | "Persiste usuário e missão." |
| 18 | `UsuarioDAO.java:53` (`exigirLinhaAfetada(ps.executeUpdate(), id);`) |  | Evaluate: `ps.toString()` | "UPDATE do usuário." |
| 19 | `TarefaDAO.java:79` (2ª parada) |  | `recompensa_aplicada` agora true | "2º UPDATE da missão." |
| 20 | `GamificacaoController.java:72` (`return new ResultadoRecompensa(`) | ✔ | Variáveis de apoio: `xpPrevisto` 100, variação de energia 0, nível 2 | "Monta o DTO que volta para a tela." |
| 21 | `TransacaoJDBC.java:35` (`conexao.commit();`) | ✔ | **Cliente MySQL:** consulta mostra ainda PENDENTE/0 XP; **Step Over**; consulta de novo: CONCLUIDA/100 XP | "Antes do commit, ninguém vê. Depois, tudo junto." |
| 22 | `ContextoApp.java:67` (`SwingUtilities.invokeLater(...)`) |  | `resultado` | "Volta para a thread da interface." |
| 23 | `PainelTarefas.java:345` (`janela.sucesso(...)`) | ✔ | Thread `AWT-EventQueue-0`; `r` (`ResultadoRecompensa`) | "Chega na tela." |

**Versão enxuta (marcada ✔):** passos 1, 3, 5, 8, 9, 12, 15, 20, 21 e 23 (10 breakpoints). Os demais ficam como
opção para quem quiser mais detalhe.

> Antes de gravar, **conferir cada linha** com o código atual (seção 6.2). Um `Step Over` mal posicionado desloca
> todos os números.

### 7.3 Execução, passo a passo

**Antes de começar**
1. Aplicação rodando em *Debug*, perfil `Aluno Debug`, tela **Missões**, Missão A selecionada, breakpoints
   **silenciados** (*Mute*). Mostrar o cliente MySQL com o estado "antes" (seção 5.1).
2. Fala: "Vamos acompanhar uma conclusão de missão do clique até o banco e de volta."
3. Colocar (ou reativar) os breakpoints da tabela; **desmutar**.

**Execução**
1. Clicar em **Concluir** → aparece o diálogo de confirmação (a recompensa estimada é calculada na tela: "+100 XP e
   Energia +5"); clicar em **Concluir missão**.
2. **BP 1/2 (View)** — mostrar a thread `AWT-EventQueue-0` na janela de threads e `t`.
3. *Resume* → **BP 3 (ContextoApp:66)** — mostrar que a thread agora é `studyquest-banco`. Explicar o `banco.submit`.
4. *Resume* → **BP 4 (BaseController:28)**, **BP 5 (TransacaoJDBC:25)** — explicar transação. **Step Over** em
   `setAutoCommit(false)`.
5. *Resume* → **BP 6/7 (controller → TarefaDAO)** — **Step Into** na `buscarPorId` mostra que a interface leva ao
   `TarefaDAO`.
6. **BP 8** — **Step Over** em `tarefa.concluir(...)`: status vira CONCLUIDA no objeto.
7. **BP 9** — no *Evaluate*, `ps.toString()`; **Step Over** no `executeUpdate()`. Voltar ao cliente MySQL e mostrar que
   o registro **ainda** está PENDENTE. Explicar o isolamento da transação (REPEATABLE READ): outra sessão só enxerga o
   que foi confirmado.
8. **BP 10 → 11** — **Step Into** e mostrar `iniciouAqui` = false: "a segunda chamada participa da transação".
9. **BP 12** — mostrar `usuario` (0 XP, Energia 100).
10. **BP 13 → 16** — XP 100, nível 1→2 em `Usuario.java:67`; Energia no teto.
11. **BP 17 → 19** — duas persistências (usuário e missão).
12. **BP 20** — `ResultadoRecompensa` com `xpGanho` 100, `variacaoEnergia` 0, `energiaAtual` 100, `nivelAtual` 2 e
    `subiuNivel` true (campos conferidos em `ResultadoRecompensa`).
13. **BP 21** — antes do `commit`, executar a consulta no cliente MySQL (continua PENDENTE/0 XP); **Step Over** no
    `commit`; consultar de novo: CONCLUIDA, `recompensa_aplicada` 1, `xp_total` 100.
14. **BP 22 → 23** — *Resume*: volta à thread da interface; mostrar `janela.sucesso(...)`.
15. *Resume* final: a janela exibe o aviso "Missão concluída: +100 XP (Energia atual: 100). Você subiu para o nível 2!", a animação de XP
    e o painel "Nível 2!" com confete (chamada em `JanelaPrincipal.java:208`, `celebrar`).
16. **Silenciar** os breakpoints e *Resume*, porque `ContextoApp` e `BaseController` disparam a cada operação seguinte.

### 7.4 Passagem de fala por camada (sugestão)

| Trecho | Apresentador (sug.) | Camada |
|---|---|---|
| BP 1–2 | Ana Carolina | View e confirmação |
| BP 3–5 | Nicolli | Thread, controller e transação |
| BP 6–11 | Tony | Repositório, DAO e SQL |
| BP 12–16 | Miguel | Domínio e regras de gamificação |
| BP 17–21 | Tony | Persistência, atomicidade e commit |
| BP 22–23 | Ana Carolina | Volta à interface |

O operador continua o mesmo; **avisar o nome antes de cada troca** e pausar 1–2 s.

### 7.5 Fala-modelo de fechamento do debug
> "Resumindo: o clique foi tratado na thread da interface; o `ContextoApp` passou a operação para a thread do banco; o
> controller abriu uma transação; o repositório, implementado pelo DAO, executou dois UPDATEs na missão e um no usuário
> com `PreparedStatement`; o motor de gamificação calculou XP e nível no domínio; o `commit` confirmou tudo de uma vez; e
> o resultado voltou à thread da interface, onde a animação foi exibida. Se qualquer passo falhasse, o `rollback` desfaria
> tudo."

---

## 8. T8 — (Opcional) Debug do caminho de exceção: excluir perfil com vínculos (≈ 3 min)

Seguro: a restrição `ON DELETE RESTRICT` impede a exclusão; nada é apagado.

**Preparação:** perfil `Aluno Debug` (tem disciplina e missões); breakpoints **desmutados** somente nestes:

| # | Local | Observar |
|---|---|---|
| 1 | `PainelPerfil.java:216` (`contexto.usuarios().excluirUsuario(id);`) | Pedido de exclusão. |
| 2 | `UsuarioController.java:89` (`usuarioRepositorio.excluir(usuarioId);`) | Controller delega ao repositório. |
| 3 | `UsuarioDAO.java:93` (`exigirLinhaAfetada(...)` no `excluir`) | O `DELETE` falha no banco com erro de chave estrangeira. `[CONFERIR NO ENSAIO]` se o breakpoint para exatamente antes/depois do `executeUpdate`. |
| 4 | `dao/PersistenciaException.java:42` (`if (erro.getErrorCode() == ERRO_REGISTRO_REFERENCIADO ...`) | Código 1451 vira mensagem amigável. |
| 5 | `Mensagens.java:38` | A mensagem da exceção é exibida. |

**Resultado na tela:** aviso vermelho **"Não é possível excluir este usuário: ele ainda possui disciplinas ou tarefas
cadastradas."** Conferir no cliente MySQL que o usuário e as missões continuam lá.

**Fala:** "O banco recusou a exclusão; a `PersistenciaException` traduziu o código de erro do MySQL numa mensagem de
negócio, e a tela mostrou o aviso. Sem stack trace para o usuário."

---

## 9. T9 — Testes (≈ 4 min) — Ana Carolina (sugestão)

**Tela**
1. Pasta `test/studyquest/` (subpastas `model`, `view` e `dao`).
2. Executar, no IntelliJ, as classes de teste **que não precisam de banco** (clique direito → *Run*): 30 testes.
3. Mostrar `CenariosProdutoIntegracaoTest.java:299` (teste de atomicidade) como código, **sem executá-lo**.

**Fala**
> "Há dois grupos de testes. Os **30 testes sem banco**, com JUnit 4, cobrem o domínio e as regras: `StudyQuestTest`
> (6), `RestauracaoPersistenciaTest` (9), `CronometroPomodoroTest` (7), `MensagensTest` (3) e `CamposDataTest` (5)."
>
> "Os **testes de integração** exercitam o banco real: `PersistenciaIntegracaoTest` (10), `OperacoesInterfaceIntegracaoTest`
> (6) e `CenariosProdutoIntegracaoTest` (16). Eles só rodam quando a variável `STUDYQUEST_TEST_DB_URL` aponta para um
> banco de **teste** descartável; sem ela, são ignorados via `Assume`. Com banco, são 62 testes no total."
>
> "Por segurança, os testes de integração nunca devem ser apontados para o banco de uso real."

**Atenção:** **não** executar os testes de integração durante a gravação, a menos que haja um banco de teste
separado e a variável configurada. `[CONFIRMAR COM O GRUPO]` se a equipe quer mostrar a execução completa em um banco de teste.

---

## 10. T10 — Divisão de responsabilidades (≈ 2 min) — Nicolli (sugestão)

Falar **somente** o que o grupo confirmar (seção 1.1). Modelo de fala, a ser ajustado:

> "Na fase de modelagem, as classes principais foram distribuídas assim, conforme o `DOCUMENTACAO.md`: [ler a tabela
> da seção 7 do documento]. Depois, a camada de controllers, a infraestrutura de conexão, a persistência, a interface e
> os testes de integração foram desenvolvidos [DESCRIÇÃO CONFIRMADA PELO GRUPO]."

`[CONFIRMAR COM O GRUPO]` cada contribuição pessoal antes da gravação. Não atribuir autoria por inferência de nome de
commit.

---

## 11. T11 — Encerramento (≈ 1 min) — Tony (sugestão)

> "Mostramos a arquitetura MVC, o caminho completo de uma operação até o MySQL e de volta, o Singleton, os DAOs, o
> tratamento de exceções, as validações em camadas, as bibliotecas e os testes. Obrigado!"

Esperar 2–3 s de silêncio antes de encerrar a gravação.

---

## 12. Contingência (resumo)

| Situação | Ação |
|---|---|
| Breakpoint não para | Conferir *Mute*, linha executável, versão do código. Se persistir, usar o próximo breakpoint. |
| Aplicação não sobe no Debug | Conferir configuração (Working directory = pasta `studyquest`), driver e MySQL ligado. Não abrir o arquivo de credenciais. |
| Banco inacessível durante o debug | Parar, reiniciar o MySQL, *Stop/Run* de novo. Regravar T7 do início. |
| Missão A foi concluída antes do debug | Usar outra missão de dificuldade 5 (criar na interface) ou aceitar o cálculo com a Missão B (60 XP, sem level-up) e ajustar a fala. |
| Consulta SQL do cliente trava | Há bloqueio por transação pausada; não rodar `UPDATE`/`DELETE`. `SELECT` simples não deveria travar; se travar, fechar a sessão e usá-la apenas após o commit. |
| Variável com credenciais exposta | Fechar a janela *Variables*, pausar a gravação e **cortar** o trecho. Nunca expandir `Connection`. |

---

## 13. Checklist final de cobertura (Vídeo 2)

- [ ] Projeto aberto no IntelliJ; estrutura de pacotes mostrada (T1).
- [ ] MVC explicado, com a regra de dependência View → Controller → interface de repositório ← DAO (T1, T3).
- [ ] Classes e responsabilidades do model (T2), controllers (T3), DAOs/JDBC (T4), view (T5).
- [ ] Fluxo UI → regra de negócio → DAO/JDBC/MySQL → UI demonstrado ao vivo (T7).
- [ ] **Singleton** (`Conexao`) explicado e mostrado em código (T4).
- [ ] **Interfaces e DAO/Repository** (T3, T4, debug BP 6).
- [ ] **Tratamento de exceções** (T3, T8).
- [ ] **Validações** em camadas (T3, validação de campos no Vídeo 1).
- [ ] **Datas** com tipos adequados (T4).
- [ ] **Transações** e atomicidade (T4, T7 BP 5/11/21).
- [ ] **Threads** da interface e do banco (T5, T7 BP 3/22).
- [ ] **Bibliotecas** e justificativas (T6).
- [ ] **Testes** unitários e de integração e a regra de só usar banco de teste (T9).
- [ ] **Debug completo**: breakpoints, ordem, variáveis, consulta ao banco antes/depois do commit, retorno à tela (T7).
- [ ] Divisão de responsabilidades apenas com fatos confirmados; sugestão identificada como sugestão (T10).
- [ ] Nenhuma senha, `config/database.properties` ou objeto `Connection` exposto.
- [ ] Todos os integrantes falaram; trocas anunciadas.
- [ ] `[CONFIRMAR COM O PROFESSOR]` duração, formato e entrega.
