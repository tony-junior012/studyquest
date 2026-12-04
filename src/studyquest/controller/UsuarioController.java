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
import studyquest.controller.repositorio.UsuarioRepositorio;
import studyquest.model.Usuario;

/** 
 * Gerencia o cadastro, edição de perfil e consulta de progresso do usuário.
 */
public class UsuarioController extends BaseController {
    private final UsuarioRepositorio usuarioRepositorio;
    
    /**
     * Construtor que injeta a depend~encia do repositório de usuário.
     * @param usuarioRepositorio Implementa a persistência de usuário. 
     * @throws IllegalArgumentException se o repositório não for encontrado. 
     */
    public UsuarioController(UsuarioRepositorio usuarioRepositorio){
        if (usuarioRepositorio == null) {
            throw new IllegalArgumentException("Repositório de usuários é obrigatório.");
        }
        this.usuarioRepositorio = usuarioRepositorio;
    }
    
    /**
     * Cadastra um novo usuário no sistema.
     * @param nome nome do usuario a ser cadastrado.
     * @return intedificador único gerado para o novo usuário. 
     */
    public int cadastrarUsuario(String nome){
        return executar(()->{
            Usuario novo = new Usuario(nome);
            return usuarioRepositorio.inserir(novo);
        });
    }
    
    /**
     * Edita o nome de um usuário existente. 
     * @param usuarioId ID do usuário que terá seu nome alterado.
     * @param novoNome Novo nome do usuário.
     */
    public void editarPerfil(int usuarioId, String novoNome){
        executarVoid(()->{
            Usuario usuario = buscarUsuarioObrigatorio(usuarioId);
            usuario.setNome(novoNome);
            usuarioRepositorio.atualizar(usuarioId, usuario);
        });
    }
    
    /**
     * Consulta o progresso atual do usuário.
     * @param usuarioId ID do usuário consultado.
     * @return DTO contendo o progresso do usuário.
     */
    public ProgressoUsuario consultarProgresso(int usuarioId){
        return executar(()->{
            Usuario usuario = buscarUsuarioObrigatorio(usuarioId);
            return new ProgressoUsuario(usuarioId, usuario);
        });
    }
    
    /** 
     * Busca um usuário pelo ID.
     * @param usuarioId ID do usuário consultado.
     * @return O objeto usuário correspondente ao ID.
     */
    public Usuario buscarPorId(int usuarioId){
        return executar(()-> buscarUsuarioObrigatorio(usuarioId));
    }
    
    /**
     * Lista todos os usuários cadastrados.
     * @return lista contendo todos os usuários di sistema.
     */
    public List<Usuario> listarUsuarios(){
        return executar(usuarioRepositorio::listar);
    }
    
    /**
     * Exclui o perfil. O banco recusa se ainda houver disciplinas ou tarefas,
     * preservando o histórico do estudante.
     * @param usuarioId ID do usuário.
     */
    public void excluirUsuario(int usuarioId) {
        executarVoid(() -> {
            buscarUsuarioObrigatorio(usuarioId);
            usuarioRepositorio.excluir(usuarioId);
        });
    }

    /**
     * Método auxiliar para validar a existência do usuário
     * @param usuarioId ID a ser verificado.
     * @return O usuário encontrado.
     * @throws RecursoNaoEncontradoException Se o usuário não existir.
     */
    private Usuario buscarUsuarioObrigatorio(int usuarioId){
        Usuario usuario = usuarioRepositorio.buscarPorId(usuarioId);
        if(usuario == null){
            throw new RecursoNaoEncontradoException("Usuário não encontrado (ID: " + usuarioId + ").");
        }
        return usuario;
    }
}
