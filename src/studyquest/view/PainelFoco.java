package studyquest.view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.geom.Arc2D;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.Timer;
import javax.swing.table.AbstractTableModel;
import studyquest.model.MotorGamificacao;
import studyquest.model.SessaoFoco;
import studyquest.model.Tarefa;
import studyquest.view.componentes.BordaCampo;
import studyquest.view.componentes.Botao;
import studyquest.view.componentes.CampoData;
import studyquest.view.componentes.Dialogo;
import studyquest.view.componentes.EstadoLista;
import studyquest.view.componentes.Formulario;
import studyquest.view.componentes.Tabelas;

/**
 * Modo Foco (Pomodoro): contagem regressiva vinculada a uma missão em aberto.
 * Ao terminar, a sessão é gravada e convertida em XP. O histórico consulta as
 * sessões do estudante no período escolhido.
 */
public class PainelFoco {

    /** Atalhos de período: rótulo e quantos dias antes de hoje começa. */
    private static final String[] ATALHOS = {"Hoje", "7 dias", "30 dias"};
    private static final int[] DIAS_ATALHO = {0, 6, 29};

    private final ContextoApp contexto;
    private final JanelaPrincipal janela;
    private final JPanel painel = new JPanel(new BorderLayout(0, 16));
    private final CronometroPomodoro cronometro = new CronometroPomodoro();
    // 100 ms: o anel avança de forma contínua; o tempo exibido vem sempre do relógio do cronômetro.
    private final Timer tique = new Timer(100, e -> aoTique());

    private final JComboBox<Tarefa> missao = new JComboBox<>();
    private final JLabel erroMissao;
    private final JSpinner duracao = new JSpinner(new SpinnerNumberModel(
            SessaoFoco.DURACAO_POMODORO_MINUTOS, 1, SessaoFoco.DURACAO_MAXIMA_MINUTOS, 5));
    private final Mostrador mostrador = new Mostrador();
    private final JLabel dica = Formulario.secundario(" ");
    private final Botao iniciar = new Botao("Iniciar foco", Botao.Estilo.PRIMARIO);
    private final Botao pausar = new Botao("Pausar", Botao.Estilo.SECUNDARIO);
    private final Botao encerrar = new Botao("Encerrar", Botao.Estilo.SECUNDARIO);

    private final CampoData dataInicial = new CampoData("Data inicial do histórico");
    private final CampoData dataFinal = new CampoData("Data final do histórico");
    private final JLabel erroPeriodo = Formulario.secundario(" ");
    private final Botao[] atalhos = new Botao[ATALHOS.length];
    private final ModeloSessoes modelo = new ModeloSessoes();
    private final JTable tabela = new JTable(modelo);
    private final EstadoLista estadoHistorico;
    private final JLabel totalPeriodo = Formulario.secundario(" ");
    private boolean gravando;
    /** 0 = rodando (teal), 1 = pausado (cinza): a cor do anel transita entre os dois. */
    private double tomPausa;
    private double alvoTomPausa;
    private Timer animTom;

