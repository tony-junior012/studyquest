package studyquest.view;

import java.awt.FlowLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import studyquest.model.Categoria;
import studyquest.model.Disciplina;
import studyquest.model.MotorGamificacao;
import studyquest.model.Tarefa;
import studyquest.view.componentes.BordaCampo;
import studyquest.view.componentes.Botao;
import studyquest.view.componentes.CampoDataHora;
import studyquest.view.componentes.Dialogo;
import studyquest.view.componentes.Formulario;

/**
 * Formulário de criação/edição de missão. Valida os campos ao lado de cada
 * um; regras do domínio que só o controller conhece aparecem no topo.
 */
public class DialogoTarefa {

    private static final DateTimeFormatter ENTRADA_PRAZO =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);
    private static final String SEM_DISCIPLINA = "Sem disciplina";
    private static final String[] NOMES_DIFICULDADE = {
        "1 · Muito fácil", "2 · Fácil", "3 · Média", "4 · Difícil", "5 · Muito difícil"};

    private final ContextoApp contexto;
    private final Tarefa existente;
    private final Dialogo dialogo;

    private final JTextField titulo = Formulario.campoTexto(30);
    private final JTextArea descricao = new JTextArea(2, 30);
    private final JRadioButton estudo = new JRadioButton("Estudo");
    private final JRadioButton lazer = new JRadioButton("Lazer");
    private final JComboBox<Object> disciplina = new JComboBox<>();
    private final JComboBox<String> dificuldade = new JComboBox<>(NOMES_DIFICULDADE);
    private final CampoDataHora prazo = new CampoDataHora("Prazo");
    private final JLabel erroTitulo;
    private final JLabel erroDisciplina;
    private final JLabel erroPrazo;
    private final Botao salvar;
    private String tituloGravado;

    public DialogoTarefa(Window dono, ContextoApp contexto, List<Disciplina> disciplinas, Tarefa existente) {
        this.contexto = contexto;
        this.existente = existente;

        descricao.setLineWrap(true);
        descricao.setWrapStyleWord(true);
        descricao.setFont(Tema.corpo());
        JScrollPane rolagemDescricao = new JScrollPane(descricao);
        BordaCampo.aplicar(rolagemDescricao);
        descricao.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        descricao.getAccessibleContext().setAccessibleName("Descrição");

        ButtonGroup grupo = new ButtonGroup();
        grupo.add(estudo);
        grupo.add(lazer);
        // Mesma altura da caixa de dificuldade ao lado, com as opções centralizadas na vertical.
        JPanel categorias = new JPanel(new java.awt.GridBagLayout()) {
            private static final long serialVersionUID = 1L;

            @Override
            public java.awt.Dimension getPreferredSize() {
                java.awt.Dimension d = super.getPreferredSize();
                return new java.awt.Dimension(d.width, Math.max(d.height, dificuldade.getPreferredSize().height));
            }
        };
        categorias.setOpaque(false);
        java.awt.GridBagConstraints gc = new java.awt.GridBagConstraints();
        gc.anchor = java.awt.GridBagConstraints.WEST;
        gc.insets = new java.awt.Insets(0, 0, 0, 20);
        for (JRadioButton r : new JRadioButton[] {estudo, lazer}) {
            r.setOpaque(false);
            r.setFont(Tema.corpo());
            r.setIconTextGap(8);
            categorias.add(r, gc);
        }
        gc.weightx = 1;
        categorias.add(javax.swing.Box.createHorizontalGlue(), gc);

        disciplina.addItem(SEM_DISCIPLINA);
        for (Disciplina d : disciplinas) {
            disciplina.addItem(d);
        }
        disciplina.setFont(Tema.corpo());
        dificuldade.setFont(Tema.corpo());

        Formulario f = new Formulario();
        erroTitulo = f.adicionar("Título", true, titulo, null);
        f.adicionarSemErro("Descrição", false, rolagemDescricao, null);
        // Categoria e dificuldade lado a lado: escolhas curtas que definem a recompensa.
        Formulario esquerda = new Formulario();
        esquerda.adicionarSemErro("Categoria", true, categorias, null);
        Formulario direita = new Formulario();
        direita.adicionarSemErro("Dificuldade", true, dificuldade, null);
        JPanel par = new JPanel(new java.awt.GridLayout(1, 2, 16, 0));
        par.setOpaque(false);
        par.add(esquerda.getPainel());
        par.add(direita.getPainel());
        f.adicionarLinha(par, new java.awt.Insets(4, 0, 0, 0));
        // Explica a recompensa da escolha atual (muda com categoria e dificuldade).
        JLabel regra = Formulario.secundario(" ");
        f.adicionarLinha(regra, new java.awt.Insets(0, 0, 6, 0));
        erroDisciplina = f.adicionar("Disciplina", false, disciplina, null);
        erroPrazo = f.adicionar("Prazo", true, prazo,
                "Escolha o dia no calendário (ou digite dd/mm/aaaa) e o horário limite.");
        Runnable explicar = () -> regra.setText(estudo.isSelected()
                ? "Estudo exige disciplina e vale "
                        + (dificuldade.getSelectedIndex() + 1) * MotorGamificacao.XP_POR_PONTO_DIFICULDADE
                        + " XP se concluída no prazo."
                : "Lazer não gera XP e recupera " + MotorGamificacao.ENERGIA_LAZER + " de Energia.");
        estudo.addActionListener(e -> explicar.run());
        lazer.addActionListener(e -> explicar.run());
        dificuldade.addActionListener(e -> explicar.run());

        if (existente == null) {
            boolean temDisciplinas = !disciplinas.isEmpty();
            estudo.setSelected(temDisciplinas);
            lazer.setSelected(!temDisciplinas);
            if (temDisciplinas) {
                disciplina.setSelectedIndex(1);
            }
            dificuldade.setSelectedIndex(2);
            prazo.setDataHora(LocalDateTime.of(LocalDate.now().plusDays(1), LocalTime.of(23, 59)));
        } else {
            titulo.setText(existente.getTitulo());
            descricao.setText(existente.getDescricao());
            estudo.setSelected(existente.getCategoria() == Categoria.ESTUDO);
            lazer.setSelected(existente.getCategoria() == Categoria.LAZER);
            if (existente.getDisciplina() != null) {
                disciplina.setSelectedItem(existente.getDisciplina());
            }
            dificuldade.setSelectedIndex(existente.getDificuldadeValor() - 1);
            prazo.setDataHora(existente.getDataLimite());
        }
        explicar.run();

        dialogo = new Dialogo(dono, existente == null ? "Nova missão" : "Editar missão",
                existente == null ? "Preencha os dados da missão. Campos com * são obrigatórios." : null,
                f.getPainel());
        salvar = new Botao(existente == null ? "Criar missão" : "Salvar alterações", Botao.Estilo.PRIMARIO);
        salvar.addActionListener(e -> salvar());
        dialogo.definirAcoes(new Botao("Cancelar", Botao.Estilo.SECUNDARIO), salvar);
    }

    /** @return true se a missão foi gravada */
    public boolean exibir() {
        javax.swing.SwingUtilities.invokeLater(titulo::requestFocusInWindow);
        dialogo.exibir(520);
        return dialogo.foiConfirmado();
    }

    public String getTituloGravado() {
        return tituloGravado;
    }

    /** Interpreta o prazo digitado; devolve null se inválido. */
    static LocalDateTime lerPrazo(String texto) {
        try {
            return LocalDateTime.parse(texto.trim(), ENTRADA_PRAZO);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private void salvar() {
        dialogo.ocultarAviso();
        boolean valido = true;
        final String tituloTexto = titulo.getText().trim();
        if (tituloTexto.isEmpty()) {
            Formulario.erro(titulo, erroTitulo, "Informe o título da missão.");
            valido = false;
        } else if (tituloTexto.length() > 150) {
            Formulario.erro(titulo, erroTitulo, "Use no máximo 150 caracteres (atual: " + tituloTexto.length() + ").");
            valido = false;
        } else {
            Formulario.erro(titulo, erroTitulo, null);
        }

        final boolean ehEstudo = estudo.isSelected();
        Object item = disciplina.getSelectedItem();
        final Integer disciplinaId = item instanceof Disciplina ? ((Disciplina) item).getId() : null;
        if (ehEstudo && disciplinaId == null) {
            Formulario.erro(disciplina, erroDisciplina, disciplina.getItemCount() == 1
                    ? "Cadastre uma disciplina primeiro (tela Disciplinas) ou escolha Lazer."
                    : "Missões de Estudo precisam de uma disciplina.");
            valido = false;
        } else {
            Formulario.erro(disciplina, erroDisciplina, null);
        }

        final LocalDateTime dataLimite = prazo.getDataHora();
        if (dataLimite == null) {
            Formulario.erro(prazo.getCampoData(), erroPrazo, prazo.getCampoData().temTextoInvalido()
                    ? "Data inválida. Escolha no calendário ou use dd/mm/aaaa."
                    : "Informe a data do prazo.");
            valido = false;
        } else {
            Formulario.erro(prazo.getCampoData(), erroPrazo, null);
        }
        if (!valido) {
            return;
        }

        final String descricaoTexto = descricao.getText().trim();
        final int dificuldadeValor = dificuldade.getSelectedIndex() + 1;
        final String categoria = ehEstudo ? Categoria.ESTUDO.getValor() : Categoria.LAZER.getValor();
        final int usuarioId = contexto.getUsuarioId();
        salvar.setEnabled(false);
        contexto.executar(() -> {
            if (existente == null) {
                contexto.tarefas().criarTarefa(usuarioId, tituloTexto, descricaoTexto, disciplinaId,
                        dataLimite, dificuldadeValor, categoria);
            } else {
                contexto.tarefas().alterarTarefa(existente.getId(), tituloTexto, descricaoTexto, disciplinaId,
                        dataLimite, dificuldadeValor, categoria);
            }
            // Recalcula Pendente/Atrasada para o novo prazo.
            contexto.tarefas().atualizarStatusDasTarefas(usuarioId, LocalDateTime.now());
            return tituloTexto;
        }, gravado -> {
            tituloGravado = gravado;
            dialogo.concluir();
        }, erro -> {
            salvar.setEnabled(true);
            dialogo.mostrarErro(Mensagens.de(erro));
        });
    }
}
