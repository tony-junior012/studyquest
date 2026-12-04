package studyquest.view.componentes;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.JComponent;
import javax.swing.border.AbstractBorder;
import studyquest.view.Tema;

/**
 * Borda dos campos de formulário: neutra em repouso, na cor da marca com
 * foco e vermelha quando o campo tem erro de validação.
 */
public class BordaCampo extends AbstractBorder {

    private static final long serialVersionUID = 1L;

    /** Propriedade de cliente que marca o campo com erro. */
    public static final String ERRO = "studyquest.erro";

    /** Propriedade de cliente que marca o ponteiro sobre o campo (realce leve da borda). */
    public static final String SOBRE = "studyquest.sobre";

    /** Aplica a borda e o repintar ao ganhar/perder foco. */
    public static void aplicar(final JComponent campo) {
        campo.setBorder(new BordaCampo());
        campo.setBackground(Tema.SUPERFICIE);
        campo.setFont(Tema.corpo());
        campo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                campo.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                campo.repaint();
            }
        });
    }

    /** Marca ou desmarca o campo com erro (muda a cor da borda). */
    public static void definirErro(JComponent campo, boolean erro) {
        campo.putClientProperty(ERRO, erro ? Boolean.TRUE : null);
        campo.repaint();
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean erro = (c instanceof JComponent) && ((JComponent) c).getClientProperty(ERRO) != null;
        // Campos compostos (data, número) têm o foco num filho: a borda acompanha.
        Component dono = java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        boolean foco = dono != null && (dono == c || javax.swing.SwingUtilities.isDescendingFrom(dono, c));
        boolean sobre = (c instanceof JComponent) && ((JComponent) c).getClientProperty(SOBRE) != null;
        Color cor = erro ? Tema.PERIGO : (foco ? Tema.MARCA : (sobre && c.isEnabled() ? Tema.TEXTO_SECUNDARIO : Tema.LINHA_FORTE));
        g2.setColor(cor);
        g2.setStroke(new BasicStroke(foco || erro ? 1.6f : 1f));
        g2.drawRoundRect(x, y, w - 1, h - 1, 8, 8);
        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(7, 10, 7, 10);
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.set(7, 10, 7, 10);
        return insets;
    }
}