    public PainelFoco(ContextoApp contexto, JanelaPrincipal janela) {
        this.contexto = contexto;
        this.janela = janela;
        painel.setOpaque(false);
        painel.add(Formulario.cabecalho("Modo Foco",
                "Escolha uma missão e concentre-se. Cada minuto concluído vale "
                        + MotorGamificacao.XP_POR_MINUTO_FOCO + " XP."), BorderLayout.NORTH);

        // --- Sessão ---
        missao.setFont(Tema.corpo());
        missao.setRenderer(new RenderizadorMissao());
        missao.getAccessibleContext().setAccessibleName("Missão da sessão de foco");
        // Nomes longos de missão não podem alargar a coluna e espremer o histórico.
        Dimension tamanhoMissao = new Dimension(200, missao.getPreferredSize().height);
        missao.setPreferredSize(tamanhoMissao);
        missao.setMinimumSize(tamanhoMissao);
        duracao.setFont(Tema.corpo());
        BordaCampo.aplicar(duracao);
        duracao.addChangeListener(e -> mostrador.repaint());
        ((JSpinner.DefaultEditor) duracao.getEditor()).getTextField().setHorizontalAlignment(javax.swing.JTextField.LEFT);
        duracao.getAccessibleContext().setAccessibleName("Duração em minutos");
        JPanel linhaDuracao = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        linhaDuracao.setOpaque(false);
        duracao.setPreferredSize(new Dimension(90, 36));
        linhaDuracao.add(duracao);
        for (final int minutos : new int[] {25, 50}) {
            Botao atalho = new Botao(minutos + " min", Botao.Estilo.DISCRETO);
            atalho.addActionListener(e -> duracao.setValue(minutos));
            atalho.setToolTipText("Definir " + minutos + " minutos");
            linhaDuracao.add(atalho);
        }
        // Em janelas baixas a linha não pode encolher a ponto de cortar o seletor.
        linhaDuracao.setMinimumSize(linhaDuracao.getPreferredSize());

        Formulario f = new Formulario();
        erroMissao = f.adicionar("Missão", true, missao, null);
        f.adicionar("Duração (minutos)", true, linhaDuracao, "De 1 a " + SessaoFoco.DURACAO_MAXIMA_MINUTOS + " minutos.");

        iniciar.addActionListener(e -> iniciar());
        pausar.addActionListener(e -> pausarOuRetomar());
        encerrar.addActionListener(e -> encerrarAntes());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        botoes.setOpaque(false);
        botoes.add(iniciar);
        botoes.add(pausar);
        botoes.add(encerrar);
        dica.setHorizontalAlignment(JLabel.CENTER);

        JPanel sessao = superficie();
        sessao.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridy = 0;
        sessao.add(Formulario.titulo("Sessão", Tema.subtitulo()), c);
        c.gridy = 1;
        c.insets = new Insets(12, 0, 0, 0);
        sessao.add(f.getPainel(), c);
        c.gridy = 2;
        c.fill = GridBagConstraints.NONE;
        c.insets = new Insets(8, 0, 0, 0);
        sessao.add(mostrador, c);
        c.gridy = 3;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 0, 0, 0);
        sessao.add(dica, c);
        c.gridy = 4;
        c.insets = new Insets(14, 0, 0, 0);
        sessao.add(botoes, c);
        c.gridy = 5;
        c.weighty = 1;
        sessao.add(javax.swing.Box.createVerticalGlue(), c);

        // --- Histórico ---
        dataInicial.setData(LocalDate.now().minusDays(DIAS_ATALHO[1]));
        dataFinal.setData(LocalDate.now());
        dataInicial.aoMudar(this::carregarHistorico);
        dataFinal.aoMudar(this::carregarHistorico);
        erroPeriodo.setForeground(Tema.PERIGO);
        JComponent rolagem = Tabelas.estilizar(tabela);
        int[] larguras = {130, 220, 150, 80};
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
        tabela.getAccessibleContext().setAccessibleName("Histórico de sessões de foco");
        estadoHistorico = new EstadoLista(rolagem);

        JPanel historico = superficie();
        historico.setLayout(new BorderLayout(0, 12));
        JPanel topo = new JPanel(new BorderLayout(12, 0));
        topo.setOpaque(false);
        topo.add(Formulario.titulo("Histórico", Tema.subtitulo()), BorderLayout.WEST);
        JPanel botoesAtalho = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        botoesAtalho.setOpaque(false);
        for (int i = 0; i < ATALHOS.length; i++) {
            final int dias = DIAS_ATALHO[i];
            atalhos[i] = new Botao(ATALHOS[i], Botao.Estilo.DISCRETO);
            atalhos[i].setToolTipText(dias == 0 ? "Só as sessões de hoje" : "Os últimos " + (dias + 1) + " dias, incluindo hoje");
            atalhos[i].addActionListener(e -> aplicarAtalho(dias));
            botoesAtalho.add(atalhos[i]);
        }
        topo.add(botoesAtalho, BorderLayout.EAST);

