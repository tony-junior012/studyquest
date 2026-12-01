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

import java.util.List;
import studyquest.controller.repositorio.DisciplinaRepositorio;
import studyquest.controller.repositorio.UsuarioRepositorio;
import studyquest.model.Disciplina;

/** 
 * Gerencia o cadastro, edição, listagem e exclusão de disciplinas. 
 */
public class DisciplinaController extends BaseController {
    private final DisciplinaRepositorio disciplinaRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    
    /**
     * Construtor que injeta as dependências de repositório.
     * @param disciplinaRepositorio Repositório de disciplinas.
     * @param usuarioRepositorio Repositório de usuários.
     * @throws IllegalArgumentException se algum repositório não for encontrado.
     */
    public DisciplinaController(DisciplinaRepositorio disciplinaRepositorio, UsuarioRepositorio usuarioRepositorio){
        if (disciplinaRepositorio == null) {
            throw new IllegalArgumentException("Repositório de disciplinas é obrigatório.");
        }
        if (usuarioRepositorio == null) {
            throw new IllegalArgumentException("Repositório de usuários é obrigatório.");
        }
        this.disciplinaRepositorio = disciplinaRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }
    
    /**
     * Cadastrar uma disciplina recendo dados como texto da interface.
     * @param usuarioId ID do usuário consultado.
     * @param nome Nome da disciplina.
     * @param professor Nome do professor.
     * @param cargaHorariaTexto Carga horária em texto.
     * @param periodoTexto Período letivo em texto.
     * @return O ID da disciplina cadastrada.
     */
    public int cadastrarDisciplina(int usuarioId, String nome, String professor, String cargaHorariaTexto, String periodoTexto){
        return executar(()->{
            int cargaHoraria = converterInteiro(cargaHorariaTexto, "Carga horária");
            int periodo = converterInteiro(periodoTexto, "Período");
            return cadastrarDisciplina(usuarioId, nome, professor, cargaHoraria, periodo);
        });
    }
    
    /**
     * Cadastra uma disciplina com tipos primitivos já convertidos.
     * @param usuarioId ID do usuário consultado.
     * @param nome Nome da disciplina.
     * @param professor Nome do professor.
     * @param cargaHoraria Carga horária convertido.
     * @param periodo Período letivo convertido.
     * @return O ID da disciplina cadastrada.
     */
    public int cadastrarDisciplina(int usuarioId, String nome, String professor, int cargaHoraria, int periodo) {
        return executar(() -> {
            if (usuarioRepositorio.buscarPorId(usuarioId) == null) {
                throw new RecursoNaoEncontradoException("Usuário não encontrado (ID: " + usuarioId + ").");
            }
            Disciplina disciplina = new Disciplina(nome, professor, cargaHoraria, periodo);
            return disciplinaRepositorio.inserir(usuarioId, disciplina);
        });
    }

    /**
     * Edita uma disciplina existente recebendo dados em texto.
     * @param disciplinaId Id da disciplina.
     * @param nome Nome da disciplina.
     * @param professor Nome do professor.
     * @param cargaHorariaTexto Carga horária em texto.
     * @param periodoTexto Período letivo em texto.
     */
    public void editarDisciplina(int disciplinaId, String nome, String professor, String cargaHorariaTexto, String periodoTexto) {
        executarVoid(() -> {
            int cargaHoraria = converterInteiro(cargaHorariaTexto, "Carga horária");
            int periodo = converterInteiro(periodoTexto, "Período");
            editarDisciplina(disciplinaId, nome, professor, cargaHoraria, periodo);
        });
    }

    /**
     * Edita uma disciplina existente com dados convertidos.
     * @param disciplinaId Id da disciplina.
     * @param nome Nome da disciplina.
     * @param professor Nome do professor.
     * @param cargaHoraria Carga horária convertido.
     * @param periodo Período letivo convertido.
     */
    public void editarDisciplina(int disciplinaId, String nome, String professor, int cargaHoraria, int periodo) {
        executarVoid(() -> {
            Disciplina disciplina = buscarDisciplinaObrigatoria(disciplinaId);
            disciplina.setNome(nome);
            disciplina.setProfessor(professor);
            disciplina.setCargaHoraria(cargaHoraria);
            disciplina.setPeriodo(periodo);
            disciplinaRepositorio.atualizar(disciplinaId, disciplina);
        });
    }

    /**
     * Lista todas as disciplinas de um usuário.
     * @param usuarioId ID do estudante.
     * @return Lista de disciplinas encontradas.
     */
    public List<Disciplina> listarPorUsuario(int usuarioId) {
        return executar(() -> disciplinaRepositorio.listarPorUsuario(usuarioId));
    }

    /**
     * Busca uma disciplina pelo ID.
     * @param disciplinaId ID da disciplina.
     * @return O objeto Disciplina correspondente.
     */
    public Disciplina buscarPorId(int disciplinaId) {
        return executar(() -> buscarDisciplinaObrigatoria(disciplinaId));
    }

    /**
     * Exclui uma disciplina do sistema.
     * @param disciplinaId ID da disciplina a ser removida.
     */
    public void excluirDisciplina(int disciplinaId) {
        executarVoid(() -> {
            buscarDisciplinaObrigatoria(disciplinaId);
            disciplinaRepositorio.excluir(disciplinaId);
        });
    }
    
    /**
     * Método auxiliar para validar a existência da disciplina.
     * @param disciplinaId ID a ser verificado.
     * @return O disciplina encontrada.
     * @throws RecursoNaoEncontradoException Se a disciplina não for encontrada.
     */
    private Disciplina buscarDisciplinaObrigatoria(int disciplinaId) {
        Disciplina disciplina = disciplinaRepositorio.buscarPorId(disciplinaId);
        if (disciplina == null) {
            throw new RecursoNaoEncontradoException("Disciplina não encontrada (ID: " + disciplinaId + ").");
        }
        return disciplina;
    }
}
