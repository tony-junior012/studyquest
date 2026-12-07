# StudyQuest — Plataforma Gamificada de Gestão de Produtividade Acadêmica

Equipe Void Labs — POO, UTFPR Santa Helena (2º semestre/2026). Prof. Giuvane Conti.

Aplicação desktop (Java + Swing + MySQL) de gestão da produtividade acadêmica para estudantes universitários.
O estudante organiza disciplinas e missões com prazo e registra evidências como caminho ou URL. Também faz sessões
de foco (Pomodoro) e acompanha o progresso em **XP**, **nível** e **Energia**.

## Funcionalidades implementadas

- **Perfis:** criar, escolher, renomear e excluir (só sem dados). Não há login nem senha.
- **Disciplinas:** CRUD completo. Disciplina com missões não pode ser excluída.
- **Missões:**
  - CRUD com prazo em data e hora, dificuldade de 1 a 5 e categoria Estudo ou Lazer;
  - filtros por disciplina e status;
  - status Pendente ou Atrasada recalculado pelo prazo.
- **Evidência:** opcional, guardada só como caminho de arquivo ou URL; pode ser aberta, trocada e removida.
- **Conclusão com recompensa:** XP, Energia e nível gravados em uma única transação. A recompensa não se repete.
- **Modo Foco:** Pomodoro de 1 a 240 minutos, com pausa e retomada. Gera 1 XP por minuto. O histórico pode ser
  filtrado por datas.
- **Painel:** nível, XP, Energia, foco da semana, contadores por status e próximas entregas clicáveis.
- **Preferência "Reduzir animações".**

Não implementado:

- notificações ou alertas de vencimento;
- tela de relatórios;
- autenticação;
- cópia ou envio de arquivos de evidência.

Arquitetura, diagramas de classes e de casos de uso e a lista de bibliotecas estão em
[`docs/ARQUITETURA.md`](docs/ARQUITETURA.md). O documento de análise preenchido fica fora do repositório, na
pasta de entrega da equipe: `Documento_Analise_Projeto_Final_StudyQuest.docx`.

## Arquitetura

| Pacote | Responsabilidade |
|---|---|
| `studyquest.model` | Domínio e regras (XP, Energia, status, validações). |
| `studyquest.controller` | Coordena os casos de uso; converte entradas e exceções. |
| `studyquest.controller.repositorio` | Contratos (interfaces) de persistência e de transação. |
| `studyquest.dao` | Implementações JDBC dos contratos (`UsuarioDAO`, `DisciplinaDAO`, `TarefaDAO`, `SessaoFocoDAO`, `TransacaoJDBC`). |
| `studyquest.util` | `Conexao` (Singleton) e exceções de infraestrutura. |
| `studyquest.view` | Interface gráfica em **Swing** (telas, diálogos, tema e marca). Usa só os controllers. |
| `studyquest.view.componentes` | Componentes visuais reutilizáveis (botão, campos, avisos, tabelas, estados vazios). |

Os DAOs só convertem objetos ↔ linhas; nenhuma regra de XP/Energia/status fica no SQL.

## Requisitos

- JDK 8 ou superior (testado com JDK 8).
- MySQL 8.0.16 ou superior **ou** MariaDB 10.2 ou superior (XAMPP). Testado com MySQL 9.6 e MariaDB 10.4.32.
  Versões mais antigas aceitam o script, mas não aplicam os `CHECK`.
- Driver JDBC já incluído: `lib/mysql-connector-j-26.10.0.jar`. É a única biblioteca externa usada na execução.
- JUnit 4 + hamcrest-core 1.3, só para os testes (validados com JUnit 4.12). Não ficam no repositório.

