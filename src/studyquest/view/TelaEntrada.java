package studyquest.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.WindowConstants;
import studyquest.model.Usuario;
import studyquest.view.componentes.Aviso;
import studyquest.view.componentes.BarraProgresso;
import studyquest.view.componentes.Botao;
import studyquest.view.componentes.EstadoLista;
import studyquest.view.componentes.Formulario;

/**
 * Tela de entrada: o estudante escolhe seu perfil ou cria um novo. O domínio
 * não tem senha, então não há autenticação; os perfis vêm do banco.
 */
public class TelaEntrada {

    private final ContextoApp contexto;
    private final Consumer<Usuario> aoEntrar;
    private final JFrame janela = new JFrame("StudyQuest");
    private final DefaultListModel<Usuario> modelo = new DefaultListModel<>();
    private final JList<Usuario> lista = new JList<>(modelo);
    private final EstadoLista estado;
    private final JTextField campoNome = Formulario.campoTexto(20);
    private final JLabel erroNome;
    private final Aviso aviso = new Aviso();
    private final Botao entrar = new Botao("Entrar", Botao.Estilo.PRIMARIO);
    private final Botao criar = new Botao("Criar perfil", Botao.Estilo.SECUNDARIO);

    public TelaEntrada(ContextoApp contexto, Consumer<Usuario> aoEntrar) {
        this.contexto = contexto;
        this.aoEntrar = aoEntrar;

        janela.setIconImages(Marca.iconesJanela());
        janela.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        janela.setMinimumSize(new Dimension(820, 560));
        janela.setSize(940, 620);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(painelMarca(), BorderLayout.WEST);

        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setCellRenderer(new RenderizadorPerfil());
        lista.setFixedCellHeight(64);
        // Largura fixa pequena faz as linhas acompanharem a lista; um nome longo não empurra a Energia para fora.
        lista.setFixedCellWidth(10);
        lista.getAccessibleContext().setAccessibleName("Perfis de estudante");
        lista.addListSelectionListener(e -> entrar.setEnabled(lista.getSelectedValue() != null));
        lista.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && lista.getSelectedValue() != null) {
                    entrarComSelecionado();
                }
            }
        });
        javax.swing.JScrollPane rolagem = new javax.swing.JScrollPane(lista,
                javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        rolagem.setBorder(BorderFactory.createLineBorder(Tema.LINHA));
        estado = new EstadoLista(rolagem);

        entrar.setEnabled(false);
        entrar.addActionListener(e -> entrarComSelecionado());
        criar.addActionListener(e -> criarPerfil());
        campoNome.addActionListener(e -> criarPerfil());
        campoNome.getAccessibleContext().setAccessibleName("Nome do novo estudante");

        JPanel conteudo = new JPanel(new GridBagLayout());
        conteudo.setBackground(Tema.FUNDO);
        conteudo.setBorder(BorderFactory.createEmptyBorder(40, 48, 36, 48));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;

        c.gridy = 0;
        conteudo.add(Formulario.titulo("Quem vai estudar hoje?", Tema.titulo()), c);
        c.gridy = 1;
        c.insets = new Insets(4, 0, 16, 0);
        conteudo.add(Formulario.secundario("Escolha seu perfil para continuar de onde parou."), c);
        c.gridy = 2;
        c.insets = new Insets(0, 0, 10, 0);
        conteudo.add(aviso, c);
        c.gridy = 3;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(0, 0, 12, 0);
        conteudo.add(estado.getPainel(), c);
        c.gridy = 4;
        c.weighty = 0;
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.EAST;
        conteudo.add(entrar, c);

        Formulario novo = new Formulario();
        erroNome = novo.adicionar("Novo estudante", true, linhaNovoPerfil(), null);
        c.gridy = 5;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(18, 0, 0, 0);
        JPanel separador = new JPanel(new BorderLayout());
        separador.setOpaque(false);
        separador.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.LINHA));
        separador.add(Box.createVerticalStrut(18), BorderLayout.NORTH);
        separador.add(novo.getPainel(), BorderLayout.CENTER);
        conteudo.add(separador, c);

        raiz.add(conteudo, BorderLayout.CENTER);
        janela.setContentPane(raiz);
        janela.setLocationRelativeTo(null);
        janela.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                janela.dispose();
                contexto.encerrar();
                System.exit(0);
            }
        });
    }

    public void exibir() {
        janela.setVisible(true);
        carregar();
    }

    public void mostrarSucesso(String mensagem) {
        aviso.mostrar(Aviso.Tipo.SUCESSO, mensagem);
    }

    public JFrame getJanela() {
        return janela;
    }

    /** Busca os perfis no banco (fora da EDT). */
    public void carregar() {
        estado.mostrarCarregando();
        entrar.setEnabled(false);
        contexto.executar(() -> contexto.usuarios().listarUsuarios(), this::exibirPerfis, erro -> {
            Botao tentar = new Botao("Tentar novamente", Botao.Estilo.SECUNDARIO);
            tentar.addActionListener(e -> carregar());
            estado.mostrarErro(Mensagens.de(erro), tentar);
        });
    }

    private void exibirPerfis(List<Usuario> usuarios) {
        modelo.clear();
        for (Usuario u : usuarios) {
            modelo.addElement(u);
        }
        if (usuarios.isEmpty()) {
            estado.mostrarVazio("Nenhum perfil ainda",
                    "Crie seu perfil abaixo para começar a organizar disciplinas e missões.", null);
            campoNome.requestFocusInWindow();
        } else {
            estado.mostrarConteudo();
            lista.setSelectedIndex(0);
            lista.requestFocusInWindow();
        }
    }

    private void entrarComSelecionado() {
        Usuario usuario = lista.getSelectedValue();
        if (usuario != null) {
            janela.setVisible(false);
            aoEntrar.accept(usuario);
        }
    }

    private void criarPerfil() {
        String nome = campoNome.getText().trim();
        if (nome.isEmpty()) {
            Formulario.erro(campoNome, erroNome, "Informe o nome do estudante.");
            campoNome.requestFocusInWindow();
            return;
        }
        if (nome.length() > 100) {
            Formulario.erro(campoNome, erroNome, "Use no máximo 100 caracteres.");
            return;
        }
        Formulario.erro(campoNome, erroNome, null);
        criar.setEnabled(false);
        contexto.executar(() -> contexto.usuarios().buscarPorId(contexto.usuarios().cadastrarUsuario(nome)),
                usuario -> {
                    criar.setEnabled(true);
                    campoNome.setText("");
                    aviso.mostrar(Aviso.Tipo.SUCESSO, "Perfil de " + usuario.getNome() + " criado.");
                    carregar();
                },
                erro -> {
                    criar.setEnabled(true);
                    Formulario.erro(campoNome, erroNome, Mensagens.de(erro));
                });
    }

    private JPanel linhaNovoPerfil() {
        JPanel linha = new JPanel(new BorderLayout(8, 0));
        linha.setOpaque(false);
        linha.add(campoNome, BorderLayout.CENTER);
        linha.add(criar, BorderLayout.EAST);
        return linha;
    }

    private JPanel painelMarca() {
        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setBackground(Tema.LATERAL);
        painel.setPreferredSize(new Dimension(320, 0));
        painel.setBorder(BorderFactory.createEmptyBorder(48, 40, 40, 32));

        JLabel simbolo = new JLabel(Marca.simbolo(64));
        JLabel nome = new JLabel(Marca.logotipoHtml(true, 30));
        JLabel frase = new JLabel(Formulario.quebrar("Organize disciplinas e prazos, "
                + "estude em sessões de foco e acompanhe seu progresso sem perder de vista a sua energia.", 236));
        frase.setFont(Tema.corpo().deriveFont(15f));
        frase.setForeground(Tema.LATERAL_SECUNDARIO);
        for (JLabel l : new JLabel[] {simbolo, nome, frase}) {
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        painel.add(simbolo);
        painel.add(Box.createVerticalStrut(20));
        painel.add(nome);
        painel.add(Box.createVerticalStrut(14));
        painel.add(frase);
        painel.add(Box.createVerticalGlue());
        JLabel rodape = new JLabel("Void Labs · UTFPR Santa Helena");
        rodape.setFont(Tema.pequena());
        rodape.setForeground(Tema.LATERAL_SECUNDARIO);
        rodape.setAlignmentX(Component.LEFT_ALIGNMENT);
        painel.add(rodape);
        return painel;
    }

    /** Linha da lista: nome, nível, XP e Energia do perfil. */
    private static class RenderizadorPerfil implements ListCellRenderer<Usuario> {
        @Override
        public Component getListCellRendererComponent(JList<? extends Usuario> lista, Usuario u, int indice,
                                                      boolean selecionado, boolean foco) {
            JPanel linha = new JPanel(new BorderLayout(12, 2));
            linha.setBackground(selecionado ? Tema.SELECAO : Tema.SUPERFICIE);
            linha.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.LINHA),
                    BorderFactory.createEmptyBorder(10, 16, 10, 16)));
            JLabel nome = new JLabel(u.getNome());
            nome.setFont(Tema.subtitulo());
            nome.setForeground(Tema.TEXTO);
            JLabel detalhe = Formulario.secundario("Nível " + u.getNivel() + " · " + u.getXpTotal() + " XP");
            JPanel textos = new JPanel(new BorderLayout());
            textos.setOpaque(false);
            textos.add(nome, BorderLayout.NORTH);
            textos.add(detalhe, BorderLayout.SOUTH);
            linha.add(textos, BorderLayout.CENTER);

            JPanel energia = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
            energia.setOpaque(false);
            JLabel rotulo = Formulario.secundario("Energia " + u.getEnergia());
            BarraProgresso barra = new BarraProgresso(Tema.corEnergia(u.getEnergia()), Tema.LINHA, 6);
            barra.setPreferredSize(new Dimension(80, 6));
            barra.definir(u.getEnergia(), 100, "Energia " + u.getEnergia() + " de 100");
            energia.add(rotulo);
            energia.add(barra);
            linha.add(energia, BorderLayout.EAST);
            linha.getAccessibleContext().setAccessibleName(u.getNome() + ", nível " + u.getNivel());
            return linha;
        }
    }
}
