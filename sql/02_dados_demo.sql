-- =====================================================================
-- StudyQuest - DADOS DEMONSTRATIVOS (OPCIONAL)
--
-- Este script NÃO faz parte da criação do banco. Ele só serve para
-- apresentar a interface com conteúdo: cria um perfil identificado como
-- demonstração, com disciplinas e missões fictícias.
--
-- * Não apaga nem altera dados existentes (sem DROP/DELETE/UPDATE).
-- * Pode ser executado de novo: só insere o que ainda não existe.
-- * Todos os registros ficam presos ao perfil "Demonstração (dados de
--   exemplo)"; os perfis reais não são tocados.
-- * As missões ficam em aberto e com prazos relativos à data de execução.
--   O perfil começa com 0 XP e Energia 100, sem conclusões inventadas:
--   XP e sessões de foco só aparecem quando forem feitos pela interface.
--
-- Execução (depois de 01_create_tables.sql):
--   mysql -u root -p -e "source sql/02_dados_demo.sql"
-- Para remover a demonstração, exclua as missões, as disciplinas e o
-- perfil pela própria interface.
-- =====================================================================

-- Garante que os acentos sejam gravados corretamente em qualquer cliente.
SET NAMES utf8mb4;

USE studyquest;

INSERT INTO usuario (nome, xp_total, energia)
SELECT 'Demonstração (dados de exemplo)', 0, 100
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE nome = 'Demonstração (dados de exemplo)');

SET @demo = (SELECT MIN(id) FROM usuario WHERE nome = 'Demonstração (dados de exemplo)');

-- Disciplinas de exemplo -----------------------------------------------
INSERT INTO disciplina (usuario_id, nome, professor, carga_horaria, periodo)
SELECT @demo, 'Programação Orientada a Objetos (exemplo)', 'Professor(a) de exemplo', 60, 2
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM disciplina WHERE usuario_id = @demo
                  AND nome = 'Programação Orientada a Objetos (exemplo)');

INSERT INTO disciplina (usuario_id, nome, professor, carga_horaria, periodo)
SELECT @demo, 'Cálculo (exemplo)', 'Professor(a) de exemplo', 90, 2
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM disciplina WHERE usuario_id = @demo AND nome = 'Cálculo (exemplo)');

INSERT INTO disciplina (usuario_id, nome, professor, carga_horaria, periodo)
SELECT @demo, 'Banco de Dados (exemplo)', 'Professor(a) de exemplo', 60, 3
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM disciplina WHERE usuario_id = @demo AND nome = 'Banco de Dados (exemplo)');

SET @poo = (SELECT MIN(id) FROM disciplina WHERE usuario_id = @demo AND nome = 'Programação Orientada a Objetos (exemplo)');
SET @calc = (SELECT MIN(id) FROM disciplina WHERE usuario_id = @demo AND nome = 'Cálculo (exemplo)');
SET @bd = (SELECT MIN(id) FROM disciplina WHERE usuario_id = @demo AND nome = 'Banco de Dados (exemplo)');

-- Missões de exemplo (todas em aberto; prazos relativos a hoje) ---------
INSERT INTO tarefa (usuario_id, disciplina_id, titulo, descricao, data_limite, dificuldade, categoria, status)
SELECT @demo, @poo, 'Revisar diagrama de classes', 'Missão de exemplo.',
       TIMESTAMP(CURRENT_DATE + INTERVAL 1 DAY, '23:59:00'), 3, 'ESTUDO', 'PENDENTE'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM tarefa WHERE usuario_id = @demo AND titulo = 'Revisar diagrama de classes');

INSERT INTO tarefa (usuario_id, disciplina_id, titulo, descricao, data_limite, dificuldade, categoria, status)
SELECT @demo, @calc, 'Lista de exercícios de derivadas', 'Missão de exemplo.',
       TIMESTAMP(CURRENT_DATE + INTERVAL 4 DAY, '18:00:00'), 4, 'ESTUDO', 'PENDENTE'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM tarefa WHERE usuario_id = @demo AND titulo = 'Lista de exercícios de derivadas');

INSERT INTO tarefa (usuario_id, disciplina_id, titulo, descricao, data_limite, dificuldade, categoria, status)
SELECT @demo, @bd, 'Modelar entidades do trabalho', 'Missão de exemplo.',
       TIMESTAMP(CURRENT_DATE + INTERVAL 9 DAY, '23:59:00'), 5, 'ESTUDO', 'PENDENTE'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM tarefa WHERE usuario_id = @demo AND titulo = 'Modelar entidades do trabalho');

-- Prazo já vencido: a interface a mostra como Atrasada ao carregar.
INSERT INTO tarefa (usuario_id, disciplina_id, titulo, descricao, data_limite, dificuldade, categoria, status)
SELECT @demo, @calc, 'Resumo de limites', 'Missão de exemplo com prazo vencido.',
       TIMESTAMP(CURRENT_DATE - INTERVAL 2 DAY, '23:59:00'), 2, 'ESTUDO', 'PENDENTE'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM tarefa WHERE usuario_id = @demo AND titulo = 'Resumo de limites');

INSERT INTO tarefa (usuario_id, disciplina_id, titulo, descricao, data_limite, dificuldade, categoria, status)
SELECT @demo, NULL, 'Caminhada ao fim da tarde', 'Missão de Lazer de exemplo.',
       TIMESTAMP(CURRENT_DATE + INTERVAL 2 DAY, '18:30:00'), 1, 'LAZER', 'PENDENTE'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM tarefa WHERE usuario_id = @demo AND titulo = 'Caminhada ao fim da tarde');
