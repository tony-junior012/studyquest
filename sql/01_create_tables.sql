-- =====================================================================
-- StudyQuest - criação do banco e das tabelas
-- Compatível com MySQL 8.0.16+ e MariaDB 10.2+ (ex.: XAMPP)
-- Script reproduzível e não destrutivo: não usa DROP nem apaga dados.
-- Pode ser executado de novo com segurança (IF NOT EXISTS).
-- =====================================================================

CREATE DATABASE IF NOT EXISTS studyquest
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE studyquest;

-- ---------------------------------------------------------------------
-- Perfil gamificado do estudante.
-- Nível e limite de XP NÃO são gravados: são derivados de xp_total pela
-- classe Usuario, evitando dados duplicados e incoerentes.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS usuario (
    id        INT          NOT NULL AUTO_INCREMENT,
    nome      VARCHAR(100) NOT NULL,
    xp_total  INT          NOT NULL DEFAULT 0,
    energia   TINYINT      NOT NULL DEFAULT 100,
    CONSTRAINT pk_usuario PRIMARY KEY (id),
    CONSTRAINT ck_usuario_xp CHECK (xp_total >= 0),
    CONSTRAINT ck_usuario_energia CHECK (energia BETWEEN 0 AND 100)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Disciplinas pertencem a um usuário (operação listarPorUsuario).
-- A associação fica só no banco (usuario_id); a classe Disciplina não
-- precisa conhecer o usuário.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS disciplina (
    id            INT          NOT NULL AUTO_INCREMENT,
    usuario_id    INT          NOT NULL,
    nome          VARCHAR(100) NOT NULL,
    professor     VARCHAR(100) NOT NULL,
    carga_horaria INT          NOT NULL,
    periodo       TINYINT      NOT NULL,
    CONSTRAINT pk_disciplina PRIMARY KEY (id),
    CONSTRAINT fk_disciplina_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuario (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_disciplina_carga CHECK (carga_horaria > 0),
    CONSTRAINT ck_disciplina_periodo CHECK (periodo BETWEEN 1 AND 12)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Tarefas (missões). disciplina_id é opcional porque tarefas de Lazer
-- podem não ter disciplina; a regra "Estudo exige disciplina" é do domínio.
-- Prazo e conclusão têm hora (ex.: entrega às 23:59): DATETIME/LocalDateTime.
-- recompensa_aplicada impede conceder XP/Energia duas vezes após reabrir.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS tarefa (
    id                  INT           NOT NULL AUTO_INCREMENT,
    usuario_id          INT           NOT NULL,
    disciplina_id       INT           NULL,
    titulo              VARCHAR(150)  NOT NULL,
    descricao           TEXT          NOT NULL,
    data_limite         DATETIME      NOT NULL,
    data_conclusao      DATETIME      NULL,
    dificuldade         TINYINT       NOT NULL,
    categoria           ENUM('ESTUDO', 'LAZER')                   NOT NULL,
    status              ENUM('PENDENTE', 'ATRASADA', 'CONCLUIDA') NOT NULL DEFAULT 'PENDENTE',
    evidencia           VARCHAR(1000) NULL,
    recompensa_aplicada BOOLEAN       NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_tarefa PRIMARY KEY (id),
    CONSTRAINT fk_tarefa_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuario (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_tarefa_disciplina FOREIGN KEY (disciplina_id)
        REFERENCES disciplina (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_tarefa_dificuldade CHECK (dificuldade BETWEEN 1 AND 5),
    CONSTRAINT ck_tarefa_conclusao CHECK ((status = 'CONCLUIDA') = (data_conclusao IS NOT NULL)),
    CONSTRAINT ck_tarefa_recompensa CHECK (recompensa_aplicada = FALSE OR status = 'CONCLUIDA'),
    INDEX idx_tarefa_usuario_status (usuario_id, status),
    INDEX idx_tarefa_data_limite (data_limite)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Sessões do Modo Foco (Pomodoro) já realizadas.
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS sessao_foco (
    id                  INT      NOT NULL AUTO_INCREMENT,
    tarefa_id           INT      NOT NULL,
    data_hora_inicio    DATETIME NOT NULL,
    duracao_minutos     SMALLINT NOT NULL,
    recompensa_aplicada BOOLEAN  NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_sessao_foco PRIMARY KEY (id),
    CONSTRAINT fk_sessao_tarefa FOREIGN KEY (tarefa_id)
        REFERENCES tarefa (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_sessao_duracao CHECK (duracao_minutos BETWEEN 1 AND 240),
    INDEX idx_sessao_inicio (data_hora_inicio)
) ENGINE = InnoDB;
