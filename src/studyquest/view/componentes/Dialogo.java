package studyquest.view.componentes;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import studyquest.view.Tema;

/**
 * Estrutura comum dos diálogos modais: título, faixa de aviso, conteúdo e
 * rodapé com "Cancelar" e a ação principal. Esc fecha; Enter aciona a ação
 * principal. É usada por composição pelos formulários.
 */
public class Dialogo {

    private final JDialog janela;
    private final Aviso aviso = new Aviso();
    private final JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    private boolean confirmado;

    public Dialogo(Window dono, String titulo, String subtitulo, JComponent conteudo) {
        janela = new JDialog(dono, titulo, JDialog.ModalityType.APPLICATION_MODAL);
        janela.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        if (dono != null) {
            janela.setIconImages(dono.getIconImages());
        }

        JPanel raiz = new JPanel(new BorderLayout(0, 14));
        raiz.setBackground(Tema.SUPERFICIE);
        raiz.setBorder(BorderFactory.createEmptyBorder(22, 24, 18, 24));

        JPanel topo = new JPanel(new BorderLayout(0, 4));
        topo.setOpaque(false);
        topo.add(Formulario.titulo(titulo, Tema.subtitulo().deriveFont(18f)), BorderLayout.NORTH);
        if (subtitulo != null) {
            JLabel sub = Formulario.secundario("<html>" + Aviso.escapar(subtitulo) + "</html>");
            sub.setFont(Tema.corpo());
            topo.add(sub, BorderLayout.CENTER);
        }
        JPanel norte = new JPanel(new BorderLayout(0, 12));
        norte.setOpaque(false);
        norte.add(topo, BorderLayout.NORTH);
        norte.add(aviso, BorderLayout.SOUTH);
        raiz.add(norte, BorderLayout.NORTH);

        JScrollPane rolagem = new JScrollPane(conteudo);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.getViewport().setBackground(Tema.SUPERFICIE);
        rolagem.getVerticalScrollBar().setUnitIncrement(16);
        conteudo.setOpaque(false);
        raiz.add(rolagem, BorderLayout.CENTER);

        rodape.setOpaque(false);
        rodape.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        raiz.add(rodape, BorderLayout.SOUTH);
        janela.setContentPane(raiz);

        janela.getRootPane().registerKeyboardAction(e -> fechar(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    /** Define os botões do rodapé; a ação principal é o botão padrão (Enter). */
    public void definirAcoes(Botao cancelar, Botao principal) {
        rodape.removeAll();
        if (cancelar != null) {
            cancelar.addActionListener(e -> fechar());
            rodape.add(cancelar);
        }
        rodape.add(principal);
        janela.getRootPane().setDefaultButton(principal);
    }

    /** Acrescenta uma terceira ação, à esquerda das demais (ex.: "Descartar"). */
    public void adicionarAcaoExtra(Botao extra) {
        rodape.add(extra, 0);
    }

    /** Ajusta o tamanho e mostra o diálogo (bloqueia até fechar). */
    public void exibir(int largura) {
        janela.pack();
        int altura = Math.min(janela.getHeight(), 720);
        janela.setSize(largura, altura);
        janela.setMinimumSize(new java.awt.Dimension(Math.min(largura, 380), 240));
        janela.setLocationRelativeTo(janela.getOwner());
        janela.setVisible(true);
    }

    public void mostrarErro(String mensagem) {
        aviso.mostrar(Aviso.Tipo.ERRO, mensagem);
        janela.getContentPane().revalidate();
    }

    public void ocultarAviso() {
        aviso.ocultar();
    }

    /** Fecha registrando que a operação foi concluída com sucesso. */
    public void concluir() {
        confirmado = true;
        fechar();
    }

    public void fechar() {
        janela.dispose();
    }

    public boolean foiConfirmado() {
        return confirmado;
    }

    public JDialog getJanela() {
        return janela;
    }

    /**
     * Diálogo de confirmação com verbos claros. Para ações destrutivas, o
     * botão de confirmação usa o estilo de perigo e o foco inicial fica em
     * "Cancelar".
     *
     * @return true se o usuário confirmou
     */
    public static boolean confirmar(Window dono, String titulo, String mensagem,
                                    String textoConfirmar, boolean destrutivo) {
        JLabel texto = new JLabel("<html><div style='width:340px'>" + Aviso.escapar(mensagem) + "</div></html>");
        texto.setFont(Tema.corpo());
        texto.setForeground(Tema.TEXTO_SECUNDARIO);
        JPanel conteudo = new JPanel(new BorderLayout());
        conteudo.add(texto, BorderLayout.CENTER);
        final Dialogo dialogo = new Dialogo(dono, titulo, null, conteudo);
        Botao cancelar = new Botao("Cancelar", Botao.Estilo.SECUNDARIO);
        Botao confirmar = new Botao(textoConfirmar, destrutivo ? Botao.Estilo.PERIGO : Botao.Estilo.PRIMARIO);
        confirmar.addActionListener(e -> dialogo.concluir());
        dialogo.definirAcoes(cancelar, confirmar);
        if (destrutivo) {
            dialogo.getJanela().getRootPane().setDefaultButton(null);
            javax.swing.SwingUtilities.invokeLater(cancelar::requestFocusInWindow);
        }
        dialogo.exibir(440);
        return dialogo.foiConfirmado();
    }
}
