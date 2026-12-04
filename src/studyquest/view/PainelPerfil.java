package studyquest.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import studyquest.controller.ProgressoUsuario;
import studyquest.model.MotorGamificacao;
import studyquest.model.Usuario;
import studyquest.view.componentes.BarraProgresso;
import studyquest.view.componentes.Botao;
import studyquest.view.componentes.Dialogo;
import studyquest.view.componentes.Formulario;
import studyquest.view.componentes.PainelRolavel;

/**
 * Perfil do estudante: nome, progresso detalhado, as regras de XP/Energia e
 * a exclusão do perfil.
 */
public class PainelPerfil {

    private final ContextoApp contexto;
    private final JanelaPrincipal janela;
    private final JPanel painel = new JPanel(new BorderLayout(0, 16));
    private final JTextField nome = Formulario.campoTexto(26);
    private final JLabel erroNome;
    private final Botao salvarNome = new Botao("Salvar nome", Botao.Estilo.PRIMARIO);
    private final JLabel nivel = new JLabel(" ");
    private final JLabel xp = Formulario.secundario(" ");
    private final BarraProgresso barraXp = new BarraProgresso(Tema.XP, Tema.XP_SUAVE, 8);
    private final JLabel energia = new JLabel(" ");
    private final BarraProgresso barraEnergia = new BarraProgresso(Tema.ENERGIA_ALTA, Tema.LINHA, 8);

