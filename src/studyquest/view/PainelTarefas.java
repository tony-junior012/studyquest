package studyquest.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableColumnModel;
import studyquest.model.Categoria;
import studyquest.model.Disciplina;
import studyquest.model.MotorGamificacao;
import studyquest.model.Status;
import studyquest.model.Tarefa;
import studyquest.view.componentes.Botao;
import studyquest.view.componentes.Dialogo;
import studyquest.view.componentes.EstadoLista;
import studyquest.view.componentes.Formulario;
import studyquest.view.componentes.LinhaAdaptavel;
import studyquest.view.componentes.Tabelas;

/**
 * Missões (tarefas) do estudante: filtros por disciplina e status consultados
 * no banco, e as ações de criar, editar, concluir, anexar evidência e excluir.
 */
public class PainelTarefas {

    private static final String TODAS_DISCIPLINAS = "Todas as disciplinas";
    private static final String TODOS_STATUS = "Todos os status";

    private final ContextoApp contexto;
    private final JanelaPrincipal janela;
    private final JPanel painel = new JPanel(new BorderLayout(0, 16));
    private final ModeloTarefas modelo = new ModeloTarefas();
    private final JTable tabela = new JTable(modelo);
    private final EstadoLista estado;
    private final JComboBox<Object> filtroDisciplina = new JComboBox<>();
    private final JComboBox<Object> filtroStatus = new JComboBox<>();
    private final JLabel resumo = Formulario.secundario(" ");

    private final Botao nova = new Botao("Nova missão", Botao.Estilo.PRIMARIO);
    private final Botao editar = new Botao("Editar", Botao.Estilo.SECUNDARIO);
    private final Botao concluir = new Botao("Concluir", Botao.Estilo.SECUNDARIO);
    private final Botao evidencia = new Botao("Evidência", Botao.Estilo.SECUNDARIO);
    private final Botao excluir = new Botao("Excluir", Botao.Estilo.PERIGO);

    private List<Disciplina> disciplinas = new ArrayList<>();
    /** Missão a selecionar e destacar quando a lista carregar (aberta a partir do Painel). */
    private Integer selecionarDepois;
    private boolean atualizandoFiltros;

