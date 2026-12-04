package studyquest.view.componentes;

import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.UIResource;
import javax.swing.plaf.basic.BasicSpinnerUI;
import studyquest.view.Tema;

/**
 * Campo numérico (JSpinner) com o desenho dos demais campos: borda
 * arredondada e setas finas no lugar dos botões cinzas do Metal. Setas do
 * teclado e da roda continuam funcionando. Registrado por Tema.instalar().
 */
public class CampoNumericoUI extends BasicSpinnerUI {

    private final FocusAdapter repintar = new FocusAdapter() {
        @Override
        public void focusGained(FocusEvent e) {
            spinner.repaint();
        }

        @Override
        public void focusLost(FocusEvent e) {
            spinner.repaint();
        }
    };

    /** Exigido pelo UIManager para criar a UI de cada JSpinner. */
    public static ComponentUI createUI(JComponent c) {
        return new CampoNumericoUI();
    }

    @Override
    public void installUI(JComponent c) {
        super.installUI(c);
        if (c.getBorder() == null || c.getBorder() instanceof UIResource) {
            c.setBorder(new BordaCampo());
        }
        c.setBackground(Tema.SUPERFICIE);
        c.setOpaque(false);
        prepararEditor(spinner.getEditor());
    }

    @Override
    protected void replaceEditor(JComponent antigo, JComponent novo) {
        super.replaceEditor(antigo, novo);
        prepararEditor(novo);
    }

    private void prepararEditor(JComponent editor) {
        if (editor instanceof JSpinner.DefaultEditor) {
            JTextField texto = ((JSpinner.DefaultEditor) editor).getTextField();
            texto.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
            texto.setOpaque(false); // o fundo arredondado (inclusive desabilitado) vem do próprio campo
            texto.setFont(Tema.corpo());
            texto.setForeground(Tema.TEXTO);
            texto.setDisabledTextColor(Tema.TEXTO_SECUNDARIO);
            texto.removeFocusListener(repintar);
            texto.addFocusListener(repintar);
            editor.setOpaque(false);
        }
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(c.isEnabled() ? Tema.SUPERFICIE : Tema.SUPERFICIE_SUAVE);
        g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 8, 8);
        g2.dispose();
        super.paint(g, c);
    }

    @Override
    protected Component createNextButton() {
        Component b = seta(true);
        b.setName("Spinner.nextButton");
        installNextButtonListeners(b);
        return b;
    }

    @Override
    protected Component createPreviousButton() {
        Component b = seta(false);
        b.setName("Spinner.previousButton");
        installPreviousButtonListeners(b);
        return b;
    }

    private JButton seta(final boolean cima) {
        JButton b = new JButton() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover() && isEnabled()) {
                    g2.setColor(Tema.MARCA_SUAVE);
                    g2.fillRoundRect(1, 0, getWidth() - 2, getHeight(), 6, 6);
                }
                g2.setColor(isEnabled() ? Tema.TEXTO_SECUNDARIO : Tema.LINHA_FORTE);
                g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                int d = cima ? -1 : 1;
                g2.drawPolyline(new int[] {cx - 3, cx, cx + 3}, new int[] {cy - d * 1, cy + d * 2, cy - d * 1}, 3);
                g2.dispose();
            }
        };
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusable(false);
        b.setOpaque(false);
        b.setRolloverEnabled(true);
        b.setBorder(BorderFactory.createEmptyBorder());
        b.setPreferredSize(new Dimension(18, 10));
        return b;
    }
}
