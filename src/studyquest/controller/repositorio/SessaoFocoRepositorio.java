package studyquest.controller.repositorio;

import java.time.LocalDateTime;
import java.util.List;
import studyquest.model.SessaoFoco;

/**
 *  Define os contratos de persistência e consulta de sessões do Modo Foco.
 *
 * @author Nicolli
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
