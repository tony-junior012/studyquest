# StudyQuest — Plataforma Gamificada de Gestão de Produtividade Acadêmica

Equipe Void Labs — POO, UTFPR Santa Helena (2º semestre/2026). Prof. Giuvane Conti.

> Documento em construção. Esta versão cobre a **camada de persistência** (MySQL/JDBC/DAO).
> Interface gráfica, roteiros e documento de análise serão adicionados nas próximas etapas.

## Arquitetura (até aqui)

| Pacote | Responsabilidade |
|---|---|
| `studyquest.model` | Domínio e regras (XP, Energia, status, validações). |
| `studyquest.controller` | Coordena os casos de uso; converte entradas e exceções. |
| `studyquest.controller.repositorio` | Contratos (interfaces) de persistência e de transação. |
| `studyquest.dao` | Implementações JDBC dos contratos (`UsuarioDAO`, `DisciplinaDAO`, `TarefaDAO`, `SessaoFocoDAO`, `TransacaoJDBC`). |
| `studyquest.util` | `Conexao` (Singleton) e exceções de infraestrutura. |

Os DAOs só convertem objetos ↔ linhas; nenhuma regra de XP/Energia/status fica no SQL.

## Requisitos

- JDK 8 ou superior (testado com JDK 8).
- MySQL 8.0.16 ou superior **ou** MariaDB 10.2 ou superior (XAMPP). Testado com MySQL 9.6 e MariaDB 10.4.32.
  Versões mais antigas aceitam o script, mas não aplicam os `CHECK`.
- Driver JDBC já incluído: `lib/mysql-connector-j-26.10.0.jar`.
- JUnit 4.12 + hamcrest-core 1.3 (apenas para os testes).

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

Pelo MySQL Workbench ou pelo phpMyAdmin (XAMPP): abra/importe `sql/01_create_tables.sql` e execute.
O script cria o banco `studyquest` (`CREATE DATABASE IF NOT EXISTS`) e as tabelas.

Para conferir:

```powershell
mysql -u root -p -e "SHOW TABLES FROM studyquest;"
```

Deve listar `disciplina`, `sessao_foco`, `tarefa` e `usuario`.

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

## 4. Executar os testes

- **Unitários** (sem banco): clique direito em `test` → *Run 'All Tests'*.
  O teste de integração `PersistenciaIntegracaoTest` é **ignorado** automaticamente se nenhum banco de teste for indicado.
- **Integração com MySQL**: use um banco **de teste** (nunca o do dia a dia). Ex.: crie-o com o script e defina na
  configuração de execução do teste (*Run > Edit Configurations > Environment variables*):
  `STUDYQUEST_TEST_DB_URL=jdbc:mysql://localhost:3306/studyquest?serverTimezone=America/Sao_Paulo`,
  `STUDYQUEST_TEST_DB_USER=root`, `STUDYQUEST_TEST_DB_PASSWORD=<sua senha>`.
  Cada teste cria um usuário próprio e apaga só o que criou.

## Esquema do banco

| Tabela | Colunas principais | Relacionamentos / restrições |
|---|---|---|
| `usuario` | `id`, `nome`, `xp_total`, `energia` | `xp_total ≥ 0`; `energia` 0–100. Nível e limite de XP **não** são gravados: são derivados de `xp_total` pela classe `Usuario`. |
| `disciplina` | `id`, `usuario_id`, `nome`, `professor`, `carga_horaria`, `periodo` | FK → `usuario`; carga > 0; período 1–12. |
| `tarefa` | `id`, `usuario_id`, `disciplina_id` (opcional), `titulo`, `descricao`, `data_limite`, `data_conclusao`, `dificuldade`, `categoria`, `status`, `evidencia`, `recompensa_aplicada` | FK → `usuario` e `disciplina`; dificuldade 1–5; concluída ⇔ tem data de conclusão; recompensa só em concluída. Índices por (`usuario_id`, `status`) e `data_limite`. |
| `sessao_foco` | `id`, `tarefa_id`, `data_hora_inicio`, `duracao_minutos`, `recompensa_aplicada` | FK → `tarefa`; duração 1–240. Índice por `data_hora_inicio`. |

**Datas:** prazo, conclusão e início da sessão têm hora (ex.: entrega às 23:59), por isso usam `DATETIME` no banco e
`LocalDateTime` em Java, gravados com `PreparedStatement.setObject` e lidos com `getObject(..., LocalDateTime.class)`,
sem conversão para texto. Nenhuma data é guardada em `VARCHAR`.

**Exclusões:** todas as chaves estrangeiras usam `ON DELETE RESTRICT`. Não é possível excluir disciplina com tarefas,
tarefa com sessões de foco nem usuário com disciplinas/tarefas; o usuário recebe uma mensagem explicando o motivo.

**Recompensa duplicada:** `recompensa_aplicada` é gravado em `tarefa` e `sessao_foco` e restaurado ao carregar,
então o XP/Energia não é concedido de novo após reabrir o sistema.

**Transações:** "aplicar recompensa da tarefa" (usuário + tarefa) e "registrar sessão de foco" (sessão + XP do usuário)
rodam em uma única transação (`TransacaoJDBC`): se uma gravação falhar, é feito rollback de tudo.
