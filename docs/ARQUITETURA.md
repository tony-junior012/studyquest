# StudyQuest: arquitetura, classes e bibliotecas

Os diagramas foram conferidos com o código de `src/`. As imagens ficam em `docs/diagramas/` e são as mesmas do
documento de análise.

## Arquitetura em camadas (MVC)

![Arquitetura em camadas e pacotes](diagramas/diagrama_arquitetura_pacotes.png)

| Pacote | Responsabilidade |
|---|---|
| `studyquest.view` | Telas e diálogos Swing. Chama apenas os controllers, sempre fora da thread da interface (`ContextoApp`). |
| `studyquest.view.componentes` | Componentes visuais reutilizáveis: botões, campos de data, calendário, tabelas e animações. |
| `studyquest.controller` | Casos de uso: converte entradas, aplica as regras do domínio e traduz exceções. |
| `studyquest.controller.repositorio` | Interfaces (contratos) de persistência e de transação. |
| `studyquest.model` | Domínio: entidades, enums, validações e regras de XP e Energia (`MotorGamificacao`). |
| `studyquest.dao` | Implementações JDBC das interfaces de repositório e transação. |
| `studyquest.util` | `Conexao` (Singleton) e exceções de infraestrutura. |
| `studyquest.application` | `Main`: demonstração em console do domínio, sem banco. |

Fluxo de uma ação, por exemplo **concluir uma missão**:

1. `PainelTarefas` chama `ContextoApp.executar(...)`.
2. Na thread de trabalho, roda `GamificacaoController.concluirTarefaComRecompensa`.
3. Dentro de `TransacaoJDBC`:
   - `Tarefa.concluir` e `MotorGamificacao.aplicarConclusaoTarefa` atualizam os objetos;
   - `TarefaDAO.atualizar` e `UsuarioDAO.atualizar` gravam no banco;
   - se algo falhar, é feito rollback.
4. O `ResultadoRecompensa` volta para a thread da interface, que mostra o aviso e a celebração.

## Classes do domínio

![Diagrama de classes do domínio](diagramas/diagrama_classes_modelo.png)

O diagrama mostra os principais atributos e métodos; os getters foram omitidos.

O modelo também tem classes auxiliares de estatística (`Estatisticas`, `Relatorio`, `Relatorios`,
`RelatorioDesempenho`). A interface não as usa, por isso ficaram fora do diagrama.

## Controle, persistência e infraestrutura

![Classes de controle e persistência](diagramas/diagrama_classes_camadas.png)

Versão em texto (Mermaid), útil para editar ou ver no GitHub:

```mermaid
classDiagram
    direction TB
    class BaseController {
        <<abstract>>
        #executar(operacao) T
        #converterInteiro(texto, campo) int
    }
    BaseController <|-- UsuarioController
    BaseController <|-- DisciplinaController
    BaseController <|-- TarefaController
    BaseController <|-- SessaoFocoController
    BaseController <|-- GamificacaoController
    class UsuarioRepositorio { <<interface>> }
    class DisciplinaRepositorio { <<interface>> }
    class TarefaRepositorio { <<interface>> }
    class SessaoFocoRepositorio { <<interface>> }
    class GerenciadorTransacao { <<interface>> +executar(operacao) T }
    UsuarioRepositorio <|.. UsuarioDAO
    DisciplinaRepositorio <|.. DisciplinaDAO
    TarefaRepositorio <|.. TarefaDAO
    SessaoFocoRepositorio <|.. SessaoFocoDAO
    GerenciadorTransacao <|.. TransacaoJDBC
    class Conexao {
        <<singleton>>
        -instancia$ Conexao
        +getInstancia()$ Conexao
        +getConexao() Connection
    }
    UsuarioDAO ..> Conexao
    TarefaDAO ..> Conexao
    TransacaoJDBC ..> Conexao
    GamificacaoController --> TarefaRepositorio
    GamificacaoController --> UsuarioRepositorio
    GamificacaoController --> GerenciadorTransacao
    GamificacaoController ..> ResultadoRecompensa
```

A herança e as interfaces aparecem só nas camadas de controle e persistência:

- `BaseController` é herdado pelos controllers;
- os DAOs implementam as interfaces de repositório.

No domínio (`model`) não há herança nem polimorfismo.

## Casos de uso

![Diagrama de casos de uso](diagramas/diagrama_casos_uso.png)

## Bibliotecas e APIs utilizadas

| Biblioteca / API | Versão | Onde | Papel no sistema |
|---|---|---|---|
| Java SE (JDK) | 8 ou superior | Todo o projeto | Linguagem e bibliotecas padrão. |
| Swing / AWT (`javax.swing`, `java.awt`) | JDK | `view` | Telas, diálogos, componentes, animações com `javax.swing.Timer` e `java.awt.Desktop`, que abre o arquivo ou link da evidência. |
| JDBC (`java.sql`) | JDK | `dao`, `util` | `Connection`, `PreparedStatement`, transações e leitura/escrita de `LocalDateTime` com `setObject`/`getObject`. |
| `java.time` | JDK | `model`, `controller`, `dao`, `view` | Datas: `LocalDateTime` para prazos e sessões, `LocalDate` no filtro do histórico. |
| `java.util.concurrent` | JDK | `view.ContextoApp` | Thread única de trabalho para acessar o banco sem travar a interface. |
| `java.util.prefs` | JDK | `view.componentes.Movimento` | Guarda a preferência "Reduzir animações" no sistema operacional, fora do banco. |
| MySQL Connector/J | 26.10.0 (`lib/mysql-connector-j-26.10.0.jar`) | Execução | Driver JDBC para MySQL e MariaDB. |
| JUnit | 4.12 | Somente testes | Testes unitários e de integração. Não fica no repositório; o IntelliJ adiciona o JUnit 4 ao projeto. |
| Hamcrest Core | 1.3 | Somente testes | Dependência do JUnit 4. |

Nenhuma outra biblioteca externa é usada. A interface, os ícones e as animações são desenhados com Java2D.
