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
    private Color corPreenchimento;
    private final Color corTrilho;
    private final int altura;

    public BarraProgresso(Color corPreenchimento, Color corTrilho, int altura) {
        this.corPreenchimento = corPreenchimento;
        this.corTrilho = corTrilho;
        this.altura = altura;
        setOpaque(false);
    }

    /** Atualiza a barra; a descrição vira dica e texto acessível. */
    public void definir(int valor, int maximo, String descricao) {
        this.maximo = Math.max(1, maximo);
        this.valor = Math.max(0, Math.min(valor, this.maximo));
        setToolTipText(descricao);
        getAccessibleContext().setAccessibleDescription(descricao);
        repaint();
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
        int preenchido = (int) Math.round(w * (valor / (double) maximo));
        if (preenchido > 0) {
            g2.setColor(corPreenchimento);
            g2.fillRoundRect(0, y, Math.max(preenchido, altura), altura, altura, altura);
        }
        g2.dispose();
    }
}
