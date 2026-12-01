/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package studyquest.controller.repositorio;

/**
 *
 * @author Nicolli
 */

import java.util.List;
import studyquest.model.Disciplina;

/**
 * Define os contratos de peristência para Disciplina.
 */
public interface DisciplinaRepositorio {
    /** Vincula e persiste uma disciplina associada a um usuário. */
    int inserir(int usuarioId, Disciplina disciplina);
    
    /**Atualiza os dados cadastrais de uma disciplina existente. */
    void atualizar(int id, Disciplina disciplina);
    
    /** Recupera uma disciplina específica através do seu ID. */
    Disciplina buscarPorId(int id);
    
    /** Lista todas as disciplinas vinculadas a um determinado usuário. */
    List<Disciplina> listarPorUsuario(int usuarioId);
    
    /** Exclui uma disciplina do sistema. */
    void excluir(int id);
}