    public PainelPerfil(ContextoApp contexto, JanelaPrincipal janela) {
        this.contexto = contexto;
        this.janela = janela;
        painel.setOpaque(false);
        painel.add(Formulario.cabecalho("Perfil", "Seus dados e como o StudyQuest calcula XP e Energia."),
                BorderLayout.NORTH);

        // Dados
        Formulario f = new Formulario();
        JPanel linhaNome = new JPanel(new BorderLayout(8, 0));
        linhaNome.setOpaque(false);
        linhaNome.add(nome, BorderLayout.CENTER);
        linhaNome.add(salvarNome, BorderLayout.EAST);
        erroNome = f.adicionar("Nome do estudante", true, linhaNome, null);
        nome.getAccessibleContext().setAccessibleName("Nome do estudante");
        nome.addActionListener(e -> salvarNome());
        salvarNome.addActionListener(e -> salvarNome());

        JPanel dados = superficie("Dados");
        f.getPainel().setAlignmentX(Component.LEFT_ALIGNMENT);
        dados.add(f.getPainel());

        // Progresso
        nivel.setFont(Tema.numero());
        nivel.setForeground(Tema.TEXTO);
        energia.setFont(Tema.subtitulo());
        JPanel progresso = superficie("Progresso");
        for (Component c : new Component[] {nivel, Box.createVerticalStrut(6), xp, Box.createVerticalStrut(8), barraXp,
            Box.createVerticalStrut(18), energia, Box.createVerticalStrut(8), barraEnergia}) {
            if (c instanceof javax.swing.JComponent) {
                ((javax.swing.JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
            }
            progresso.add(c);
        }
        barraXp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
        barraEnergia.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));

        // Regras
        JPanel regras = superficie("Como funciona");
        regras.add(textoRegras());

        // Zona de perigo
        JPanel perigo = superficie("Excluir perfil");
        javax.swing.JTextArea textoPerigo = Formulario.paragrafo("Remove este perfil permanentemente. Só é possível "
                + "quando ele não tem disciplinas nem missões; exclua-as antes.");
        textoPerigo.setAlignmentX(Component.LEFT_ALIGNMENT);
        perigo.add(textoPerigo);
        perigo.add(Box.createVerticalStrut(12));
        Botao excluir = new Botao("Excluir perfil", Botao.Estilo.PERIGO);
        excluir.setAlignmentX(Component.LEFT_ALIGNMENT);
        excluir.addActionListener(e -> excluirPerfil());
        perigo.add(excluir);

        // Preferência local (desta instalação), não vai para o banco.
        JPanel preferencias = superficie("Preferências");
        final javax.swing.JCheckBox reduzir = new javax.swing.JCheckBox("Reduzir animações");
        reduzir.setOpaque(false);
        reduzir.setFont(Tema.corpo());
        reduzir.setSelected(!studyquest.view.componentes.Movimento.ativo());
        reduzir.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        reduzir.addActionListener(e -> {
            studyquest.view.componentes.Movimento.definirReducao(reduzir.isSelected());
            janela.informacao(reduzir.isSelected()
                    ? "Animações reduzidas: barras e telas mudam sem movimento."
                    : "Animações ativadas.");
        });
        preferencias.add(reduzir);
        preferencias.add(Box.createVerticalStrut(4));
        javax.swing.JComponent explicacao = Formulario.paragrafo(
                "Troca de telas, barras de XP e Energia e avisos aparecem direto, sem transição. "
                        + "Os valores e o cronômetro não mudam.");
        explicacao.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        preferencias.add(explicacao);

        JPanel corpo = new PainelRolavel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.anchor = GridBagConstraints.NORTH;
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 0.5;
        c.insets = new Insets(0, 0, 16, 8);
        corpo.add(dados, c);
        c.gridy = 1;
        corpo.add(progresso, c);
        c.gridy = 2;
        corpo.add(perigo, c);
        c.gridx = 1;
        c.gridy = 0;
        c.gridheight = 2;
        c.insets = new Insets(0, 8, 16, 0);
        corpo.add(regras, c);
        c.gridy = 2;
        c.gridheight = 1;
        corpo.add(preferencias, c);
        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        c.gridheight = 1;
        c.weighty = 1;
        corpo.add(Box.createVerticalGlue(), c);

        JScrollPane rolagem = new JScrollPane(corpo, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        rolagem.getVerticalScrollBar().setUnitIncrement(16);
        painel.add(rolagem, BorderLayout.CENTER);
    }

    public JPanel getPainel() {
        return painel;
    }

    public void recarregar() {
        Formulario.erro(nome, erroNome, null);
        final int id = contexto.getUsuarioId();
        contexto.executar(() -> contexto.usuarios().consultarProgresso(id), this::exibir,
                erro -> janela.erro(Mensagens.de(erro)));
    }

    private void exibir(ProgressoUsuario p) {
        nome.setText(p.getNome());
        nivel.setText("Nível " + p.getNivel());
        int noNivel = p.getXpTotal() - p.getXpInicioNivel();
        int necessario = p.getLimiteXpProximoNivel() - p.getXpInicioNivel();
        xp.setText(p.getXpTotal() + " XP no total · " + noNivel + " de " + necessario
                + " XP neste nível · faltam " + p.getXpFaltante());
        barraXp.definir(noNivel, necessario, noNivel + " de " + necessario + " XP neste nível");
        energia.setText("Energia " + p.getEnergiaAtual() + " de " + Usuario.ENERGIA_MAXIMA);
        energia.setForeground(Tema.corEnergia(p.getEnergiaAtual()));
        barraEnergia.definirCor(Tema.corEnergia(p.getEnergiaAtual()));
        barraEnergia.definir(p.getEnergiaAtual(), Usuario.ENERGIA_MAXIMA, energia.getText());
    }

    private void salvarNome() {
        final String novo = nome.getText().trim();
        if (novo.isEmpty()) {
            Formulario.erro(nome, erroNome, "Informe o nome do estudante.");
            return;
        }
        if (novo.length() > 100) {
            Formulario.erro(nome, erroNome, "Use no máximo 100 caracteres.");
            return;
        }
        Formulario.erro(nome, erroNome, null);
        final int id = contexto.getUsuarioId();
        salvarNome.setEnabled(false);
        contexto.executar(() -> {
            contexto.usuarios().editarPerfil(id, novo);
            return novo;
        }, gravado -> {
            salvarNome.setEnabled(true);
            contexto.atualizarNomeUsuario(gravado);
            janela.sucesso("Nome atualizado para " + gravado + ".");
            janela.dadosAlterados();
        }, erro -> {
            salvarNome.setEnabled(true);
            Formulario.erro(nome, erroNome, Mensagens.de(erro));
        });
    }

    private void excluirPerfil() {
        final int id = contexto.getUsuarioId();
        final String nomeAtual = contexto.getUsuarioNome();
        if (!Dialogo.confirmar(janela.getJanela(), "Excluir o perfil de " + nomeAtual + "?",
                "O perfil, o nível e o XP acumulado serão removidos permanentemente. Esta ação não pode ser desfeita.",
                "Excluir perfil", true)) {
            return;
        }
        contexto.executar(() -> {
            contexto.usuarios().excluirUsuario(id);
            return Boolean.TRUE;
        }, ok -> janela.perfilExcluido(nomeAtual), erro -> janela.erro(Mensagens.de(erro)));
    }

    private static JLabel textoRegras() {
        String html = "<html><div style='width:330px'>"
                + "<p><b>Missões de Estudo</b> valem " + MotorGamificacao.XP_POR_PONTO_DIFICULDADE
                + " XP por ponto de dificuldade (1 a 5). No prazo, a Energia sobe "
                + MotorGamificacao.ENERGIA_ESTUDO_NO_PRAZO + ".</p><br>"
                + "<p><b>Com atraso</b>, o XP cai para " + MotorGamificacao.PERCENTUAL_XP_ATRASO
                + "% e a Energia perde " + MotorGamificacao.ENERGIA_ESTUDO_ATRASADO + ".</p><br>"
                + "<p><b>Missões de Lazer</b> não geram XP, mas recuperam "
                + MotorGamificacao.ENERGIA_LAZER + " de Energia.</p><br>"
                + "<p><b>Modo Foco</b>: cada minuto registrado vale " + MotorGamificacao.XP_POR_MINUTO_FOCO
                + " XP. Sessões não alteram a Energia.</p><br>"
                + "<p><b>Energia</b> vai de " + Usuario.ENERGIA_MINIMA + " a " + Usuario.ENERGIA_MAXIMA
                + ". O nível sobe quando o XP total atinge o limite do nível atual.</p>"
                + "</div></html>";
        JLabel l = new JLabel(html);
        l.setFont(Tema.corpo());
        l.setForeground(Tema.TEXTO);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private static JPanel superficie(String titulo) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Tema.SUPERFICIE);
        p.setBorder(Formulario.bordaSuperficie());
        JLabel t = Formulario.titulo(titulo, Tema.subtitulo());
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(t);
        p.add(Box.createVerticalStrut(12));
        return p;
    }
}