O papel de cada biblioteca está em [`docs/ARQUITETURA.md`](docs/ARQUITETURA.md#bibliotecas-e-apis-utilizadas).

## 1. Criar o banco

### Antes: saber qual servidor está na porta 3306

Só um servidor pode usar a porta 3306. Se o XAMPP estiver instalado, o MySQL dele (na verdade **MariaDB**) costuma
ocupar a porta, e o serviço `MySQL80` fica parado. Cada servidor tem **seu próprio usuário root e senha**:
no XAMPP o root vem, por padrão, **sem senha**. Para conferir qual está ativo:

```powershell
mysql -u root -p -e "SELECT VERSION();"
```

Uma versão com `MariaDB` indica o XAMPP. Se o acesso for negado, a senha digitada é de outro servidor.

### Executar o script

O script não apaga nada (sem `DROP`) e pode ser executado mais de uma vez. Rode a partir da pasta do projeto.
No PowerShell, o operador `<` não existe; use o comando `source` do próprio cliente:

```powershell
mysql -u root -p -e "source sql/01_create_tables.sql"
```

No XAMPP sem senha, tire o `-p`. No Prompt de Comando (cmd), `mysql -u root -p < sql\01_create_tables.sql` também funciona.

Pelo DBeaver: *File > Open File* → `sql/01_create_tables.sql`, escolha a conexão e use *Execute SQL Script*
(Alt+X; no macOS, ⌥X). Pelo MySQL Workbench ou pelo phpMyAdmin (XAMPP): abra/importe o mesmo script e execute.
O script cria o banco `studyquest` (`CREATE DATABASE IF NOT EXISTS`) e as tabelas.

Para conferir:

```powershell
mysql -u root -p -e "SHOW TABLES FROM studyquest;"
```

Deve listar `disciplina`, `sessao_foco`, `tarefa` e `usuario`.

### macOS (Homebrew + DBeaver)

```bash
brew install mysql@8.4
brew services start mysql@8.4
```

No DBeaver, crie uma conexão MySQL (`localhost`, porta `3306`, usuário `root`, com a sua senha). Em *Driver
properties*, use `allowPublicKeyRetrieval=true` se aparecer o erro "Public Key Retrieval is not allowed".
Um usuário separado para o aplicativo não é necessário em um banco local de estudo.

## 2. Configurar a conexão local (sem expor a senha)

1. Copie `config/database.properties.example` para `config/database.properties`.
2. Preencha `db.password` com a senha do **seu** MySQL. Esse arquivo está no `.gitignore`: **não faça commit dele**.

Alternativas (têm prioridade sobre o arquivo): propriedades da JVM `-Dstudyquest.db.url`, `-Dstudyquest.db.user`,
`-Dstudyquest.db.password`, ou variáveis de ambiente `STUDYQUEST_DB_URL`, `STUDYQUEST_DB_USER`, `STUDYQUEST_DB_PASSWORD`.
O arquivo é lido em relação à pasta de trabalho, que no IntelliJ é a raiz do projeto.

## 3. Abrir no IntelliJ IDEA

A configuração do IntelliJ (`.idea/`, `*.iml`) não é versionada; cada integrante ajusta uma vez:

1. *File > Open* → pasta `studyquest`.
2. *File > Project Structure > Modules > Sources*: marcar `src` como **Sources** e `test` como **Tests**.
3. *Dependencies > + > JARs or Directories*: adicionar `lib/mysql-connector-j-26.10.0.jar` (escopo Compile).
4. Abrir um arquivo de teste, posicionar o cursor em `@Test` → *Alt+Enter* → **Add 'JUnit4' to classpath**.
5. *Project Structure > Project*: escolher um SDK (8+).
6. Nas configurações de execução (*Run > Edit Configurations*), conferir se *Working directory* é a pasta
   `studyquest`. Esse é o padrão do IntelliJ, e é dela que o programa lê `config/database.properties`.

## 4. Executar a interface gráfica

- Classe principal: **`studyquest.view.Aplicacao`** (*clique direito → Run 'Aplicacao.main()'*).
  A configuração do NetBeans (`nbproject`) também aponta para ela. `studyquest.application.Main` continua
  disponível como demonstração em console.
- O banco precisa estar criado (passo 1) e a conexão configurada (passo 2). Se o banco estiver inacessível, a tela de
  entrada mostra a mensagem de erro e o botão *Tentar novamente*.
- Resolução mínima da janela principal: 1100 × 680 (testada em 1100 × 680, 1366 × 768 e 1920 × 1080).

### Dados demonstrativos (opcional)

`sql/02_dados_demo.sql` cria um perfil chamado **"Demonstração (dados de exemplo)"** com três disciplinas e cinco
missões em aberto (prazos relativos ao dia da execução; uma já vencida, para mostrar o status *Atrasada*). Ele é
separado da criação do banco, não altera nem apaga nada e pode ser executado de novo sem duplicar registros.
O perfil começa com 0 XP: nenhuma conclusão ou sessão de foco é inventada.

```powershell
mysql -u root -p -e "source sql/02_dados_demo.sql"
```

Para remover a demonstração, exclua as missões, as disciplinas e o perfil pela própria interface.

### Telas e fluxos

| Tela | O que faz |
|---|---|
| **Entrada** | Lista os perfis do banco (nome, nível, XP, Energia); *Entrar* (ou duplo clique/Enter); *Criar perfil* com validação do nome. Não há senha porque o domínio não tem autenticação. |
| **Painel** | Nível, XP no nível e quanto falta, Energia (cor conforme a faixa), minutos de foco nos últimos 7 dias, contagem de pendentes/atrasadas/concluídas, próximas entregas com prazo relativo e sessões recentes. Ao abrir, recalcula *Pendente/Atrasada* pelo prazo e grava só o que mudou. |
| **Missões** | Tabela com título, disciplina, categoria, dificuldade, prazo, status e evidência. Filtros por disciplina e status (consultam o banco). *Nova*, *Editar* (Enter/duplo clique), *Evidência* (arquivo ou link; abrir, trocar, remover), *Concluir* (confirmação com a recompensa estimada; XP/Energia gravados em transação) e *Excluir* (Delete; confirmação). Missões concluídas não podem ser editadas nem concluídas de novo. |
| **Disciplinas** | Cadastro, edição e exclusão; mostra quantas missões abertas/concluídas cada uma tem. Disciplina com missões não pode ser excluída. |
| **Modo Foco** | Escolha de missão em aberto e duração (1–240 min, atalhos 25/50). Iniciar, pausar/retomar, encerrar. Ao chegar a zero, a sessão é gravada e convertida em XP. Encerrar antes permite registrar os minutos completos ou descartar. Histórico filtrável (hoje, 7 dias, 30 dias). Sair ou trocar de estudante com sessão em andamento pede confirmação. |
| **Perfil** | Editar nome; progresso detalhado; regras de XP/Energia (lidas das constantes do `MotorGamificacao`); excluir perfil (só sem disciplinas/missões). |

Atalhos: **Ctrl+1 … Ctrl+5** trocam de tela; **Esc** fecha diálogos; **Enter** confirma formulários.
Ações destrutivas usam botão vermelho e começam com o foco em *Cancelar*.
Todo acesso ao banco roda fora da thread da interface (uma única thread de trabalho, pois a conexão é compartilhada);
durante a carga aparece "Carregando…".

### Identidade visual

Logotipo e ícone próprios (anel de foco + degraus de progresso + marcador de conquista), desenhados para o projeto.
Os arquivos ficam em `src/studyquest/view/recursos/marca/`:

- `studyquest-simbolo.svg` e `studyquest-logotipo.svg` (vetoriais, para documentos e slides);
- `studyquest-icone-{16,24,32,48,64,128,256,512}.png` (ícone da janela e da barra de tarefas).

Como estão dentro de `src`, o IntelliJ e o NetBeans os copiam para a saída da compilação; a janela os carrega do
classpath (`Marca.iconesJanela()`). O desenho é o mesmo de `Marca.java`; `tools/GerarIconesMarca.java` regera os PNG.
Cores e fontes estão centralizadas em `studyquest.view.Tema`.

## 5. Executar os testes

- **Unitários** (sem banco): clique direito em `test` → *Run 'All Tests'* (30 testes, incluindo os 6 originais de
  `StudyQuestTest`). `CronometroPomodoroTest` testa a contagem do Modo Foco com um relógio simulado,
  `MensagensTest` as mensagens mostradas ao usuário e `CamposDataTest` os seletores de data (datas inexistentes
  recusadas, navegação do calendário).
- Os testes de integração (`PersistenciaIntegracaoTest`, `OperacoesInterfaceIntegracaoTest`,
  `CenariosProdutoIntegracaoTest`) são **ignorados** automaticamente se nenhum banco de teste for indicado.
  `CenariosProdutoIntegracaoTest` percorre os cenários de uso do produto (CRUD com dependências, entradas
  inválidas, XP/nível/Energia no prazo e com atraso, recompensa única, foco, filtros, reabertura e queda do banco).
  O resultado da validação integrada está em `docs/VALIDACAO_INTEGRADA.md`.
- **Integração com MySQL**: use um banco **de teste** (nunca o do dia a dia). Crie `studyquest_teste` executando o
  mesmo script com o nome trocado **somente** nas linhas `CREATE DATABASE` e `USE` (sem salvar a troca) e defina na
  configuração de execução do teste (*Run > Edit Configurations > Environment variables*):
  `STUDYQUEST_TEST_DB_URL=jdbc:mysql://localhost:3306/studyquest_teste?serverTimezone=America/Sao_Paulo`,
  `STUDYQUEST_TEST_DB_USER=root`, `STUDYQUEST_TEST_DB_PASSWORD=<sua senha>`.
  Cada teste cria um usuário próprio e apaga só o que criou. Com banco: 62 testes.

O refinamento visual (seletores de data, filtro por período, animações, celebrações de XP e nível) está registrado em `docs/REFINAMENTO_UI.md`,
com capturas em `docs/capturas/`.

### Pela linha de comando (alternativa ao IntelliJ)

Na pasta `studyquest`, pelo Git Bash:

```bash
mkdir -p out
javac -encoding UTF-8 -d out -cp lib/mysql-connector-j-26.10.0.jar $(find src -name "*.java")
cp -r src/studyquest/view/recursos out/studyquest/view/
java -cp "out;lib/mysql-connector-j-26.10.0.jar" studyquest.view.Aplicacao
```

No Linux ou macOS, troque `;` por `:` no classpath.

## 6. Solução de problemas

| Sintoma | Causa provável e solução |
|---|---|
| A tela de entrada mostra "Não foi possível conectar ao banco". | O servidor MySQL/MariaDB está parado, ou a senha em `config/database.properties` é de outro servidor (ver passo 1). Corrija e clique em *Tentar novamente*. |
| `Unknown database 'studyquest'` | O script `sql/01_create_tables.sql` ainda não foi executado nesse servidor. |
| `Access denied for user 'root'` | Senha incorreta para o servidor que está na porta 3306. No XAMPP, a senha padrão é vazia. |
| A senha de `config/database.properties` parece ignorada (acesso negado mesmo com a senha certa). | A pasta de trabalho da execução não é `studyquest` (passo 3, item 6). Sem achar o arquivo, o sistema usa os valores padrão: `localhost:3306`, usuário `root`, sem senha. |
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | O JAR de `lib/` não foi adicionado às dependências do módulo (passo 3, item 3). |
| Testes de integração aparecem como *ignored*. | Esse é o comportamento esperado sem `STUDYQUEST_TEST_DB_URL` (passo 5). |
| `CHECK` não é respeitado. | O servidor é mais antigo que MySQL 8.0.16 ou MariaDB 10.2. |

## Esquema do banco

| Tabela | Colunas principais | Relacionamentos / restrições |
|---|---|---|
| `usuario` | `id`, `nome`, `xp_total`, `energia` | `xp_total ≥ 0`; `energia` 0–100. Nível e limite de XP **não** são gravados: são derivados de `xp_total` pela classe `Usuario`. |
| `disciplina` | `id`, `usuario_id`, `nome`, `professor`, `carga_horaria`, `periodo` | FK → `usuario`; carga > 0; período 1–12. |
| `tarefa` | `id`, `usuario_id`, `disciplina_id` (opcional), `titulo`, `descricao`, `data_limite`, `data_conclusao`, `dificuldade`, `categoria`, `status`, `evidencia`, `recompensa_aplicada` | FK → `usuario` e `disciplina`; dificuldade 1–5; concluída ⇔ tem data de conclusão; recompensa só em concluída. Índices por (`usuario_id`, `status`) e `data_limite`. |
| `sessao_foco` | `id`, `tarefa_id`, `data_hora_inicio`, `duracao_minutos`, `recompensa_aplicada` | FK → `tarefa`; duração 1–240. Índice por `data_hora_inicio`. |

**Datas:** prazo, conclusão e início da sessão têm hora (ex.: entrega às 23:59), por isso usam `DATETIME` no banco e
`LocalDateTime` em Java, gravados com `PreparedStatement.setObject` e lidos com `getObject(..., LocalDateTime.class)`,
sem conversão para texto. Nenhuma data é guardada em `VARCHAR`. Na interface, o prazo é escolhido num calendário
(dia) mais hora e minuto; o filtro do histórico de foco usa duas datas de calendário (`LocalDate`), que o controller
converte no intervalo `[início 00:00, dia seguinte ao fim 00:00)` da coluna `DATETIME`. O formato `dd/MM/aaaa` é só
apresentação.

**Exclusões:** todas as chaves estrangeiras usam `ON DELETE RESTRICT`. Não é possível excluir disciplina com tarefas,
tarefa com sessões de foco nem usuário com disciplinas/tarefas; o usuário recebe uma mensagem explicando o motivo.

**Recompensa duplicada:** `recompensa_aplicada` é gravado em `tarefa` e `sessao_foco` e restaurado ao carregar,
então o XP/Energia não é concedido de novo após reabrir o sistema.

**Transações:** "aplicar recompensa da tarefa" (usuário + tarefa) e "registrar sessão de foco" (sessão + XP do usuário)
rodam em uma única transação (`TransacaoJDBC`): se uma gravação falhar, é feito rollback de tudo.
