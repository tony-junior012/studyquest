package studyquest.controller.repositorio;

import java.util.List;
import studyquest.model.Usuario;

/**
 * Define os contratos de persistência para Usuario.
 *
 * @author Nicolli
 */
public interface UsuarioRepositorio {
    /** Persiste um novo usuário no sistema. */
    int inserir(Usuario usuario);
    
    /**Atualiza os dados de um usuário existente indentificado pelo ID. */
    void atualizar(int id, Usuario usuario);
    
    /** Busca um usuário específico pelo identificador único. */
    Usuario buscarPorId(int id);
    
    /** Retorna uma lista com todos os usuários cadastrados. */
    List<Usuario> listar();
    
    /** Remove um usuário do sistema pelo seu identificador. */
    void excluir(int id);
}
