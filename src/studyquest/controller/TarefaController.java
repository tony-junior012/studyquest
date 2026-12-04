/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package studyquest.controller;

/**
 *
 * @author Nicolli
 */

import java.time.LocalDateTime;
import java.util.List;
import studyquest.controller.repositorio.DisciplinaRepositorio;
import studyquest.controller.repositorio.TarefaRepositorio;
import studyquest.model.Categoria;
import studyquest.model.Disciplina;
import studyquest.model.Status;
import studyquest.model.Tarefa;

/**
 * Gerencia a criação, alteração, conclusão, anexo de evidência e a atualização de status das tarefas.
 */
public class TarefaController extends BaseController{
    private final TarefaRepositorio tarefaRepositorio;
    private final DisciplinaRepositorio disciplinaRepositorio;
    
    /**
     * Construtor que injeta as dependências de repositório.
     * @param tarefaRepositorio Repositório de tarefas.
     * @param disciplinaRepositorio Repositório de disciplinas.
     * @throws IllegalArgumentException se algum repositório não for encontrado.
     */
    public TarefaController(TarefaRepositorio tarefaRepositorio, DisciplinaRepositorio disciplinaRepositorio) {
        if (tarefaRepositorio == null) {
            throw new IllegalArgumentException("Repositório de tarefas é obrigatório.");
        }
        if (disciplinaRepositorio == null) {
            throw new IllegalArgumentException("Repositório de disciplinas é obrigatório.");
        }
        this.tarefaRepositorio = tarefaRepositorio;
        this.disciplinaRepositorio = disciplinaRepositorio;
    }

    /**
     * Cria uma nova tarefa recebendo dados em texto da interface.
     * @param usuarioId ID do usuário dono da tarefa.
     * @param titulo Título da tarefa.
     * @param descricao Descrição da tarefa.
     * @param disciplinaId ID da disciplina vinculada.
     * @param dataLimiteTexto Data limite em formato de texto.
     * @param dificuldadeTexto Nível de dificuldade em texto.
     * @param categoria Categoria da tarefa.
     * @return O ID da tarefa criada.
     */
    public int criarTarefa(int usuarioId, String titulo, String descricao, Integer disciplinaId, String dataLimiteTexto, String dificuldadeTexto, String categoria) {
        return executar(() -> {
            LocalDateTime dataLimite = converterDataHora(dataLimiteTexto, "Data limite");
            int dificuldade = converterInteiro(dificuldadeTexto, "Dificuldade");
            return criarTarefa(usuarioId, titulo, descricao, disciplinaId, dataLimite, dificuldade, categoria);
        });
    }

    /**
     * Cria uma nova tarefa com dados já convertidos.
     * @param usuarioId ID do usuário dono da tarefa.
     * @param titulo Título da tarefa.
     * @param descricao Descrição da tarefa.
     * @param disciplinaId ID da disciplina vinculada.
     * @param dataLimite Data limite convertido.
     * @param dificuldade Nível de dificuldade convertido.
     * @param categoria Categoria da tarefa.
     * @return O ID da tarefa criada.
     */
    public int criarTarefa(int usuarioId, String titulo, String descricao, Integer disciplinaId, LocalDateTime dataLimite, int dificuldade, String categoria) {
        return executar(() -> {
            Disciplina disciplina = resolverDisciplina(disciplinaId);
            Tarefa tarefa = new Tarefa(titulo, descricao, disciplina, dataLimite, dificuldade, categoria);
            return tarefaRepositorio.inserir(usuarioId, tarefa);
        });
    }

    /**
     * Altera os dados de uma tarefa existente.
     * @param tarefaId ID da tarefa a ser alterada.
     * @param titulo Novo título.
     * @param descricao Nova descrição.
     * @param disciplinaId Novo ID da disciplina.
     * @param dataLimite Nova data limite.
     * @param dificuldade Novo nível de dificuldade.
     * @param categoria Nova categoria.
     */
    public void alterarTarefa(int tarefaId, String titulo, String descricao, Integer disciplinaId, LocalDateTime dataLimite, int dificuldade, String categoria) {
        executarVoid(() -> {
            Tarefa tarefa = buscarTarefaObrigatoria(tarefaId);
            Disciplina disciplina = resolverDisciplina(disciplinaId);

            tarefa.setTitulo(titulo);
            tarefa.setDescricao(descricao);
            // A ordem importa: Estudo exige disciplina. Ao mudar para Lazer, troca-se a
            // categoria antes de remover a disciplina; nos demais casos, o inverso.
            if (Categoria.deTexto(categoria) == Categoria.LAZER) {
                tarefa.setCategoria(categoria);
                tarefa.setDisciplina(disciplina);
            } else {
                tarefa.setDisciplina(disciplina);
                tarefa.setCategoria(categoria);
            }
            tarefa.setDataLimite(dataLimite);
            tarefa.setDificuldade(dificuldade);

            tarefaRepositorio.atualizar(tarefaId, tarefa);
        });
    }

    /**
     * Conclui a tarefa registrando o momento atual como data de conclusão.
     * @param tarefaId ID da tarefa concluída.
     * @return A tarefa atualizada.
     */
    public Tarefa concluirTarefa(int tarefaId) {
        return concluirTarefa(tarefaId, LocalDateTime.now());
    }

