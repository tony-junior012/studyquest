package studyquest.view.componentes;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/**
 * Barra horizontal fina para XP e Energia. É só apresentação: o valor e o
 * máximo vêm do domínio (Usuario/ProgressoUsuario); nada é calculado aqui
 * além da proporção desenhada.
 */
public class BarraProgresso extends JComponent {

    private static final long serialVersionUID = 1L;

    private int valor;
    private int maximo = 1;
    /** Proporção desenhada agora (0 a 1); anima até valor/maximo. */
    private double exibida;
    private boolean definida;
    private javax.swing.Timer animacao;
    /** Brilho de chegada (0 = nenhum, 1 = máximo), usado quando o XP "pousa" na barra. */
    private double brilho;
    private Color corPreenchimento;
    private final Color corTrilho;
    private final int altura;

    public BarraProgresso(Color corPreenchimento, Color corTrilho, int altura) {
        this.corPreenchimento = corPreenchimento;
        this.corTrilho = corTrilho;
        this.altura = altura;
        setOpaque(false);
    }

    /**
     * Atualiza a barra; a descrição vira dica e texto acessível. Deve ser
     * chamada só com valores já confirmados pelo banco. Se o valor mudou, a
     * barra desliza até ele; na primeira exibição aparece direto.
     */
    public void definir(int valor, int maximo, String descricao) {
        int novoMaximo = Math.max(1, maximo);
        int novoValor = Math.max(0, Math.min(valor, novoMaximo));
        boolean mudou = definida && (novoValor != this.valor || novoMaximo != this.maximo);
        // Mudou de nível (novo máximo): a barra recomeça do zero em vez de "voltar".
        final double de = (novoMaximo != this.maximo) ? 0 : exibida;
        this.maximo = novoMaximo;
        this.valor = novoValor;
        definida = true;
        setToolTipText(descricao);
        getAccessibleContext().setAccessibleDescription(descricao);
        final double ate = novoValor / (double) novoMaximo;
        if (animacao != null) {
            animacao.stop();
        }
        if (mudou && isShowing()) {
            animacao = Movimento.animar(Movimento.BARRA, t -> {
                exibida = de + (ate - de) * t;
                repaint();
            }, null);
        } else {
            exibida = ate;
            repaint();
        }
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

    /** Pulso de brilho curto, para indicar que um valor chegou à barra. */
    public void destacar() {
        Movimento.animar(520, t -> {
            brilho = Math.sin(Math.PI * t);
            repaint();
        }, () -> {
            brilho = 0;
            repaint();
        });
    }

    public void definirCor(Color cor) {
        this.corPreenchimento = cor;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(120, altura);
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(40, altura);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int y = (getHeight() - altura) / 2;
        int w = getWidth();
        g2.setColor(corTrilho);
        g2.fillRoundRect(0, y, w, altura, altura, altura);
        int preenchido = (int) Math.round(w * exibida);
        if (brilho > 0) {
            // Halo em volta da barra inteira enquanto o pulso dura.
            int halo = (int) Math.round(3 * brilho);
            g2.setColor(new Color(corPreenchimento.getRed(), corPreenchimento.getGreen(), corPreenchimento.getBlue(),
                    (int) (90 * brilho)));
            g2.fillRoundRect(-halo, y - halo, w + 2 * halo, altura + 2 * halo, altura + 2 * halo, altura + 2 * halo);
            g2.setColor(corTrilho);
            g2.fillRoundRect(0, y, w, altura, altura, altura);
        }
        if (preenchido > 0) {
            g2.setColor(brilho > 0 ? Movimento.misturar(corPreenchimento, Color.WHITE, 0.35 * brilho) : corPreenchimento);
            g2.fillRoundRect(0, y, Math.max(preenchido, altura), altura, altura, altura);
        }
        g2.dispose();
    }
}