    public PainelTarefas(ContextoApp contexto, JanelaPrincipal janela) {
        this.contexto = contexto;
        this.janela = janela;
        painel.setOpaque(false);

        nova.addActionListener(e -> novaTarefa());
        painel.add(Formulario.cabecalho("Missões",
                "Tarefas de estudo e lazer. Concluir uma missão concede XP e altera sua Energia.", nova),
                BorderLayout.NORTH);

        filtroStatus.addItem(TODOS_STATUS);
        for (Status s : Status.values()) {
            filtroStatus.addItem(s);
        }
        filtroDisciplina.addItem(TODAS_DISCIPLINAS);
        filtroDisciplina.getAccessibleContext().setAccessibleName("Filtrar por disciplina");
        filtroStatus.getAccessibleContext().setAccessibleName("Filtrar por status");
        filtroDisciplina.setFont(Tema.corpo());
        filtroStatus.setFont(Tema.corpo());
        filtroDisciplina.addActionListener(e -> aoMudarFiltro());
        filtroStatus.addActionListener(e -> aoMudarFiltro());

        // Filtros à esquerda e ações à direita; em janelas estreitas as ações descem uma linha.
        JPanel barra = new JPanel(new LinhaAdaptavel(16, 10));
        barra.setOpaque(false);
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtros.setOpaque(false);
        JLabel rotuloFiltro = new JLabel("Filtrar:");
        rotuloFiltro.setFont(Tema.rotulo());
        rotuloFiltro.setForeground(Tema.TEXTO_SECUNDARIO);
        rotuloFiltro.setLabelFor(filtroDisciplina);
        filtros.add(rotuloFiltro);
        filtros.add(filtroDisciplina);
        filtros.add(filtroStatus);
        filtros.add(resumo);
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoes.setOpaque(false);
        acoes.add(editar);
        acoes.add(evidencia);
        acoes.add(concluir);
        acoes.add(excluir);
        barra.add(filtros);
        barra.add(acoes);
        filtroDisciplina.setPreferredSize(new java.awt.Dimension(210, filtroDisciplina.getPreferredSize().height));
        filtroStatus.setPreferredSize(new java.awt.Dimension(150, filtroStatus.getPreferredSize().height));
        filtroDisciplina.setToolTipText("Mostrar só as missões de uma disciplina");
        filtroStatus.setToolTipText("Mostrar só as missões com este status");

        JComponent rolagem = Tabelas.estilizar(tabela);
        tabela.getColumnModel().getColumn(2).setCellRenderer(Tabelas.pontosDificuldade());
        tabela.getColumnModel().getColumn(4).setCellRenderer(Tabelas.seloStatus());
        TableColumnModel colunas = tabela.getColumnModel();
        int[] larguras = {300, 200, 110, 150, 110, 90};
        // Mínimos para que prazo, status e dificuldade nunca apareçam cortados; título e disciplina cedem espaço.
        int[] minimos = {150, 110, 96, 146, 100, 82};
        for (int i = 0; i < larguras.length; i++) {
            colunas.getColumn(i).setPreferredWidth(larguras[i]);
            colunas.getColumn(i).setMinWidth(minimos[i]);
        }
        tabela.getAccessibleContext().setAccessibleName("Lista de missões");
        tabela.getSelectionModel().addListSelectionListener(e -> atualizarBotoes());
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && selecionada() != null && !selecionada().estaConcluida()) {
                    editarSelecionada();
                }
            }
        });
        tabela.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "editar");
        tabela.getActionMap().put("editar", new javax.swing.AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (selecionada() != null && !selecionada().estaConcluida()) {
                    editarSelecionada();
                }
            }
        });
        tabela.getInputMap(JComponent.WHEN_FOCUSED)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "excluir");
        tabela.getActionMap().put("excluir", new javax.swing.AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (selecionada() != null) {
                    excluirSelecionada();
                }
            }
        });
        estado = new EstadoLista(rolagem);

        editar.addActionListener(e -> editarSelecionada());
        concluir.addActionListener(e -> concluirSelecionada());
        evidencia.addActionListener(e -> evidenciaSelecionada());
        excluir.addActionListener(e -> excluirSelecionada());
        editar.setToolTipText("Editar a missão selecionada (Enter)");
        excluir.setToolTipText("Excluir a missão selecionada (Delete)");

        JPanel centro = new JPanel(new BorderLayout(0, 12));
        centro.setOpaque(false);
        centro.add(barra, BorderLayout.NORTH);
        centro.add(estado.getPainel(), BorderLayout.CENTER);
        painel.add(centro, BorderLayout.CENTER);
        atualizarBotoes();
    }

    public JPanel getPainel() {
        return painel;
    }

    /** Recarrega disciplinas (para o filtro) e as missões filtradas. */
    public void recarregar() {
        estado.mostrarCarregando();
        final int usuarioId = contexto.getUsuarioId();
        contexto.executar(() -> {
            contexto.tarefas().atualizarStatusDasTarefas(usuarioId, LocalDateTime.now());
            return contexto.disciplinas().listarPorUsuario(usuarioId);
        }, lista -> {
            disciplinas = lista;
            preencherFiltroDisciplinas();
            consultar();
        }, this::mostrarFalha);
    }

    /** Na próxima carga, limpa os filtros, seleciona e destaca esta missão. */
    public void selecionarAoCarregar(int tarefaId) {
        selecionarDepois = tarefaId;
        atualizandoFiltros = true;
        filtroDisciplina.setSelectedIndex(0);
        filtroStatus.setSelectedIndex(0);
        atualizandoFiltros = false;
    }

    /** Abre o formulário de nova missão. */
    public void novaTarefa() {
        final int usuarioId = contexto.getUsuarioId();
        contexto.executar(() -> contexto.disciplinas().listarPorUsuario(usuarioId), lista -> {
            disciplinas = lista;
            DialogoTarefa dialogo = new DialogoTarefa(janela.getJanela(), contexto, lista, null);
            if (dialogo.exibir()) {
                janela.sucesso("Missão \"" + dialogo.getTituloGravado() + "\" criada.");
                recarregar();
            }
        }, erro -> janela.erro(Mensagens.de(erro)));
    }

    private void aoMudarFiltro() {
        if (!atualizandoFiltros) {
            consultar();
        }
    }

    /** Consulta o banco com os filtros atuais (os filtros alteram a consulta SQL). */
    private void consultar() {
        estado.mostrarCarregando();
        final int usuarioId = contexto.getUsuarioId();
        final Integer disciplinaId = filtroDisciplina.getSelectedItem() instanceof Disciplina
                ? ((Disciplina) filtroDisciplina.getSelectedItem()).getId() : null;
        final Status status = filtroStatus.getSelectedItem() instanceof Status
                ? (Status) filtroStatus.getSelectedItem() : null;
        contexto.executar(() -> contexto.tarefas().filtrar(usuarioId, disciplinaId, status),
                tarefas -> exibir(tarefas, disciplinaId != null || status != null), this::mostrarFalha);
    }

    private void exibir(List<Tarefa> tarefas, boolean filtrado) {
        Integer idSelecionado = selecionada() != null ? selecionada().getId() : null;
        modelo.definir(tarefas);
        resumo.setText(tarefas.size() + (tarefas.size() == 1 ? " missão" : " missões"));
        if (tarefas.isEmpty()) {
            if (filtrado) {
                Botao limpar = new Botao("Limpar filtros", Botao.Estilo.SECUNDARIO);
                limpar.addActionListener(e -> limparFiltros());
                estado.mostrarVazio("Nenhuma missão com esses filtros",
                        "Altere a disciplina ou o status para ver outras missões.", limpar);
            } else {
                Botao criar = new Botao("Criar primeira missão", Botao.Estilo.PRIMARIO);
                criar.addActionListener(e -> novaTarefa());
                estado.mostrarVazio("Nenhuma missão cadastrada",
                        disciplinas.isEmpty()
                                ? "Missões de Estudo precisam de uma disciplina; cadastre uma em Disciplinas ou crie uma missão de Lazer."
                                : "Crie uma missão para acompanhar prazos e ganhar XP ao concluí-la.", criar);
            }
        } else {
            estado.mostrarConteudo();
            if (selecionarDepois != null) {
                idSelecionado = selecionarDepois;
            }
            if (idSelecionado != null) {
                for (int i = 0; i < tarefas.size(); i++) {
                    if (idSelecionado.equals(tarefas.get(i).getId())) {
                        tabela.setRowSelectionInterval(i, i);
                        tabela.scrollRectToVisible(tabela.getCellRect(i, 0, true));
                        if (selecionarDepois != null) {
                            Tabelas.destacarLinha(tabela, i);
                            tabela.requestFocusInWindow();
                        }
                        break;
                    }
                }
            }
        }
        selecionarDepois = null;
        atualizarBotoes();
    }

    private void mostrarFalha(Throwable erro) {
        Botao tentar = new Botao("Tentar novamente", Botao.Estilo.SECUNDARIO);
        tentar.addActionListener(e -> recarregar());
        estado.mostrarErro(Mensagens.de(erro), tentar);
    }

    private void limparFiltros() {
        atualizandoFiltros = true;
        filtroDisciplina.setSelectedIndex(0);
        filtroStatus.setSelectedIndex(0);
        atualizandoFiltros = false;
        consultar();
    }

    private void preencherFiltroDisciplinas() {
        Object atual = filtroDisciplina.getSelectedItem();
        atualizandoFiltros = true;
        filtroDisciplina.removeAllItems();
        filtroDisciplina.addItem(TODAS_DISCIPLINAS);
        for (Disciplina d : disciplinas) {
            filtroDisciplina.addItem(d);
        }
        if (atual instanceof Disciplina && disciplinas.contains(atual)) {
            filtroDisciplina.setSelectedItem(atual);
        } else {
            filtroDisciplina.setSelectedIndex(0);
        }
        atualizandoFiltros = false;
    }

    private Tarefa selecionada() {
        int linha = tabela.getSelectedRow();
        return linha < 0 ? null : modelo.em(linha);
    }

    /** Habilita só as ações compatíveis com o estado da missão selecionada. */
    private void atualizarBotoes() {
        Tarefa t = selecionada();
        boolean aberta = t != null && !t.estaConcluida();
        editar.setEnabled(aberta);
        concluir.setEnabled(aberta);
        evidencia.setEnabled(t != null);
        excluir.setEnabled(t != null);
        String motivo = (t != null && t.estaConcluida()) ? "Missões concluídas não podem ser editadas nem concluídas de novo." : null;
        editar.setToolTipText(motivo != null ? motivo : "Editar a missão selecionada (Enter)");
        concluir.setToolTipText(motivo != null ? motivo : "Concluir e receber a recompensa");
    }

    private void editarSelecionada() {
        final Tarefa t = selecionada();
        if (t == null || t.estaConcluida()) {
            return;
        }
        DialogoTarefa dialogo = new DialogoTarefa(janela.getJanela(), contexto, disciplinas, t);
        if (dialogo.exibir()) {
            janela.sucesso("Missão \"" + dialogo.getTituloGravado() + "\" atualizada.");
            consultar();
        }
    }

    private void concluirSelecionada() {
        final Tarefa t = selecionada();
        if (t == null || t.estaConcluida()) {
            return;
        }
        final LocalDateTime agora = LocalDateTime.now();
        String mensagem = "\"" + t.getTitulo() + "\" será marcada como concluída agora ("
                + agora.format(Mensagens.DATA_HORA) + "). Isso não pode ser desfeito. " + estimativa(t, agora);
        if (!Dialogo.confirmar(janela.getJanela(), "Concluir missão", mensagem, "Concluir missão", false)) {
            return;
        }
        concluir.setEnabled(false);
        final int usuarioId = contexto.getUsuarioId();
        contexto.executar(() -> contexto.gamificacao().concluirTarefaComRecompensa(usuarioId, t.getId(), agora),
                r -> {
                    janela.sucesso("Missão concluída: " + Mensagens.recompensa(r));
                    janela.celebrar(r, concluir); // atualiza o resumo quando o XP "pousa" na barra
                    consultar();
                },
                erro -> {
                    janela.erro(Mensagens.de(erro));
                    consultar();
                });
    }

    /** Prévia da recompensa com as regras do MotorGamificacao (o cálculo real é feito ao gravar). */
    static String estimativa(Tarefa t, LocalDateTime agora) {
        if (t.getCategoria() == Categoria.LAZER) {
            return "Recompensa: Energia +" + MotorGamificacao.ENERGIA_LAZER + " (Lazer não gera XP).";
        }
        int xp = t.getDificuldadeValor() * MotorGamificacao.XP_POR_PONTO_DIFICULDADE;
        if (agora.isAfter(t.getDataLimite())) {
            return "Como o prazo já passou: +" + (xp * MotorGamificacao.PERCENTUAL_XP_ATRASO / 100)
                    + " XP e Energia −" + MotorGamificacao.ENERGIA_ESTUDO_ATRASADO + ".";
        }
        return "Recompensa: +" + xp + " XP e Energia +" + MotorGamificacao.ENERGIA_ESTUDO_NO_PRAZO + ".";
    }

    private void evidenciaSelecionada() {
        Tarefa t = selecionada();
        if (t == null) {
            return;
        }
        DialogoEvidencia dialogo = new DialogoEvidencia(janela.getJanela(), contexto, t);
        String resultado = dialogo.exibir();
        if (resultado != null) {
            janela.sucesso(resultado);
            consultar();
        }
    }

    private void excluirSelecionada() {
        final Tarefa t = selecionada();
        if (t == null) {
            return;
        }
        String aviso = t.estaConcluida()
                ? "A missão concluída será removida. O XP e a Energia já recebidos continuam no seu perfil."
                : "A missão será removida permanentemente.";
        if (!Dialogo.confirmar(janela.getJanela(), "Excluir \"" + t.getTitulo() + "\"?",
                aviso + " Missões com sessões de foco registradas não podem ser excluídas.", "Excluir missão", true)) {
            return;
        }
        contexto.executar(() -> {
            contexto.tarefas().excluirTarefa(t.getId());
            return Boolean.TRUE;
        }, ok -> {
            janela.sucesso("Missão \"" + t.getTitulo() + "\" excluída.");
            consultar();
        }, erro -> janela.erro(Mensagens.de(erro)));
    }

    /** Modelo da tabela de missões (somente leitura). */
    private static class ModeloTarefas extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private static final String[] COLUNAS = {"Missão", "Disciplina", "Dificuldade", "Prazo", "Status", "Evidência"};
        private List<Tarefa> tarefas = new ArrayList<>();

        void definir(List<Tarefa> lista) {
            tarefas = new ArrayList<>(lista);
            fireTableDataChanged();
        }

        Tarefa em(int linha) {
            return tarefas.get(linha);
        }

        @Override
        public int getRowCount() {
            return tarefas.size();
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
            Tarefa t = tarefas.get(linha);
            switch (coluna) {
                case 0:
                    return t.getTitulo();
                case 1:
                    // Lazer não tem disciplina: a coluna mostra a categoria no lugar.
                    return t.getDisciplina() != null ? t.getDisciplina().getNome()
                            : (t.getCategoria() == Categoria.LAZER ? "Lazer" : null);
                case 2:
                    return t.getDificuldadeValor();
                case 3:
                    return t.getDataLimite().format(Mensagens.DATA_HORA);
                case 4:
                    return t.getStatus();
                default:
                    return t.temEvidencia() ? "Anexada" : null;
            }
        }
    }
}
