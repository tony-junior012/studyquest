package studyquest.view.componentes;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import studyquest.view.Tema;

/**
 * Barra de rolagem discreta: trilho claro, alça arredondada e sem setas.
 * Registrada no UIManager por Tema.instalar().
 */
public class BarraRolagemUI extends BasicScrollBarUI {

    /** Exigido pelo UIManager para criar a UI de cada JScrollBar. */
    public static ComponentUI createUI(JComponent c) {
        return new BarraRolagemUI();
    }

    @Override
    protected JButton createDecreaseButton(int orientacao) {
        return semBotao();
    }

    @Override
    protected JButton createIncreaseButton(int orientacao) {
        return semBotao();
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle trilho) {
        g.setColor(Tema.SUPERFICIE);
        g.fillRect(trilho.x, trilho.y, trilho.width, trilho.height);
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle alca) {
        if (alca.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isDragging || isThumbRollover() ? Tema.TEXTO_SECUNDARIO : Tema.LINHA_FORTE);
        int margem = 3;
        g2.fillRoundRect(alca.x + margem, alca.y + margem, alca.width - 2 * margem, alca.height - 2 * margem, 8, 8);
        g2.dispose();
    }

    private static JButton semBotao() {
        JButton b = new JButton();
        b.setPreferredSize(new Dimension(0, 0));
        b.setMinimumSize(new Dimension(0, 0));
        b.setMaximumSize(new Dimension(0, 0));
        return b;
    }
}
