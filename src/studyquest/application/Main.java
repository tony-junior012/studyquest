/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package studyquest.application;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import studyquest.model.Disciplina;
import studyquest.model.MotorGamificacao;
import studyquest.model.SessaoFoco;
import studyquest.model.Tarefa;
import studyquest.model.Usuario;

/**
 * Nome da equipe: Void Labs
 * Turma: 2º Semestre CC/26
 * 
 * Integrante 1 (nome completo e RA): Ana Carolina de Lima Kenor – 2862921 
 * Integrante 2 (nome completo e RA): Miguel José Souza Guimarães – 2898047 
 * Integrante 3 (nome completo e RA): Nicolli Yamada Brambila – 2881829 
 * Integrante 4 (nome completo e RA): Tony Yoiti Yokota Júnior – 2881861
 * 
 * Título do software: StudyQuest: Plataforma Gamificada de Gestão de Produtividade Acadêmica
 * 
 * Parte implementada: modelo de domínio completo do sistema 
 * (sem interface, banco, herança ou polimorfismo): perfil gamificado do estudante, 
 * disciplinas, tarefas (missões), sessões de foco e o motor com as regras de XP e Energia. 
 * A classe Main simula um ciclo completo de uso.
 * 
 * 
 * Classe principal da simulação do StudyQuest. Organiza um cenário completo
 * (cadastro, alterações, tentativas inválidas, foco, conclusões e resultado
 * final) e exibe os resultados no console. As regras e validações ficam nas
 * classes do pacote modelo; aqui apenas se usa o que elas oferecem.
 */
public class Main {

    private static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Data fixa para a simulação gerar sempre o mesmo resultado.
    private static final LocalDateTime AGORA = LocalDateTime.of(2026, 10, 7, 10, 0);

    public static void main(String[] args) {
        // ETAPA 1: cadastro de perfil, disciplinas e tarefas via construtores.
        imprimirEtapa("1. Cadastro inicial");
        Usuario usuario = new Usuario("Tony Jr");
        Disciplina poo = new Disciplina("Programação Orientada a Objetos", "Giuvane Conti", 60, 2);
        Disciplina banco = new Disciplina("Laboratório de Banco de Dados", "Leiliane", 60, 4);
        Tarefa modelagem = new Tarefa("Entregar modelagem inicial", "Implementar as classes do projeto",
                poo, LocalDateTime.of(2026, 10, 10, 18, 0), 2, Tarefa.CATEGORIA_ESTUDO);
        Tarefa listaSql = new Tarefa("Lista de exercícios de SQL", "Resolver as questões de JOIN",
                banco, LocalDateTime.of(2026, 10, 5, 23, 59), 4, Tarefa.CATEGORIA_ESTUDO);
        // Tarefa de lazer não precisa de disciplina.
        Tarefa caminhada = new Tarefa("Caminhada no parque", "Autocuidado depois da semana de provas",
                null, LocalDateTime.of(2026, 10, 9, 19, 0), 1, Tarefa.CATEGORIA_LAZER);
        
        modelagem.atualizarStatus(AGORA);
        listaSql.atualizarStatus(AGORA);
        caminhada.atualizarStatus(AGORA);
        
        exibirUsuario(usuario);
        exibirDisciplina(poo);
        exibirDisciplina(banco);
        exibirTarefa(modelagem);
        exibirTarefa(listaSql);
        exibirTarefa(caminhada);

        // ETAPA 2: alterações válidas por setters.
        imprimirEtapa("2. Alterações válidas");
        usuario.setNome("Tony Yoiti Yokota Júnior");
        banco.setProfessor("Leiliane De Rezende");
        modelagem.setDificuldade(3);
        modelagem.setEvidencia("https://exemplo.com/studyquest");
        System.out.println("Nome do usuário agora: " + usuario.getNome());
        System.out.println("Professor de " + banco.getNome() + " agora: " + banco.getProfessor());
        System.out.println("Dificuldade de '" + modelagem.getTitulo() + "' agora: " + modelagem.getDificuldade());
        System.out.println("Evidência registrada: " + modelagem.getEvidencia());

        // ETAPA 3: tentativas inválidas; os valores anteriores devem ser preservados.
        imprimirEtapa("3. Tentativas inválidas");
        try {
            modelagem.setDificuldade(9);
        } catch (IllegalArgumentException erro) {
            imprimirRejeicao(erro.getMessage());
        }
        System.out.println("Dificuldade preservada: " + modelagem.getDificuldade());
        try {
            usuario.setNome("   ");
        } catch (IllegalArgumentException erro) {
            imprimirRejeicao(erro.getMessage());
        }
        System.out.println("Nome preservado: " + usuario.getNome());
        try {
            banco.setCargaHoraria(-30);
        } catch (IllegalArgumentException erro) {
            imprimirRejeicao(erro.getMessage());
        }
        System.out.println("Carga horária preservada: " + banco.getCargaHoraria() + "h");
        try {
            new Disciplina("", "Fulano", 60, 2);
        } catch (IllegalArgumentException erro) {
            imprimirRejeicao("Construtor recusou os dados: " + erro.getMessage());
        }

        // ETAPA 4: sessão de foco convertida em XP.
        imprimirEtapa("4. Modo Foco");
        SessaoFoco sessao = new SessaoFoco(AGORA.minusHours(1), SessaoFoco.DURACAO_POMODORO_MINUTOS, modelagem);
        int xpFoco = MotorGamificacao.calcularXpFoco(sessao);
        MotorGamificacao.aplicarSessaoFoco(usuario, sessao);
        System.out.println("Sessão de " + sessao.getDuracaoMinutos() + " min em '"
                + sessao.getTarefa().getTitulo() + "' rendeu " + xpFoco + " XP.");
        exibirUsuario(usuario);

        // ETAPA 5: conclusão no prazo.
        imprimirEtapa("5. Conclusão no prazo");
        modelagem.atualizarStatus(AGORA);
        System.out.println("Status antes de concluir: " + modelagem.getStatus());
        modelagem.concluir(AGORA);
        concederRecompensa(usuario, modelagem);

        // ETAPA 6: conclusão com atraso (penalidade).
        imprimirEtapa("6. Conclusão com atraso");
        listaSql.atualizarStatus(AGORA);
        System.out.println("Status antes de concluir: " + listaSql.getStatus());
        listaSql.concluir(AGORA);
        concederRecompensa(usuario, listaSql);

        // ETAPA 7: autocuidado (tarefa de lazer recupera Energia).
        imprimirEtapa("7. Autocuidado");
        caminhada.concluir(AGORA);
        concederRecompensa(usuario, caminhada);

        // ETAPA 8: a mesma recompensa não pode ser aplicada duas vezes.
        imprimirEtapa("8. Tentativa de recompensa repetida");
        int xpAntes = usuario.getXpTotal();
        try {
            MotorGamificacao.aplicarConclusaoTarefa(usuario, modelagem);
        } catch (IllegalStateException erro) {
            imprimirRejeicao(erro.getMessage());
        }
        System.out.println("XP preservado: " + xpAntes + " -> " + usuario.getXpTotal());

        // ETAPA 9: resultado final.
        imprimirEtapa("9. Resultado final");
        exibirUsuario(usuario);
        exibirTarefa(modelagem);
        exibirTarefa(listaSql);
        exibirTarefa(caminhada);
    }

