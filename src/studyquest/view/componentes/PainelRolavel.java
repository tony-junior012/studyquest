package studyquest.view.componentes;

import java.awt.Dimension;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import javax.swing.JPanel;
import javax.swing.Scrollable;

/**
 * Painel para conteúdo com rolagem só vertical: acompanha a largura da área
 * visível, de modo que o conteúdo se ajusta ao redimensionar a janela em vez
 * de ser cortado à direita.
 */
public class PainelRolavel extends JPanel implements Scrollable {

    private static final long serialVersionUID = 1L;

    public PainelRolavel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visivel, int orientacao, int direcao) {
        return 16;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visivel, int orientacao, int direcao) {
        return Math.max(16, visivel.height - 32);
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        // Mantém a altura natural (conteúdo alinhado ao topo); rola quando não cabe.
        return false;
    }
}
