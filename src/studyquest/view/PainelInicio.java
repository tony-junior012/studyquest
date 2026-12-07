package studyquest.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import studyquest.controller.ProgressoUsuario;
import studyquest.model.MotorGamificacao;
import studyquest.model.SessaoFoco;
import studyquest.model.Status;
import studyquest.model.Tarefa;
import studyquest.view.componentes.BarraProgresso;
import studyquest.view.componentes.Botao;
import studyquest.view.componentes.EstadoLista;
import studyquest.view.componentes.Formulario;
import studyquest.view.componentes.Movimento;
import studyquest.view.componentes.PainelRolavel;
import studyquest.view.componentes.PainelTransicao;

/**
 * Painel inicial: progresso (nível, XP, Energia), situação das missões,
 * próximas entregas e foco dos últimos 7 dias. Tudo vem do banco.
 */
public class PainelInicio {

    private static final int MAX_ENTREGAS = 5;
    private static final int MAX_SESSOES = 5;

    private final ContextoApp contexto;
    private final JanelaPrincipal janela;
    private final JPanel painel = new JPanel(new BorderLayout(0, 20));
    private final JLabel saudacao = Formulario.titulo("", Tema.titulo());
    private final EstadoLista estado;
    private final JPanel corpo = new PainelRolavel(null);

    // Progresso
    private final JLabel nivel = numero(Tema.TEXTO);
    private final JLabel detalheXp = Formulario.secundario(" ");
    private final BarraProgresso barraXp = new BarraProgresso(Tema.XP, Tema.XP_SUAVE, 8);
    private final JLabel energia = numero(Tema.TEXTO);
    private final JLabel detalheEnergia = Formulario.secundario(" ");
    private final BarraProgresso barraEnergia = new BarraProgresso(Tema.ENERGIA_ALTA, Tema.LINHA, 8);
    private final JLabel minutosFoco = numero(Tema.TEXTO);
    private final JLabel detalheFoco = Formulario.secundario(" ");

    // Situação
    private final JLabel pendentes = numero(Tema.MARCA);
    private final JLabel atrasadas = numero(Tema.PERIGO);
    private final JLabel concluidas = numero(Tema.SUCESSO);

    private final JPanel listaEntregas = coluna();
    // Áreas que surgem em sequência ao abrir o Painel.
    private final PainelTransicao areaProgresso = new PainelTransicao(new BorderLayout());
    private final PainelTransicao areaEntregas = new PainelTransicao(new BorderLayout());
    private final PainelTransicao areaFoco = new PainelTransicao(new BorderLayout());
    private final JPanel listaSessoes = coluna();

