package studyquest.view.componentes;

import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.UIResource;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import studyquest.view.Tema;

/**
 * Caixa de seleção com o mesmo desenho dos campos de texto: borda
 * arredondada, seta discreta, sem o realce azul do Metal no valor atual.
 * Registrada no UIManager por Tema.instalar().
 */
public class CaixaSelecaoUI extends BasicComboBoxUI {

    private final MouseAdapter sobre = new MouseAdapter() {
        @Override
        public void mouseEntered(MouseEvent e) {
            definirSobre(true);
        }

        @Override
        public void mouseExited(MouseEvent e) {
            definirSobre(false);
        }
    };

    /** Exigido pelo UIManager para criar a UI de cada JComboBox. */
    public static ComponentUI createUI(JComponent c) {
        return new CaixaSelecaoUI();
    }

    @Override
    @SuppressWarnings("unchecked") // JComboBox é genérico só na API; o renderizador aceita Object
    public void installUI(JComponent c) {
        super.installUI(c);
        if (c.getBorder() == null || c.getBorder() instanceof UIResource) {
            BordaCampo.aplicar(c);
        }
        c.setBackground(Tema.SUPERFICIE);
        c.setFont(Tema.corpo());
        c.addMouseListener(sobre);
        if (comboBox.getRenderer() == null || comboBox.getRenderer() instanceof UIResource) {
            comboBox.setRenderer(new Renderizador());
        }
    }

    @Override
    public void uninstallUI(JComponent c) {
        c.removeMouseListener(sobre);
        super.uninstallUI(c);
    }

    private void definirSobre(boolean valor) {
        comboBox.putClientProperty(BordaCampo.SOBRE, valor ? Boolean.TRUE : null);
        comboBox.repaint();
    }

    @Override
    protected JButton createArrowButton() {
        JButton seta = new JButton() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(comboBox.isEnabled() ? Tema.TEXTO_SECUNDARIO : Tema.LINHA_FORTE);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                g2.drawPolyline(new int[] {cx - 4, cx, cx + 4}, new int[] {cy - 2, cy + 2, cy - 2}, 3);
                g2.dispose();
            }
        };
        seta.setName("ComboBox.arrowButton");
        seta.setContentAreaFilled(false);
        seta.setBorderPainted(false);
        seta.setFocusable(false);
        seta.setOpaque(false);
        seta.setBorder(BorderFactory.createEmptyBorder());
        seta.setPreferredSize(new Dimension(24, 20));
        return seta;
    }

    @Override
    protected ComboPopup createPopup() {
        BasicComboPopup popup = new BasicComboPopup(comboBox);
        popup.setBorder(BorderFactory.createLineBorder(Tema.LINHA_FORTE));
        return popup;
    }

    @Override
    public void paintCurrentValueBackground(Graphics g, Rectangle limites, boolean temFoco) {
        g.setColor(comboBox.isEnabled() ? Tema.SUPERFICIE : Tema.SUPERFICIE_SUAVE);
        g.fillRect(limites.x, limites.y, limites.width, limites.height);
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        // Fundo arredondado sob a borda (o Basic pinta um retângulo cheio).
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(c.isEnabled() ? Tema.SUPERFICIE : Tema.SUPERFICIE_SUAVE);
        g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 8, 8);
        g2.dispose();
        hasFocus = false; // o foco aparece na borda, não como seleção do valor
        super.paint(g, c);
    }

    @Override
    public void update(Graphics g, JComponent c) {
        paint(g, c); // não pinta o fundo retangular padrão
    }

    /** Itens com respiro na lista aberta; o valor atual usa o recuo da borda. */
    static class Renderizador extends DefaultListCellRenderer implements UIResource {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                      boolean selecionado, boolean foco) {
            super.getListCellRendererComponent(lista, valor, indice, selecionado, foco);
            setBorder(indice < 0 ? BorderFactory.createEmptyBorder()
                    : BorderFactory.createEmptyBorder(6, 10, 6, 10));
            if (indice < 0) {
                setBackground(Tema.SUPERFICIE);
                setForeground(lista.isEnabled() ? Tema.TEXTO : Tema.TEXTO_SECUNDARIO);
            }
            return this;
        }
    }
}