        // Período: duas datas de calendário (início e fim inclusivos).
        JPanel linhaPeriodo = new JPanel(new GridBagLayout());
        linhaPeriodo.setOpaque(false);
        GridBagConstraints p = new GridBagConstraints();
        p.gridy = 0;
        p.anchor = GridBagConstraints.WEST;
        JLabel rotuloDe = rotuloPeriodo("De", dataInicial);
        linhaPeriodo.add(rotuloDe, p);
        p.insets = new Insets(0, 8, 0, 0);
        p.fill = GridBagConstraints.HORIZONTAL;
        p.weightx = 1;
        linhaPeriodo.add(dataInicial, p);
        p.weightx = 0;
        p.fill = GridBagConstraints.NONE;
        p.insets = new Insets(0, 12, 0, 0);
        linhaPeriodo.add(rotuloPeriodo("até", dataFinal), p);
        p.insets = new Insets(0, 8, 0, 0);
        p.fill = GridBagConstraints.HORIZONTAL;
        p.weightx = 1;
        linhaPeriodo.add(dataFinal, p);
        p.gridy = 1;
        p.gridx = 0;
        p.gridwidth = 4;
        p.insets = new Insets(4, 0, 0, 0);
        linhaPeriodo.add(erroPeriodo, p);

        JPanel norteHistorico = new JPanel(new BorderLayout(0, 10));
        norteHistorico.setOpaque(false);
        norteHistorico.add(topo, BorderLayout.NORTH);
        norteHistorico.add(linhaPeriodo, BorderLayout.CENTER);
        historico.add(norteHistorico, BorderLayout.NORTH);
        historico.add(estadoHistorico.getPainel(), BorderLayout.CENTER);
        historico.add(totalPeriodo, BorderLayout.SOUTH);