    public PainelInicio(ContextoApp contexto, JanelaPrincipal janela) {
        this.contexto = contexto;
        this.janela = janela;
        painel.setOpaque(false);

        Botao nova = new Botao("Nova missão", Botao.Estilo.PRIMARIO);
        nova.addActionListener(e -> janela.novaMissao());
        JPanel cabecalho = new JPanel(new BorderLayout(16, 0));
        cabecalho.setOpaque(false);
        JPanel textos = new JPanel(new BorderLayout(0, 4));
        textos.setOpaque(false);
        textos.add(saudacao, BorderLayout.NORTH);
        JLabel sub = Formulario.secundario("Seu progresso, o que vence primeiro e quanto você focou nesta semana.");
        sub.setFont(Tema.corpo());
        textos.add(sub, BorderLayout.CENTER);
        cabecalho.add(textos, BorderLayout.CENTER);
        // O botão mantém a altura padrão (BorderLayout esticaria até a altura dos textos).
        JPanel acoes = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 0, 0));
        acoes.setOpaque(false);
        acoes.add(nova);
        cabecalho.add(acoes, BorderLayout.EAST);
        painel.add(cabecalho, BorderLayout.NORTH);

        corpo.setLayout(new BoxLayout(corpo, BoxLayout.Y_AXIS));
        montarCorpo();
        corpo.setOpaque(false);
        JScrollPane rolagem = new JScrollPane(corpo, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        rolagem.getVerticalScrollBar().setUnitIncrement(16);
        estado = new EstadoLista(rolagem);
        painel.add(estado.getPainel(), BorderLayout.CENTER);
    }

    public JPanel getPainel() {
        return painel;
    }

    /** Atualiza atrasos e busca todos os dados do painel em uma ida ao banco. */
    public void recarregar() {
        saudacao.setText("Olá, " + contexto.getUsuarioNome());
        estado.mostrarCarregando();
        final int usuarioId = contexto.getUsuarioId();
        contexto.executar(() -> {
            LocalDateTime agora = LocalDateTime.now();
            Dados d = new Dados();
            d.agora = agora;
            d.statusAlterados = contexto.tarefas().atualizarStatusDasTarefas(usuarioId, agora);
            d.progresso = contexto.usuarios().consultarProgresso(usuarioId);
            d.tarefas = contexto.tarefas().listarPorUsuario(usuarioId);
            d.sessoes = contexto.sessoes().listarPorUsuarioEPeriodo(usuarioId,
                    agora.toLocalDate().minusDays(6).atStartOfDay(), agora.plusMinutes(1));
            return d;
        }, this::exibir, erro -> {
            Botao tentar = new Botao("Tentar novamente", Botao.Estilo.SECUNDARIO);
            tentar.addActionListener(e -> recarregar());
            estado.mostrarErro(Mensagens.de(erro), tentar);
        });
    }

    private void exibir(Dados d) {
        ProgressoUsuario p = d.progresso;
        contexto.atualizarNomeUsuario(p.getNome());
        saudacao.setText("Olá, " + p.getNome());

        int noNivel = p.getXpTotal() - p.getXpInicioNivel();
        int necessario = p.getLimiteXpProximoNivel() - p.getXpInicioNivel();
        Movimento.contar(nivel, p.getNivel(), v -> "Nível " + v);
        detalheXp.setText(Formulario.quebrar(p.getXpTotal() + " XP no total · faltam " + p.getXpFaltante()
                + " XP para o nível " + (p.getNivel() + 1), 220));
        barraXp.definir(noNivel, necessario, noNivel + " de " + necessario + " XP neste nível");

        Movimento.contar(energia, p.getEnergiaAtual(), String::valueOf);
        energia.setForeground(Tema.corEnergia(p.getEnergiaAtual()));
        barraEnergia.definirCor(Tema.corEnergia(p.getEnergiaAtual()));
        barraEnergia.definir(p.getEnergiaAtual(), 100, "Energia " + p.getEnergiaAtual() + " de 100");
        detalheEnergia.setText(Formulario.quebrar(textoEnergia(p.getEnergiaAtual()), 220));

        int totalMin = 0;
        for (SessaoFoco s : d.sessoes) {
            totalMin += s.getDuracaoMinutos();
        }
        Movimento.contar(minutosFoco, totalMin, Mensagens::minutos);
        detalheFoco.setText(d.sessoes.size() + (d.sessoes.size() == 1 ? " sessão" : " sessões")
                + " nos últimos 7 dias");

        int nPend = 0;
        int nAtr = 0;
        int nConc = 0;
        List<Tarefa> abertas = new ArrayList<>();
        for (Tarefa t : d.tarefas) {
            if (t.getStatus() == Status.PENDENTE) {
                nPend++;
            } else if (t.getStatus() == Status.ATRASADA) {
                nAtr++;
            } else {
                nConc++;
            }
            if (!t.estaConcluida()) {
                abertas.add(t);
            }
        }
        Movimento.contar(pendentes, nPend, String::valueOf);
        Movimento.contar(atrasadas, nAtr, String::valueOf);
        Movimento.contar(concluidas, nConc, String::valueOf);

        preencherEntregas(abertas, d.agora);
        preencherSessoes(d.sessoes);
        estado.mostrarConteudo();
        areaProgresso.entrar(0);
        areaEntregas.entrar(90);
        areaFoco.entrar(170);
        if (d.statusAlterados > 0) {
            janela.informacao(d.statusAlterados == 1
                    ? "1 missão passou do prazo e agora aparece como Atrasada."
                    : d.statusAlterados + " missões tiveram o status atualizado conforme o prazo.");
        }
        painel.revalidate();
        painel.repaint();
    }

    private static String textoEnergia(int valor) {
        if (valor >= 60) {
            return "Boa reserva. Lazer concluído recupera +" + MotorGamificacao.ENERGIA_LAZER + ".";
        }
        if (valor >= 30) {
            return "Atenção: estudos entregues com atraso custam " + MotorGamificacao.ENERGIA_ESTUDO_ATRASADO + ".";
        }
        return "Energia baixa. Uma missão de Lazer recupera +" + MotorGamificacao.ENERGIA_LAZER + ".";
    }

    private void preencherEntregas(List<Tarefa> abertas, LocalDateTime agora) {
        listaEntregas.removeAll();
        if (abertas.isEmpty()) {
            listaEntregas.add(mensagemVazia("Nenhuma missão em aberto. Crie uma para planejar a semana."));
            return;
        }
        // listarPorUsuario já vem ordenado pelo prazo.
        int n = Math.min(MAX_ENTREGAS, abertas.size());
        for (int i = 0; i < n; i++) {
            final Tarefa t = abertas.get(i);
            LinhaClicavel linha = new LinhaClicavel(() -> janela.abrirMissao(t.getId()), 120 + i * 55);
            linha.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(i == 0 ? 0 : 1, 0, 0, 0, Tema.LINHA),
                    BorderFactory.createEmptyBorder(8, 8, 8, 8)));
            linha.setToolTipText("Abrir \"" + t.getTitulo() + "\" em Missões");
            linha.getAccessibleContext().setAccessibleName(t.getTitulo() + ", "
                    + Mensagens.prazoRelativo(t.getDataLimite(), agora) + ". Enter abre em Missões.");
            JLabel titulo = new JLabel(t.getTitulo());
            titulo.setFont(Tema.corpo().deriveFont(java.awt.Font.BOLD));
            titulo.setForeground(Tema.TEXTO);
            String origem = t.getDisciplina() != null ? t.getDisciplina().getNome() : "Lazer";
            JPanel textos = new JPanel(new BorderLayout(0, 2));
            textos.setOpaque(false);
            textos.add(titulo, BorderLayout.NORTH);
            textos.add(Formulario.secundario(origem + " · dificuldade " + t.getDificuldadeValor()), BorderLayout.SOUTH);
            JLabel prazo = new JLabel(Mensagens.prazoRelativo(t.getDataLimite(), agora), SwingConstants.RIGHT);
            prazo.setFont(Tema.rotulo());
            prazo.setForeground(t.getStatus() == Status.ATRASADA ? Tema.PERIGO : Tema.TEXTO_SECUNDARIO);
            prazo.setToolTipText("Prazo: " + t.getDataLimite().format(Mensagens.DATA_HORA));
            linha.add(textos, BorderLayout.CENTER);
            linha.add(prazo, BorderLayout.EAST);
            listaEntregas.add(linha);
        }
        if (abertas.size() > n) {
            listaEntregas.add(Formulario.secundario("+ " + (abertas.size() - n) + " em aberto na tela Missões"));
        }
    }

    private void preencherSessoes(List<SessaoFoco> sessoes) {
        listaSessoes.removeAll();
        if (sessoes.isEmpty()) {
            listaSessoes.add(mensagemVazia("Nenhuma sessão nos últimos 7 dias. Use o Modo Foco para registrar uma."));
            return;
        }
        int n = Math.min(MAX_SESSOES, sessoes.size());
        for (int i = 0; i < n; i++) {
            SessaoFoco s = sessoes.get(i);
            JPanel linha = new JPanel(new BorderLayout(12, 0));
            linha.setOpaque(false);
            linha.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(i == 0 ? 0 : 1, 0, 0, 0, Tema.LINHA),
                    BorderFactory.createEmptyBorder(8, 0, 8, 0)));
            JLabel titulo = new JLabel(s.getTarefa().getTitulo());
            titulo.setFont(Tema.corpo());
            titulo.setForeground(Tema.TEXTO);
            JPanel textos = new JPanel(new BorderLayout(0, 2));
            textos.setOpaque(false);
            textos.add(titulo, BorderLayout.NORTH);
            textos.add(Formulario.secundario(s.getDataHoraInicio().format(Mensagens.DATA_HORA)), BorderLayout.SOUTH);
            JLabel duracao = new JLabel(Mensagens.minutos(s.getDuracaoMinutos()), SwingConstants.RIGHT);
            duracao.setFont(Tema.rotulo());
            duracao.setForeground(Tema.MARCA);
            linha.add(textos, BorderLayout.CENTER);
            linha.add(duracao, BorderLayout.EAST);
            listaSessoes.add(linha);
        }
    }

    private void montarCorpo() {
        // Faixa de progresso: três medidas em uma única superfície, separadas por divisórias.
        JPanel progresso = new JPanel(new GridLayout(1, 3));
        progresso.setBackground(Tema.SUPERFICIE);
        progresso.setBorder(BorderFactory.createLineBorder(Tema.LINHA));
        progresso.add(medida("Nível e XP", nivel, barraXp, detalheXp, false));
        progresso.add(medida("Energia", energia, barraEnergia, detalheEnergia, true));
        progresso.add(medida("Foco (7 dias)", minutosFoco, null, detalheFoco, true));

        JPanel situacao = new JPanel(new GridLayout(1, 3, 0, 0));
        situacao.setOpaque(false);
        situacao.add(contador("Pendentes", pendentes));
        situacao.add(contador("Atrasadas", atrasadas));
        situacao.add(contador("Concluídas", concluidas));

        Botao verMissoes = new Botao("Ver todas", Botao.Estilo.DISCRETO);
        verMissoes.addActionListener(e -> janela.irPara(JanelaPrincipal.Tela.MISSOES));
        JPanel entregas = secao("Próximas entregas", verMissoes, listaEntregas);
        entregas.add(situacao, BorderLayout.SOUTH);
        situacao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.LINHA),
                BorderFactory.createEmptyBorder(12, 0, 0, 0)));

        Botao abrirFoco = new Botao("Abrir Modo Foco", Botao.Estilo.DISCRETO);
        abrirFoco.addActionListener(e -> janela.irPara(JanelaPrincipal.Tela.FOCO));
        JPanel foco = secao("Foco recente", abrirFoco, listaSessoes);

        // Coluna única que acompanha a largura da janela; a linha de baixo divide o espaço em duas.
        JPanel linha = new JPanel(new GridLayout(1, 2, 16, 0));
        linha.setOpaque(false);
        areaProgresso.add(progresso);
        areaEntregas.add(entregas);
        areaFoco.add(foco);
        linha.add(areaEntregas);
        linha.add(areaFoco);
        areaProgresso.setAlignmentX(Component.LEFT_ALIGNMENT);
        linha.setAlignmentX(Component.LEFT_ALIGNMENT);
        corpo.add(areaProgresso);
        corpo.add(Box.createVerticalStrut(16));
        corpo.add(linha);
    }

    private static JPanel medida(String rotulo, JLabel valor, BarraProgresso barra, JLabel detalhe, boolean divisoria) {
        JPanel p = coluna();
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, divisoria ? 1 : 0, 0, 0, Tema.LINHA),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)));
        JLabel r = Formulario.secundario(rotulo.toUpperCase());
        r.setFont(Tema.rotulo().deriveFont(11.5f));
        add(p, r);
        p.add(Box.createVerticalStrut(6));
        add(p, valor);
        p.add(Box.createVerticalStrut(10));
        if (barra != null) {
            barra.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
            add(p, barra);
        } else {
            p.add(Box.createVerticalStrut(8));
        }
        p.add(Box.createVerticalStrut(8));
        detalhe.setText(" ");
        add(p, detalhe);
        return p;
    }

    private static JPanel contador(String rotulo, JLabel valor) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        valor.setFont(Tema.numero().deriveFont(20f));
        p.add(valor, BorderLayout.WEST);
        JLabel r = Formulario.secundario(rotulo);
        r.setFont(Tema.corpo());
        p.add(r, BorderLayout.CENTER);
        return p;
    }

    private static JPanel secao(String titulo, Botao acao, JComponent lista) {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(Tema.SUPERFICIE);
        p.setBorder(Formulario.bordaSuperficie());
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(Formulario.titulo(titulo, Tema.subtitulo()), BorderLayout.WEST);
        topo.add(acao, BorderLayout.EAST);
        p.add(topo, BorderLayout.NORTH);
        p.add(lista, BorderLayout.CENTER);
        return p;
    }

    private static JComponent mensagemVazia(String texto) {
        JComponent p = Formulario.paragrafo(texto);
        p.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    private static JLabel numero(Color cor) {
        JLabel l = new JLabel(" ");
        l.setFont(Tema.numero());
        l.setForeground(cor);
        return l;
    }

    private static JPanel coluna() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    private static void add(JPanel p, JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(c);
    }

    /**
     * Linha de entrega clicável: realce suave ao passar o mouse, foco pelo
     * teclado (Enter abre) e entrada com esmaecimento escalonado.
     */
    private static class LinhaClicavel extends JPanel {
        private static final long serialVersionUID = 1L;
        private double sobre;
        private float entrada;
        private javax.swing.Timer animacao;

        LinhaClicavel(final Runnable abrir, int atrasoEntrada) {
            super(new BorderLayout(12, 2));
            setOpaque(false);
            setFocusable(true);
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    animarSobre(1);
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    if (!contains(e.getPoint())) {
                        animarSobre(0);
                    }
                }

                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    abrir.run();
                }
            });
            addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) {
                    animarSobre(1);
                }

                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    animarSobre(0);
                }
            });
            getInputMap().put(javax.swing.KeyStroke.getKeyStroke("ENTER"), "abrir");
            getInputMap().put(javax.swing.KeyStroke.getKeyStroke("SPACE"), "abrir");
            getActionMap().put("abrir", new javax.swing.AbstractAction() {
                private static final long serialVersionUID = 1L;

                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    abrir.run();
                }
            });
            Movimento.animarDepois(atrasoEntrada, 260, t -> {
                entrada = (float) t;
                repaint();
            }, null);
        }

        private void animarSobre(final double ate) {
            if (animacao != null) {
                animacao.stop();
            }
            final double de = sobre;
            animacao = Movimento.animar(140, t -> {
                sobre = de + (ate - de) * t;
                repaint();
            }, null);
        }

        @Override
        public javax.accessibility.AccessibleContext getAccessibleContext() {
            if (accessibleContext == null) {
                accessibleContext = new AccessibleJPanel() {
                    private static final long serialVersionUID = 1L;

                    @Override
                    public javax.accessibility.AccessibleRole getAccessibleRole() {
                        return javax.accessibility.AccessibleRole.PUSH_BUTTON;
                    }
                };
            }
            return accessibleContext;
        }

        @Override
        public void paint(java.awt.Graphics g) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            if (entrada < 1f) {
                g2.setComposite(java.awt.AlphaComposite.SrcOver.derive(Math.max(0f, entrada)));
                g2.translate(Math.round(10 * (1 - entrada)), 0); // desliza da direita
            }
            super.paint(g2);
            g2.dispose();
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            if (sobre > 0) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(Tema.MARCA_SUAVE.getRed(), Tema.MARCA_SUAVE.getGreen(), Tema.MARCA_SUAVE.getBlue(),
                        (int) (255 * sobre)));
                g2.fillRoundRect(0, 2, getWidth(), getHeight() - 3, 10, 10);
                if (isFocusOwner()) {
                    g2.setColor(Tema.MARCA);
                    g2.drawRoundRect(0, 2, getWidth() - 1, getHeight() - 4, 10, 10);
                }
                g2.dispose();
            }
        }
    }

    /** Dados carregados juntos na thread do banco. */
    private static class Dados {
        LocalDateTime agora;
        int statusAlterados;
        ProgressoUsuario progresso;
        List<Tarefa> tarefas;
        List<SessaoFoco> sessoes;
    }
}
