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

import java.time.LocalDateTime;
import java.util.List;
import studyquest.model.SessaoFoco;

/**
 *  Define os contratos de persitência e consulta de sessões do Modo Foco.
 */
public interface SessaoFocoRepositorio {
    /**Registra e persiste uma nova sessão do foco. */
    int inserir(SessaoFoco sessao);
    
    /** Recupera todas as sessões de foco dedicadas a uma tarefa específica. */
    List<SessaoFoco> listarPorTarefa(int tarefaId);
    
    /** Lista sessões de foco realizadas dentro de um intervalo de tempo. */
    List<SessaoFoco> listarPorPeriodo(LocalDateTime inicio, LocalDateTime fim);

    /** Lista as sessões de um usuário no intervalo [inicio, fim), da mais recente para a mais antiga. */
    List<SessaoFoco> listarPorUsuarioEPeriodo(int usuarioId, LocalDateTime inicio, LocalDateTime fim);
}
