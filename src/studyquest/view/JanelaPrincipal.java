package studyquest.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import studyquest.controller.ProgressoUsuario;
import studyquest.view.componentes.Formulario;
import studyquest.view.componentes.Aviso;
import studyquest.view.componentes.BarraProgresso;
import studyquest.view.componentes.Dialogo;
import studyquest.view.componentes.CamadaEfeitos;
import studyquest.view.componentes.Icones;
import studyquest.view.componentes.Movimento;
import studyquest.view.componentes.PainelTransicao;

/**
 * Janela principal: barra lateral com navegação e resumo do estudante, e a
 * área de conteúdo com as telas. Cada tela recarrega seus dados do banco ao
 * ser exibida, então o que aparece é sempre o estado persistido.
 */
public class JanelaPrincipal {

    /** Telas disponíveis na navegação. */
    public enum Tela {
        INICIO("Painel", Icones.Figura.PAINEL),
        MISSOES("Missões", Icones.Figura.MISSOES),
        DISCIPLINAS("Disciplinas", Icones.Figura.DISCIPLINAS),
        FOCO("Modo Foco", Icones.Figura.FOCO),
        PERFIL("Perfil", Icones.Figura.PERFIL);

        private final String titulo;
        private final Icones.Figura figura;

        Tela(String titulo, Icones.Figura figura) {
            this.titulo = titulo;
            this.figura = figura;
        }
    }

    private final ContextoApp contexto;
    private final java.util.function.Consumer<String> aoTrocarEstudante;
    private final JFrame janela = new JFrame("StudyQuest");
    private final CardLayout cartoes = new CardLayout();
    private final PainelTransicao conteudo = new PainelTransicao(cartoes);
    private final CamadaEfeitos efeitos = new CamadaEfeitos();
    private final NavegacaoLateral navegacao = new NavegacaoLateral();
    private final Aviso aviso = new Aviso();
    private final Map<Tela, ItemNavegacao> itens = new EnumMap<>(Tela.class);

    private final JLabel nomeEstudante = new JLabel();
    private final JLabel nivel = new JLabel();
    private final JLabel textoXp = new JLabel();
    private final JLabel textoEnergia = new JLabel();
    private final BarraProgresso barraXp = new BarraProgresso(Tema.XP, new java.awt.Color(0x2C504B), 6);
    private final BarraProgresso barraEnergia = new BarraProgresso(Tema.ENERGIA_ALTA, new java.awt.Color(0x2C504B), 6);

    private final PainelInicio inicio;
    private final PainelTarefas tarefas;
    private final PainelDisciplinas disciplinas;
    private final PainelFoco foco;
    private final PainelPerfil perfil;
    private Tela atual;