        JPanel corpo = new JPanel(new GridBagLayout());
        corpo.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 0;
        g.fill = GridBagConstraints.BOTH;
        g.weighty = 1;
        g.gridx = 0;
        g.weightx = 0.42;
        g.insets = new Insets(0, 0, 0, 8);
        corpo.add(sessao, g);
        g.gridx = 1;
        g.weightx = 0.58;
        g.insets = new Insets(0, 8, 0, 0);
        corpo.add(historico, g);
        // A soma cabe na menor janela permitida (1100 px de largura).
        sessao.setPreferredSize(new Dimension(360, 10));
        historico.setPreferredSize(new Dimension(430, 10));
        painel.add(corpo, BorderLayout.CENTER);
        atualizarControles();
    }

    public JPanel getPainel() {
        return painel;
    }

    /** Há uma contagem iniciada (rodando ou pausada)? */
    public boolean emAndamento() {
        return cronometro.emAndamento();
    }

    /** Descarta a sessão atual sem registrar (ao sair ou trocar de estudante). */
    public void descartar() {
        tique.stop();
        cronometro.parar();
        atualizarControles();
    }

    /** Recarrega as missões em aberto e o histórico. Não interfere numa sessão em andamento. */
    public void recarregar() {
        if (!cronometro.emAndamento()) {
            carregarMissoes();
        }
        carregarHistorico();
    }

    private void carregarMissoes() {
        final int usuarioId = contexto.getUsuarioId();
        final Tarefa anterior = (Tarefa) missao.getSelectedItem();
        contexto.executar(() -> {
            contexto.tarefas().atualizarStatusDasTarefas(usuarioId, LocalDateTime.now());
            List<Tarefa> abertas = new ArrayList<>();
            for (Tarefa t : contexto.tarefas().listarPorUsuario(usuarioId)) {
                if (!t.estaConcluida()) {
                    abertas.add(t);
                }
            }
            return abertas;
        }, abertas -> {
            missao.removeAllItems();
            for (Tarefa t : abertas) {
                missao.addItem(t);
                if (anterior != null && anterior.getId().equals(t.getId())) {
                    missao.setSelectedItem(t);
                }
            }
            Formulario.erro(missao, erroMissao, abertas.isEmpty()
                    ? "Nenhuma missão em aberto. Crie uma em Missões para focar nela." : null);
            atualizarControles();
        }, erro -> janela.erro(Mensagens.de(erro)));
    }

    private static JLabel rotuloPeriodo(String texto, CampoData campo) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(Tema.rotulo());
        rotulo.setForeground(Tema.TEXTO_SECUNDARIO);
        rotulo.setLabelFor(campo.getCampoTexto());
        return rotulo;
    }

    private void aplicarAtalho(int dias) {
        dataInicial.setData(LocalDate.now().minusDays(dias));
        dataFinal.setData(LocalDate.now());
        carregarHistorico();
    }

    /** Destaca o atalho que corresponde ao período escolhido (se houver). */
    private void marcarAtalho(LocalDate inicio, LocalDate fim) {
        for (int i = 0; i < atalhos.length; i++) {
            boolean igual = fim.equals(LocalDate.now()) && inicio.equals(LocalDate.now().minusDays(DIAS_ATALHO[i]));
            atalhos[i].setSelected(igual);
            atalhos[i].getAccessibleContext().setAccessibleDescription(igual ? "Período aplicado" : null);
        }
    }

    /**
     * Consulta as sessões do período. Datas incoerentes são apontadas junto
     * aos campos e não chegam ao banco; o controller também valida.
     */
    private void carregarHistorico() {
        final LocalDate inicio = dataInicial.getData();
        final LocalDate fim = dataFinal.getData();
        String problema = null;
        if (dataInicial.temTextoInvalido() || dataFinal.temTextoInvalido()) {
            problema = "Data inválida. Escolha no calendário ou use dd/mm/aaaa.";
        } else if (inicio == null || fim == null) {
            problema = "Informe as duas datas do período.";
        } else if (fim.isBefore(inicio)) {
            problema = "A data final não pode ser anterior à inicial.";
        }
        BordaCampo.definirErro(dataInicial, problema != null && (inicio == null || (fim != null && fim.isBefore(inicio))));
        BordaCampo.definirErro(dataFinal, problema != null && (fim == null || (inicio != null && fim.isBefore(inicio))));
        erroPeriodo.setText(problema == null ? " " : problema);
        if (problema != null) {
            return;
        }
        marcarAtalho(inicio, fim);
        estadoHistorico.mostrarCarregando();
        final int usuarioId = contexto.getUsuarioId();
        contexto.executar(() -> contexto.sessoes().listarPorUsuarioEDatas(usuarioId, inicio, fim), sessoes -> {
            modelo.definir(sessoes);
            int total = 0;
            for (SessaoFoco s : sessoes) {
                total += s.getDuracaoMinutos();
            }
            String periodoTexto = "Período aplicado: " + (inicio.equals(fim) ? inicio.format(Mensagens.DATA)
                    : inicio.format(Mensagens.DATA) + " a " + fim.format(Mensagens.DATA));
            totalPeriodo.setText(periodoTexto + (sessoes.isEmpty() ? "" : " · " + sessoes.size()
                    + (sessoes.size() == 1 ? " sessão" : " sessões") + " · " + Mensagens.minutos(total) + " de foco · +"
                    + (total * MotorGamificacao.XP_POR_MINUTO_FOCO) + " XP"));
            if (sessoes.isEmpty()) {
                estadoHistorico.mostrarVazio("Nenhuma sessão neste período",
                        "Escolha outras datas ou conclua uma sessão no Modo Foco.", null);
            } else {
                estadoHistorico.mostrarConteudo();
            }
        }, erro -> {
            Botao tentar = new Botao("Tentar novamente", Botao.Estilo.SECUNDARIO);
            tentar.addActionListener(e -> carregarHistorico());
            estadoHistorico.mostrarErro(Mensagens.de(erro), tentar);
        });
    }

    private void iniciar() {
        if (missao.getSelectedItem() == null) {
            Formulario.erro(missao, erroMissao, "Escolha a missão em que vai focar.");
            return;
        }
        Formulario.erro(missao, erroMissao, null);
        janela.limparAviso();
        cronometro.iniciar((Integer) duracao.getValue());
        tique.start();
        atualizarControles();
    }

    private void pausarOuRetomar() {
        if (cronometro.getEstado() == CronometroPomodoro.Estado.RODANDO) {
            cronometro.pausar();
        } else if (cronometro.getEstado() == CronometroPomodoro.Estado.PAUSADO) {
            cronometro.retomar();
        }
        atualizarControles();
    }

    private void aoTique() {
        if (cronometro.terminou() && !gravando) {
            tique.stop();
            Toolkit.getDefaultToolkit().beep();
            registrar(cronometro.getMinutosPlanejados(), true);
        }
        mostrador.repaint();
    }

    /** Encerrar antes do fim: registrar os minutos já focados ou descartar. */
    private void encerrarAntes() {
        if (!cronometro.emAndamento()) {
            return;
        }
        boolean estavaRodando = cronometro.getEstado() == CronometroPomodoro.Estado.RODANDO;
        if (estavaRodando) {
            cronometro.pausar();
            atualizarControles();
        }
        final int minutos = cronometro.getMinutosCompletos();
        if (minutos < 1) {
            if (Dialogo.confirmar(janela.getJanela(), "Descartar sessão?",
                    "Menos de 1 minuto foi focado, então não há o que registrar.", "Descartar sessão", true)) {
                descartar();
            } else if (estavaRodando) {
                cronometro.retomar();
                atualizarControles();
            }
            return;
        }
        JLabel texto = new JLabel(Formulario.quebrar("Você focou " + Mensagens.minutos(minutos)
                + " de " + Mensagens.minutos(cronometro.getMinutosPlanejados())
                + ". Registrar agora vale +" + (minutos * MotorGamificacao.XP_POR_MINUTO_FOCO)
                + " XP. Descartar não grava nada.", 380));
        texto.setFont(Tema.corpo());
        texto.setForeground(Tema.TEXTO_SECUNDARIO);
        final Dialogo dialogo = new Dialogo(janela.getJanela(), "Encerrar sessão de foco", null, texto);
        final boolean[] descartarEscolhido = {false};
        Botao descartarBotao = new Botao("Descartar", Botao.Estilo.PERIGO);
        descartarBotao.addActionListener(e -> {
            descartarEscolhido[0] = true;
            dialogo.fechar();
        });
        Botao registrarBotao = new Botao("Registrar " + minutos + " min", Botao.Estilo.PRIMARIO);
        registrarBotao.addActionListener(e -> dialogo.concluir());
        dialogo.definirAcoes(new Botao("Continuar focando", Botao.Estilo.SECUNDARIO), registrarBotao);
        dialogo.adicionarAcaoExtra(descartarBotao);
        dialogo.exibir(520);
        if (dialogo.foiConfirmado()) {
            tique.stop();
            registrar(minutos, false);
        } else if (descartarEscolhido[0]) {
            descartar();
            janela.informacao("Sessão descartada. Nada foi registrado.");
        } else if (estavaRodando) {
            cronometro.retomar();
            atualizarControles();
        }
    }

    /** Grava a sessão e converte em XP (transação no controller). */
    private void registrar(final int minutos, final boolean completa) {
        final Tarefa tarefa = (Tarefa) missao.getSelectedItem();
        final LocalDateTime inicio = cronometro.getInicio();
        final int usuarioId = contexto.getUsuarioId();
        gravando = true;
        atualizarControles();
        contexto.executar(() -> contexto.sessoes().registrarSessaoEConverterXp(usuarioId, tarefa.getId(), inicio, minutos),
                r -> {
                    gravando = false;
                    cronometro.parar();
                    atualizarControles();
                    janela.sucesso((completa ? "Sessão concluída! " : "Sessão registrada. ")
                            + Mensagens.minutos(minutos) + " em \"" + tarefa.getTitulo() + "\": " + Mensagens.recompensa(r));
                    janela.celebrar(r, mostrador);
                    carregarHistorico();
                },
                erro -> {
                    gravando = false;
                    // Mantém a sessão pausada para o estudante tentar registrar de novo.
                    if (cronometro.getEstado() == CronometroPomodoro.Estado.RODANDO) {
                        cronometro.pausar();
                    }
                    atualizarControles();
                    janela.erro("A sessão não foi registrada: " + Mensagens.de(erro));
                });
    }

    /** Habilita só os controles que fazem sentido no estado atual. */
    private void atualizarControles() {
        CronometroPomodoro.Estado e = cronometro.getEstado();
        boolean parado = e == CronometroPomodoro.Estado.PARADO;
        missao.setEnabled(parado && !gravando);
        duracao.setEnabled(parado && !gravando);
        iniciar.setVisible(parado);
        iniciar.setEnabled(!gravando && missao.getItemCount() > 0);
        pausar.setVisible(!parado);
        pausar.setEnabled(!gravando);
        pausar.setText(e == CronometroPomodoro.Estado.PAUSADO ? "Retomar" : "Pausar");
        double alvo = e == CronometroPomodoro.Estado.PAUSADO ? 1 : 0;
        if (alvo != alvoTomPausa) {
            alvoTomPausa = alvo;
            if (animTom != null) {
                animTom.stop();
            }
            final double de = tomPausa;
            animTom = studyquest.view.componentes.Movimento.animar(260, t -> {
                tomPausa = de + (alvo - de) * t;
                mostrador.repaint();
            }, null);
        }
        encerrar.setVisible(!parado);
        encerrar.setEnabled(!gravando);
        if (gravando) {
            dica.setText("Registrando a sessão…");
        } else if (parado) {
            dica.setText(missao.getItemCount() == 0 ? " " : "Pausas não contam como tempo de foco.");
        } else {
            Tarefa t = (Tarefa) missao.getSelectedItem();
            dica.setText(t == null ? " " : "Focando em \"" + t.getTitulo() + "\"");
        }
        mostrador.repaint();
    }

    private static JPanel superficie() {
        JPanel p = new JPanel();
        p.setBackground(Tema.SUPERFICIE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.LINHA),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)));
        return p;
    }

    /** Anel de progresso com o tempo restante no centro. */
    private class Mostrador extends JComponent {
        private static final long serialVersionUID = 1L;

        Mostrador() {
            setPreferredSize(new Dimension(220, 220));
            setMinimumSize(new Dimension(180, 180));
            getAccessibleContext().setAccessibleName("Tempo restante da sessão");
        }

        @Override
        public javax.accessibility.AccessibleContext getAccessibleContext() {
            // JComponent puro não cria contexto acessível; leitores de tela o tratam como barra de progresso.
            if (accessibleContext == null) {
                accessibleContext = new AccessibleJComponent() {
                    private static final long serialVersionUID = 1L;

                    @Override
                    public javax.accessibility.AccessibleRole getAccessibleRole() {
                        return javax.accessibility.AccessibleRole.PROGRESS_BAR;
                    }
                };
            }
            return accessibleContext;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int lado = Math.min(getWidth(), getHeight()) - 16;
            int x = (getWidth() - lado) / 2;
            int y = (getHeight() - lado) / 2;
            g2.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(Tema.MARCA_SUAVE);
            g2.drawOval(x, y, lado, lado);

            boolean ativo = cronometro.emAndamento();
            boolean rodando = cronometro.getEstado() == CronometroPomodoro.Estado.RODANDO;
            if (rodando && studyquest.view.componentes.Movimento.ativo()) {
                // "Respiração": halo que cresce e some num ciclo calmo de 4 s (só decoração).
                double fase = (System.currentTimeMillis() % 4000) / 4000.0;
                double r = Math.sin(fase * Math.PI);
                g2.setStroke(new BasicStroke((float) (2 + 4 * r)));
                g2.setColor(new java.awt.Color(Tema.MARCA.getRed(), Tema.MARCA.getGreen(), Tema.MARCA.getBlue(),
                        (int) (20 + 45 * (1 - r))));
                int extra = (int) Math.round(4 + 3 * r);
                g2.drawOval(x - extra, y - extra, lado + 2 * extra, lado + 2 * extra);
                g2.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            }
            double progresso = ativo ? cronometro.getProgresso() : 0;
            if (progresso > 0) {
                java.awt.Color cor = studyquest.view.componentes.Movimento.misturar(Tema.MARCA, Tema.LINHA_FORTE, tomPausa);
                g2.setColor(cor);
                g2.draw(new Arc2D.Double(x, y, lado, lado, 90, -360 * progresso, Arc2D.OPEN));
                // Ponta do arco: um ponto âmbar marca onde o tempo está.
                double ang = Math.toRadians(90 - 360 * progresso);
                double px = x + lado / 2.0 + Math.cos(ang) * lado / 2.0;
                double py = y + lado / 2.0 - Math.sin(ang) * lado / 2.0;
                g2.setColor(studyquest.view.componentes.Movimento.misturar(Tema.XP, Tema.LINHA_FORTE, tomPausa));
                g2.fill(new java.awt.geom.Ellipse2D.Double(px - 7, py - 7, 14, 14));
                g2.setColor(java.awt.Color.WHITE);
                g2.fill(new java.awt.geom.Ellipse2D.Double(px - 3, py - 3, 6, 6));
            }

            String tempo = ativo ? CronometroPomodoro.formatar(cronometro.getRestanteMilis())
                    : CronometroPomodoro.formatar(((Integer) duracao.getValue()) * 60_000L);
            String estado = gravando ? "registrando…" : !ativo ? "pronto"
                    : cronometro.getEstado() == CronometroPomodoro.Estado.PAUSADO ? "pausado" : "restantes";
            Font grande = Tema.fonte(Font.BOLD, 40f);
            g2.setFont(grande);
            g2.setColor(Tema.TEXTO);
            FontMetrics fm = g2.getFontMetrics();
            int cy = getHeight() / 2;
            g2.drawString(tempo, (getWidth() - fm.stringWidth(tempo)) / 2, cy + fm.getAscent() / 2 - 8);
            g2.setFont(Tema.pequena());
            g2.setColor(Tema.TEXTO_SECUNDARIO);
            FontMetrics fp = g2.getFontMetrics();
            g2.drawString(estado, (getWidth() - fp.stringWidth(estado)) / 2, cy + fm.getAscent() / 2 + 14);
            g2.dispose();
            getAccessibleContext().setAccessibleDescription(tempo + " " + estado);
        }
    }

    /** Mostra a missão com a disciplina e o status. */
    private static class RenderizadorMissao extends DefaultListCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                      boolean selecionado, boolean foco) {
            super.getListCellRendererComponent(lista, valor, indice, selecionado, foco);
            if (valor instanceof Tarefa) {
                Tarefa t = (Tarefa) valor;
                String origem = t.getDisciplina() != null ? t.getDisciplina().getNome() : "Lazer";
                setText(t.getTitulo() + "  ·  " + origem + (t.getStatus() == studyquest.model.Status.ATRASADA ? "  ·  atrasada" : ""));
            } else if (valor == null) {
                setText("Nenhuma missão em aberto");
            }
            setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
            return this;
        }
    }

    private static class ModeloSessoes extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private static final String[] COLUNAS = {"Início", "Missão", "Disciplina", "Duração"};
        private List<SessaoFoco> sessoes = new ArrayList<>();

        void definir(List<SessaoFoco> lista) {
            sessoes = new ArrayList<>(lista);
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return sessoes.size();
        }

        @Override
        public int getColumnCount() {
            return COLUNAS.length;
        }

        @Override
        public String getColumnName(int coluna) {
            return COLUNAS[coluna];
        }

        @Override
        public Object getValueAt(int linha, int coluna) {
            SessaoFoco s = sessoes.get(linha);
            switch (coluna) {
                case 0:
                    return s.getDataHoraInicio().format(Mensagens.DATA_HORA);
                case 1:
                    return s.getTarefa().getTitulo();
                case 2:
                    return s.getTarefa().getDisciplina() == null ? null : s.getTarefa().getDisciplina().getNome();
                default:
                    return Mensagens.minutos(s.getDuracaoMinutos());
            }
        }
    }
}