    // Aplica a recompensa e informa XP ganho e eventual subida de nível.
    private static void concederRecompensa(Usuario usuario, Tarefa tarefa) {
        int xp = MotorGamificacao.calcularXpTarefa(tarefa);
        boolean subiuDeNivel = MotorGamificacao.aplicarConclusaoTarefa(usuario, tarefa);
        System.out.println("'" + tarefa.getTitulo() + "' concluída (" + tarefa.getStatus()
                + ") e rendeu " + xp + " XP.");
        if (subiuDeNivel) {
            System.out.println("*** Subiu para o nível " + usuario.getNivel() + "! ***");
        }
        exibirUsuario(usuario);
    }

    private static void exibirUsuario(Usuario usuario) {
        System.out.println("[Perfil] " + usuario.getNome() + " | Nível " + usuario.getNivel()
                + " | XP " + usuario.getXpTotal() + "/" + usuario.getLimiteXpProximoNivel()
                + " | Energia " + usuario.getEnergia() + "/" + Usuario.ENERGIA_MAXIMA);
    }

    private static void exibirDisciplina(Disciplina disciplina) {
        System.out.println("[Disciplina] " + disciplina.getNome() + " | Prof. " + disciplina.getProfessor()
                + " | " + disciplina.getCargaHoraria() + "h | " + disciplina.getPeriodo() + "º período");
    }

    private static void exibirTarefa(Tarefa tarefa) {
        String nomeDisciplina = (tarefa.getDisciplina() == null) ? "sem disciplina" : tarefa.getDisciplina().getNome();
        String evidencia = tarefa.temEvidencia() ? tarefa.getEvidencia().toString() : "sem evidência";
        System.out.println("[Tarefa] " + tarefa.getTitulo() + " | " + nomeDisciplina
                + " | " + tarefa.getCategoria() + " | dificuldade " + tarefa.getDificuldade()
                + " | prazo " + tarefa.getDataLimite().format(FORMATO_DATA_HORA)
                + " | " + tarefa.getStatus() + " | " + evidencia);
    }

    private static void imprimirEtapa(String titulo) {
        System.out.println();
        System.out.println("=== " + titulo + " ===");
    }

    private static void imprimirRejeicao(String motivo) {
        System.out.println("Alteração rejeitada: " + motivo);
    }
}