    public JanelaPrincipal(ContextoApp contexto, java.util.function.Consumer<String> aoTrocarEstudante) {
        this.contexto = contexto;
        this.aoTrocarEstudante = aoTrocarEstudante;

        inicio = new PainelInicio(contexto, this);
        tarefas = new PainelTarefas(contexto, this);
        disciplinas = new PainelDisciplinas(contexto, this);
        foco = new PainelFoco(contexto, this);
        perfil = new PainelPerfil(contexto, this);

        conteudo.setOpaque(false);
        conteudo.add(inicio.getPainel(), Tela.INICIO.name());
        conteudo.add(tarefas.getPainel(), Tela.MISSOES.name());
        conteudo.add(disciplinas.getPainel(), Tela.DISCIPLINAS.name());
        conteudo.add(foco.getPainel(), Tela.FOCO.name());
        conteudo.add(perfil.getPainel(), Tela.PERFIL.name());

        JPanel area = new JPanel(new BorderLayout(0, 12));
        area.setBackground(Tema.FUNDO);
        area.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        area.add(aviso, BorderLayout.NORTH);
        area.add(conteudo, BorderLayout.CENTER);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(barraLateral(), BorderLayout.WEST);
        raiz.add(area, BorderLayout.CENTER);

        janela.setContentPane(raiz);
        janela.setGlassPane(efeitos);
        janela.setIconImages(Marca.iconesJanela());
        janela.setTitle("StudyQuest — " + contexto.getUsuarioNome());
        janela.setMinimumSize(new Dimension(1100, 680));
        janela.setSize(1280, 780);
        janela.setLocationRelativeTo(null);
        janela.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        janela.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (podeSair("Sair do StudyQuest")) {
                    janela.dispose();
                    contexto.encerrar();
                    System.exit(0);
                }
            }
        });
        registrarAtalhos(raiz);
    }

    public void exibir() {
        janela.setVisible(true);
        irPara(Tela.INICIO);
        atualizarResumo();
    }

    public JFrame getJanela() {
        return janela;
    }

    /** Mostra a tela e recarrega seus dados. */
    public void irPara(Tela tela) {
        boolean trocou = atual != tela;
        atual = tela;
        for (Map.Entry<Tela, ItemNavegacao> item : itens.entrySet()) {
            item.getValue().definirAtivo(item.getKey() == tela);
        }
        navegacao.moverPara(itens.get(tela));
        cartoes.show(conteudo, tela.name());
        if (trocou) {
            conteudo.entrar();
        }
        switch (tela) {
            case INICIO:
                inicio.recarregar();
                break;
            case MISSOES:
                tarefas.recarregar();
                break;
            case DISCIPLINAS:
                disciplinas.recarregar();
                break;
            case FOCO:
                foco.recarregar();
                break;
            default:
                perfil.recarregar();
        }
    }

    /** Abre a tela de missões já com o formulário de nova missão. */
    public void novaMissao() {
        irPara(Tela.MISSOES);
        tarefas.novaTarefa();
    }

    public void sucesso(String mensagem) {
        aviso.mostrar(Aviso.Tipo.SUCESSO, mensagem);
    }

    public void erro(String mensagem) {
        aviso.mostrar(Aviso.Tipo.ERRO, mensagem);
    }

    public void informacao(String mensagem) {
        aviso.mostrar(Aviso.Tipo.INFORMACAO, mensagem);
    }

    public void limparAviso() {
        aviso.ocultar();
    }

    /** Abre Missões já com a missão indicada selecionada (ex.: clique numa entrega do Painel). */
    public void abrirMissao(int tarefaId) {
        tarefas.selecionarAoCarregar(tarefaId);
        irPara(Tela.MISSOES);
    }

    /**
     * Celebra uma recompensa já gravada: o XP e a Energia "voam" de
     * {@code origem} até as barras da lateral, que então são atualizadas pelo
     * banco; confete na origem; anúncio se subiu de nível. Sem animações, só
     * atualiza o resumo (e mostra o anúncio de nível parado).
     */
    public void celebrar(studyquest.controller.ResultadoRecompensa r, Component origem) {
        Point de = centroNaCamada(origem);
        final boolean[] atualizado = {false};
        Runnable atualizar = () -> {
            if (!atualizado[0]) {
                atualizado[0] = true;
                dadosAlterados();
            }
        };
        efeitos.confete(de, r.getXpGanho() > 0 ? 34 : 18);
        boolean voou = false;
        if (r.getXpGanho() > 0) {
            efeitos.voar("+" + r.getXpGanho() + " XP", Tema.XP, de, centroNaCamada(barraXp), 0, () -> {
                atualizar.run();
                barraXp.destacar();
            });
            voou = true;
        }
        if (r.getVariacaoEnergia() != 0) {
            String sinal = r.getVariacaoEnergia() > 0 ? "+" : "−";
            efeitos.voar("Energia " + sinal + Math.abs(r.getVariacaoEnergia()),
                    r.getVariacaoEnergia() > 0 ? Tema.ENERGIA_ALTA : Tema.ENERGIA_BAIXA,
                    de, centroNaCamada(barraEnergia), 160, () -> {
                        atualizar.run();
                        barraEnergia.destacar();
                    });
            voou = true;
        }
        if (!voou) {
            atualizar.run();
        }
        if (r.isSubiuNivel()) {
            final int nivelNovo = r.getNivelAtual();
            javax.swing.Timer espera = new javax.swing.Timer(Movimento.ativo() ? 900 : 0,
                    e -> efeitos.anunciarNivel(nivelNovo, "Você subiu de nível. Continue assim!"));
            espera.setRepeats(false);
            espera.start();
        }
    }

    private Point centroNaCamada(Component c) {
        if (c == null || !c.isShowing() || !efeitos.getParent().isShowing()) {
            return null;
        }
        return javax.swing.SwingUtilities.convertPoint(c, c.getWidth() / 2, c.getHeight() / 2, efeitos);
    }

    /** Chamado após qualquer gravação que afete XP, Energia ou nome. */
    public void dadosAlterados() {
        atualizarResumo();
        janela.setTitle("StudyQuest — " + contexto.getUsuarioNome());
    }

    /** Atualiza o resumo da barra lateral a partir do banco. */
    public void atualizarResumo() {
        final int id = contexto.getUsuarioId();
        contexto.executar(() -> contexto.usuarios().consultarProgresso(id), this::exibirResumo,
                e -> erro(Mensagens.de(e)));
    }

    private void exibirResumo(ProgressoUsuario p) {
        contexto.atualizarNomeUsuario(p.getNome());
        nomeEstudante.setText(Formulario.quebrar(Aviso.escapar(p.getNome()), 190));
        nivel.setText("Nível " + p.getNivel());
        int noNivel = p.getXpTotal() - p.getXpInicioNivel();
        final int necessario = p.getLimiteXpProximoNivel() - p.getXpInicioNivel();
        Movimento.contar(textoXp, noNivel, v -> v + " / " + necessario + " XP");
        barraXp.definir(noNivel, necessario, p.getXpFaltante() + " XP para o nível " + (p.getNivel() + 1));
        Movimento.contar(textoEnergia, p.getEnergiaAtual(), v -> "Energia " + v);
        barraEnergia.definirCor(Tema.corEnergia(p.getEnergiaAtual()));
        barraEnergia.definir(p.getEnergiaAtual(), 100, "Energia " + p.getEnergiaAtual() + " de 100");
    }

    /** Impede sair/trocar com uma sessão de foco em andamento sem confirmação. */
    private boolean podeSair(String acao) {
        if (!foco.emAndamento()) {
            return true;
        }
        boolean sair = Dialogo.confirmar(janela, acao,
                "Há uma sessão de foco em andamento. Se continuar, o tempo desta sessão não será registrado.",
                "Descartar sessão e continuar", true);
        if (sair) {
            foco.descartar();
        }
        return sair;
    }

    /** Após excluir o perfil, volta à tela de entrada. */
    public void perfilExcluido(String nome) {
        foco.descartar();
        janela.dispose();
        aoTrocarEstudante.accept("Perfil de " + nome + " excluído.");
    }

    private void trocarEstudante() {
        if (podeSair("Trocar de estudante")) {
            janela.dispose();
            aoTrocarEstudante.accept(null);
        }
    }

    private void registrarAtalhos(JComponent raiz) {
        Tela[] telas = Tela.values();
        for (int i = 0; i < telas.length; i++) {
            final Tela tela = telas[i];
            raiz.registerKeyboardAction(e -> irPara(tela),
                    KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, InputEvent.CTRL_DOWN_MASK),
                    JComponent.WHEN_IN_FOCUSED_WINDOW);
        }
    }

    private JPanel barraLateral() {
        JPanel lateral = new JPanel(new BorderLayout());
        lateral.setBackground(Tema.LATERAL);
        lateral.setPreferredSize(new Dimension(236, 0));
        lateral.setBorder(BorderFactory.createEmptyBorder(22, 14, 18, 14));

        JPanel topo = navegacao;
        topo.setOpaque(false);
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
        JLabel logo = new JLabel(Marca.logotipoHtml(true, 19), Marca.simbolo(30), SwingConstants.LEFT);
        logo.setIconTextGap(10);
        logo.setBorder(BorderFactory.createEmptyBorder(0, 8, 26, 0));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        topo.add(logo);
        int indice = 1;
        for (Tela tela : Tela.values()) {
            ItemNavegacao item = new ItemNavegacao(tela.titulo, tela.figura);
            item.setToolTipText(tela.titulo + " (Ctrl+" + indice++ + ")");
            item.addActionListener(e -> irPara(tela));
            itens.put(tela, item);
            topo.add(item);
            topo.add(Box.createVerticalStrut(2));
        }
        lateral.add(topo, BorderLayout.NORTH);

        JPanel resumo = new JPanel();
        resumo.setOpaque(false);
        resumo.setLayout(new BoxLayout(resumo, BoxLayout.Y_AXIS));
        resumo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(0x2C504B)),
                BorderFactory.createEmptyBorder(16, 8, 0, 8)));
        nomeEstudante.setFont(Tema.subtitulo());
        nomeEstudante.setForeground(Tema.LATERAL_TEXTO);
        nivel.setFont(Tema.rotulo());
        nivel.setForeground(new java.awt.Color(0xE8B54D));
        for (JLabel l : new JLabel[] {textoXp, textoEnergia}) {
            l.setFont(Tema.pequena());
            l.setForeground(Tema.LATERAL_SECUNDARIO);
        }
        Component[] partes = {nomeEstudante, nivel, Box.createVerticalStrut(10), textoXp, Box.createVerticalStrut(4),
            barraXp, Box.createVerticalStrut(10), textoEnergia, Box.createVerticalStrut(4), barraEnergia,
            Box.createVerticalStrut(14)};
        for (Component parte : partes) {
            if (parte instanceof JComponent) {
                ((JComponent) parte).setAlignmentX(Component.LEFT_ALIGNMENT);
            }
            resumo.add(parte);
        }
        barraXp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
        barraEnergia.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
        ItemNavegacao trocar = new ItemNavegacao("Trocar estudante", Icones.Figura.TROCAR);
        trocar.addActionListener(e -> trocarEstudante());
        trocar.setAlignmentX(Component.LEFT_ALIGNMENT);
        resumo.add(trocar);
        lateral.add(resumo, BorderLayout.SOUTH);
        return lateral;
    }

    /**
     * Coluna de navegação que desenha a pílula da tela ativa e a faz deslizar
     * até o item escolhido, com um marcador âmbar à esquerda.
     */
    private static class NavegacaoLateral extends JPanel {
        private static final long serialVersionUID = 1L;
        private double y = -1;
        private double altura;
        private javax.swing.Timer animacao;
        private JButton alvo;

        void moverPara(final JButton item) {
            alvo = item;
            if (item == null) {
                return;
            }
            if (animacao != null) {
                animacao.stop();
            }
            if (y < 0 || item.getHeight() == 0) {
                // Primeira exibição (ou ainda sem layout): posiciona no próximo desenho.
                y = -1;
                repaint();
                return;
            }
            final double de = y;
            animacao = Movimento.animar(260, t -> {
                y = de + (alvo.getY() - de) * Movimento.elastico(t);
                repaint();
            }, null);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (alvo == null || alvo.getHeight() == 0) {
                return;
            }
            if (y < 0 || (animacao == null || !animacao.isRunning()) && y != alvo.getY()) {
                y = alvo.getY();
            }
            altura = alvo.getHeight();
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Tema.LATERAL_ATIVO);
            g2.fillRoundRect(alvo.getX(), (int) Math.round(y), alvo.getWidth(), (int) altura, 10, 10);
            g2.setColor(new java.awt.Color(0xE8B54D));
            g2.fillRoundRect(alvo.getX(), (int) Math.round(y) + 10, 3, (int) altura - 20, 3, 3);
            g2.dispose();
        }
    }

    /** Item da navegação lateral, com ícone de linha e marcador da tela ativa. */
    private static class ItemNavegacao extends JButton {
        private static final long serialVersionUID = 1L;
        private final Icones.Figura figura;
        private boolean ativo;

        ItemNavegacao(String texto, Icones.Figura figura) {
            super(texto);
            this.figura = figura;
            setHorizontalAlignment(SwingConstants.LEFT);
            setIconTextGap(12);
            setFont(Tema.corpo().deriveFont(14.5f));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            definirAtivo(false);
        }

        void definirAtivo(boolean ativo) {
            this.ativo = ativo;
            setForeground(ativo ? Tema.LATERAL_TEXTO : Tema.LATERAL_SECUNDARIO);
            setIcon(Icones.de(figura, ativo ? new java.awt.Color(0xE8B54D) : Tema.LATERAL_SECUNDARIO));
            getAccessibleContext().setAccessibleDescription(ativo ? "Tela atual" : null);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            // O fundo do item ativo é a pílula deslizante desenhada pela NavegacaoLateral.
            if (!ativo && (getModel().isRollover() || isFocusOwner())) {
                g2.setColor(new java.awt.Color(0x1B3B37));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            if (isFocusOwner()) {
                g2.setColor(new java.awt.Color(0xE8B54D));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }
            g2.dispose();
            if (!ativo && getModel().isRollover()) {
                setForeground(Tema.LATERAL_TEXTO);
            } else if (!ativo) {
                setForeground(Tema.LATERAL_SECUNDARIO);
            }
            super.paintComponent(g);
        }
    }
}