    /**
     * Conclui a tarefa com uma data específica.
     * @param tarefaId ID da tarefa.
     * @param dataConclusao Data e hora do término.
     * @return A tarefa atualizada.
     */
    public Tarefa concluirTarefa(int tarefaId, LocalDateTime dataConclusao) {
        return executar(() -> {
            Tarefa tarefa = buscarTarefaObrigatoria(tarefaId);
            tarefa.concluir(dataConclusao);
            tarefaRepositorio.atualizar(tarefaId, tarefa);
            return tarefa;
        });
    }

    /**
     * Anexa uma evidência à tarefa.
     * @param tarefaId ID da tarefa.
     * @param caminhoOuUrl Caminho do arquivo ou link da evidência.
     */
    public void anexarEvidencia(int tarefaId, String caminhoOuUrl) {
        executarVoid(() -> {
            Tarefa tarefa = buscarTarefaObrigatoria(tarefaId);
            tarefa.setEvidencia(caminhoOuUrl);
            tarefaRepositorio.atualizar(tarefaId, tarefa);
        });
    }

    /**
     * Atualiza o status da tarefa comparando com o momento atual.
     * @param tarefaId ID da tarefa.
     * @param agora Momento atual para comparação.
     * @return A tarefa com status atualizado.
     */
    public Tarefa atualizarStatus(int tarefaId, LocalDateTime agora) {
        return executar(() -> {
            Tarefa tarefa = buscarTarefaObrigatoria(tarefaId);
            tarefa.atualizarStatus(agora);
            tarefaRepositorio.atualizar(tarefaId, tarefa);
            return tarefa;
        });
    }

    /**
     * Lista tarefas vinculadas a uma disciplina.
     * @param disciplinaId ID da disciplina.
     * @return Lista de tarefas encontradas.
     */
    public List<Tarefa> listarPorDisciplina(int disciplinaId) {
        return executar(() -> tarefaRepositorio.listarPorDisciplina(disciplinaId));
    }

    /**
     * Filtra tarefas por status.
     * @param status Status desejado.
     * @return Lista de tarefas correspondentes.
     */
    public List<Tarefa> listarPorStatus(String status) {
        return executar(() -> tarefaRepositorio.listarPorStatus(status));
    }

    /**
     * Lista as tarefas de um usuário, ordenadas pelo prazo.
     * @param usuarioId ID do usuário.
     * @return Lista de tarefas do usuário.
     */
    public List<Tarefa> listarPorUsuario(int usuarioId) {
        return executar(() -> tarefaRepositorio.listarPorUsuario(usuarioId));
    }

    /**
     * Lista as tarefas do usuário com filtros opcionais de disciplina e status.
     * @param usuarioId ID do usuário.
     * @param disciplinaId Disciplina, ou null para todas.
     * @param status Status, ou null para todos.
     * @return Tarefas encontradas (concluídas por último).
     */
    public List<Tarefa> filtrar(int usuarioId, Integer disciplinaId, Status status) {
        return executar(() -> tarefaRepositorio.filtrar(usuarioId, disciplinaId, status));
    }

    /**
     * Recalcula Pendente/Atrasada das tarefas abertas do usuário em relação ao
     * momento informado e grava só as que mudaram. A regra é a de Tarefa.atualizarStatus.
     * @param usuarioId ID do usuário.
     * @param agora Momento de referência.
     * @return Quantidade de tarefas cujo status mudou.
     */
    public int atualizarStatusDasTarefas(int usuarioId, LocalDateTime agora) {
        return executar(() -> {
            int alteradas = 0;
            for (Tarefa tarefa : tarefaRepositorio.listarPorUsuario(usuarioId)) {
                Status anterior = tarefa.getStatus();
                tarefa.atualizarStatus(agora);
                if (tarefa.getStatus() != anterior) {
                    tarefaRepositorio.atualizar(tarefa.getId(), tarefa);
                    alteradas++;
                }
            }
            return alteradas;
        });
    }

    /**
     * Exclui uma tarefa. O banco recusa se houver sessões de foco registradas.
     * @param tarefaId ID da tarefa.
     */
    public void excluirTarefa(int tarefaId) {
        executarVoid(() -> {
            buscarTarefaObrigatoria(tarefaId);
            tarefaRepositorio.excluir(tarefaId);
        });
    }

    /**
     * Busca uma tarefa pelo ID.
     * @param tarefaId ID da tarefa.
     * @return A tarefa encontrada.
     */
    public Tarefa buscarPorId(int tarefaId) {
        return executar(() -> buscarTarefaObrigatoria(tarefaId));
    }

    /**
     * Método auxiliar para resolver a disciplina vinculada.
     * @param disciplinaId ID da disciplina.
     * @return A disciplina encontrada ou nulo se não informada.
     * @throws RecursoNaoEncontradoException Se a disciplina não existir.
     */
    private Disciplina resolverDisciplina(Integer disciplinaId) {
        if (disciplinaId == null) {
            return null;
        }
        Disciplina disciplina = disciplinaRepositorio.buscarPorId(disciplinaId);
        if (disciplina == null) {
            throw new RecursoNaoEncontradoException("Disciplina não encontrada (ID: " + disciplinaId + ").");
        }
        return disciplina;
    }

    /**
     * Método auxiliar para validar a existência da tarefa.
     * @param tarefaId ID da tarefa.
     * @return A tarefa encontrada.
     * @throws RecursoNaoEncontradoException Se a tarefa não existir.
     */
    private Tarefa buscarTarefaObrigatoria(int tarefaId) {
        Tarefa tarefa = tarefaRepositorio.buscarPorId(tarefaId);
        if (tarefa == null) {
            throw new RecursoNaoEncontradoException("Tarefa não encontrada (ID: " + tarefaId + ").");
        }
        return tarefa;
    }
}
