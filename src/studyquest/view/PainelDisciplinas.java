package studyquest.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.table.AbstractTableModel;
import studyquest.model.Disciplina;
import studyquest.model.Tarefa;
import studyquest.view.componentes.Botao;
import studyquest.view.componentes.Dialogo;
import studyquest.view.componentes.EstadoLista;
import studyquest.view.componentes.Formulario;
import studyquest.view.componentes.Tabelas;

/** Disciplinas do estudante, com cadastro, edição e exclusão. */
public class PainelDisciplinas {

    private final ContextoApp contexto;
    private final JanelaPrincipal janela;
    private final JPanel painel = new JPanel(new BorderLayout(0, 16));
    private final ModeloDisciplinas modelo = new ModeloDisciplinas();
    private final JTable tabela = new JTable(modelo);
    private final EstadoLista estado;
    private final JLabel resumo = Formulario.secundario(" ");
    private final Botao editar = new Botao("Editar", Botao.Estilo.SECUNDARIO);
    private final Botao excluir = new Botao("Excluir", Botao.Estilo.PERIGO);

    public PainelDisciplinas(ContextoApp contexto, JanelaPrincipal janela) {
        this.contexto = contexto;
        this.janela = janela;
        painel.setOpaque(false);

        Botao nova = new Botao("Nova disciplina", Botao.Estilo.PRIMARIO);
        nova.addActionListener(e -> abrirFormulario(null));
        painel.add(Formulario.cabecalho("Disciplinas",
                "Cada missão de Estudo pertence a uma disciplina.", nova), BorderLayout.NORTH);

        JComponent rolagem = Tabelas.estilizar(tabela);
        int[] larguras = {300, 210, 110, 80, 170};
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
        tabela.getAccessibleContext().setAccessibleName("Lista de disciplinas");
        tabela.getSelectionModel().addListSelectionListener(e -> atualizarBotoes());
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && selecionada() != null) {
                    abrirFormulario(selecionada());
                }
            }
        });
        tabela.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "editar");
        tabela.getActionMap().put("editar", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (selecionada() != null) {
                    abrirFormulario(selecionada());
                }
            }
        });
        tabela.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "excluir");
        tabela.getActionMap().put("excluir", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                excluirSelecionada();
            }
        });
        estado = new EstadoLista(rolagem);

        editar.addActionListener(e -> abrirFormulario(selecionada()));
        excluir.addActionListener(e -> excluirSelecionada());
        editar.setToolTipText("Editar a disciplina selecionada (Enter)");

        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.add(resumo, BorderLayout.WEST);
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoes.setOpaque(false);
        acoes.add(editar);
        acoes.add(excluir);
        barra.add(acoes, BorderLayout.EAST);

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

    public void recarregar() {
        estado.mostrarCarregando();
        final int usuarioId = contexto.getUsuarioId();
        contexto.executar(() -> {
            List<Disciplina> disciplinas = contexto.disciplinas().listarPorUsuario(usuarioId);
            Map<Integer, int[]> contagem = new HashMap<>();
            for (Tarefa t : contexto.tarefas().listarPorUsuario(usuarioId)) {
                if (t.getDisciplina() != null) {
                    int[] c = contagem.computeIfAbsent(t.getDisciplina().getId(), k -> new int[2]);
                    c[t.estaConcluida() ? 1 : 0]++;
                }
            }
            modelo.contagem = contagem;
            return disciplinas;
        }, this::exibir, erro -> {
            Botao tentar = new Botao("Tentar novamente", Botao.Estilo.SECUNDARIO);
            tentar.addActionListener(e -> recarregar());
            estado.mostrarErro(Mensagens.de(erro), tentar);
        });
    }

    private void exibir(List<Disciplina> disciplinas) {
        modelo.definir(disciplinas);
        resumo.setText(disciplinas.size() + (disciplinas.size() == 1 ? " disciplina" : " disciplinas"));
        if (disciplinas.isEmpty()) {
            Botao criar = new Botao("Cadastrar disciplina", Botao.Estilo.PRIMARIO);
            criar.addActionListener(e -> abrirFormulario(null));
            estado.mostrarVazio("Nenhuma disciplina cadastrada",
                    "Cadastre as disciplinas do semestre para vincular suas missões de estudo.", criar);
        } else {
            estado.mostrarConteudo();
        }
        atualizarBotoes();
    }

    private Disciplina selecionada() {
        int linha = tabela.getSelectedRow();
        return linha < 0 ? null : modelo.em(linha);
    }

    private void atualizarBotoes() {
        boolean tem = selecionada() != null;
        editar.setEnabled(tem);
        excluir.setEnabled(tem);
    }

    private void abrirFormulario(Disciplina existente) {
        DialogoDisciplina dialogo = new DialogoDisciplina(janela.getJanela(), contexto, existente);
        if (dialogo.exibir()) {
            janela.sucesso("Disciplina \"" + dialogo.getNomeGravado() + "\" "
                    + (existente == null ? "cadastrada." : "atualizada."));
            recarregar();
        }
    }

    private void excluirSelecionada() {
        final Disciplina d = selecionada();
        if (d == null) {
            return;
        }
        int[] c = modelo.contagem.get(d.getId());
        int vinculadas = c == null ? 0 : c[0] + c[1];
        if (vinculadas > 0) {
            janela.erro("\"" + d.getNome() + "\" tem " + vinculadas
                    + (vinculadas == 1 ? " missão vinculada" : " missões vinculadas")
                    + ". Exclua ou mova essas missões antes de excluir a disciplina.");
            return;
        }
        if (!Dialogo.confirmar(janela.getJanela(), "Excluir \"" + d.getNome() + "\"?",
                "A disciplina será removida permanentemente.", "Excluir disciplina", true)) {
            return;
        }
        contexto.executar(() -> {
            contexto.disciplinas().excluirDisciplina(d.getId());
            return Boolean.TRUE;
        }, ok -> {
            janela.sucesso("Disciplina \"" + d.getNome() + "\" excluída.");
            recarregar();
        }, erro -> janela.erro(Mensagens.de(erro)));
    }

    private static class ModeloDisciplinas extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private static final String[] COLUNAS = {"Disciplina", "Professor", "Carga horária", "Período", "Missões"};
        private List<Disciplina> disciplinas = new ArrayList<>();
        private Map<Integer, int[]> contagem = new HashMap<>();

        void definir(List<Disciplina> lista) {
            disciplinas = new ArrayList<>(lista);
            fireTableDataChanged();
        }

        Disciplina em(int linha) {
            return disciplinas.get(linha);
        }

        @Override
        public int getRowCount() {
            return disciplinas.size();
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
            Disciplina d = disciplinas.get(linha);
            switch (coluna) {
                case 0:
                    return d.getNome();
                case 1:
                    return d.getProfessor();
                case 2:
                    return d.getCargaHoraria() + " h";
                case 3:
                    return d.getPeriodo() + "º";
                default:
                    int[] c = contagem.get(d.getId());
                    if (c == null) {
                        return "Nenhuma";
                    }
                    return c[0] + (c[0] == 1 ? " aberta, " : " abertas, ") + c[1] + (c[1] == 1 ? " concluída" : " concluídas");
            }
        }
    }
}
