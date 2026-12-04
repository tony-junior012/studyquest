package studyquest.view.componentes;

import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.io.Serializable;
import javax.swing.AbstractButton;
import javax.swing.ButtonModel;
import javax.swing.Icon;
import javax.swing.plaf.UIResource;
import studyquest.view.Tema;

/**
 * Ícones de caixa de seleção e de botão de opção no estilo do tema: contorno
 * neutro, preenchimento na cor da marca quando marcados e anel de foco
 * visível. Registrados por Tema.instalar().
 */
public class IconeEscolha implements Icon, UIResource, Serializable {

    private static final long serialVersionUID = 1L;
    private static final int LADO = 16;

    private final boolean redondo;

    private IconeEscolha(boolean redondo) {
        this.redondo = redondo;
    }

    public static Icon caixa() {
        return new IconeEscolha(false);
    }

    public static Icon opcao() {
        return new IconeEscolha(true);
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        AbstractButton b = (AbstractButton) c;
        ButtonModel m = b.getModel();
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x, y);
        boolean marcado = m.isSelected();
        boolean ativo = b.isEnabled();
        int arco = redondo ? LADO : 5;
        g2.setColor(marcado && ativo ? Tema.MARCA : Tema.SUPERFICIE);
        g2.fillRoundRect(0, 0, LADO - 1, LADO - 1, arco, arco);
        g2.setColor(!ativo ? Tema.LINHA : (marcado ? Tema.MARCA : (m.isRollover() ? Tema.TEXTO_SECUNDARIO : Tema.LINHA_FORTE)));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(0, 0, LADO - 1, LADO - 1, arco, arco);
        if (marcado) {
            g2.setColor(ativo ? java.awt.Color.WHITE : Tema.LINHA_FORTE);
            if (redondo) {
                g2.fillOval(5, 5, LADO - 11, LADO - 11);
            } else {
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawPolyline(new int[] {4, 7, 12}, new int[] {8, 11, 5}, 3);
            }
        }
        if (b.isFocusOwner()) {
            g2.setColor(new java.awt.Color(Tema.MARCA.getRed(), Tema.MARCA.getGreen(), Tema.MARCA.getBlue(), 90));
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(-2, -2, LADO + 3, LADO + 3, arco + 4, arco + 4);
        }
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return LADO;
    }

    @Override
    public int getIconHeight() {
        return LADO;
    }
}
