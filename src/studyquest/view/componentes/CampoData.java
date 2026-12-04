package studyquest.view.componentes;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import studyquest.view.Tema;

/**
 * Campo de data de calendário (dd/MM/aaaa) com botão que abre o
 * {@link Calendario}. O valor é sempre um {@link LocalDate}; o texto é só
 * apresentação. Digitar continua possível (útil pelo teclado), com
 * validação estrita: 31/02 é inválido, não vira 28/02.
 */
public class CampoData extends JPanel {

    private static final long serialVersionUID = 1L;

    /** Formato exibido e aceito. */
    public static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final JTextField texto = new JTextField(9);
    private final JButton abrir = new BotaoCalendario();
    private final List<Runnable> aoMudar = new ArrayList<>();
    private JPopupMenu popup;
    private LocalDate ultimoValor;

    public CampoData(String nomeAcessivel) {
        super(new BorderLayout(2, 0));
        setBorder(new BordaCampo());
        setBackground(Tema.SUPERFICIE);
        setOpaque(false);
        texto.setBorder(BorderFactory.createEmptyBorder());
        texto.setFont(Tema.corpo());
        texto.setBackground(Tema.SUPERFICIE);
        texto.getAccessibleContext().setAccessibleName(nomeAcessivel);
        texto.getAccessibleContext().setAccessibleDescription("Data no formato dia/mês/ano. Alt+seta para baixo abre o calendário.");
        texto.setToolTipText("dd/mm/aaaa · Alt+↓ abre o calendário");
        add(texto, BorderLayout.CENTER);
        add(abrir, BorderLayout.EAST);

        abrir.addActionListener(e -> abrirCalendario());
        texto.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, InputEvent.ALT_DOWN_MASK), "calendario");
        texto.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_F4, 0), "calendario");
        texto.getActionMap().put("calendario", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                abrirCalendario();
            }
        });
        texto.addActionListener(e -> confirmarDigitacao());
        texto.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
                confirmarDigitacao();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(isEnabled() ? Tema.SUPERFICIE : Tema.SUPERFICIE_SUAVE);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width, 150), d.height);
    }

    /** Data informada, ou null se vazia ou inválida. */
    public LocalDate getData() {
        return interpretar(texto.getText());
    }

    /** O campo tem texto que não é uma data válida? */
    public boolean temTextoInvalido() {
        return !texto.getText().trim().isEmpty() && getData() == null;
    }

    public void setData(LocalDate data) {
        texto.setText(data == null ? "" : data.format(FORMATO));
        ultimoValor = data;
    }

    /** Chamado quando a data muda pelo calendário, Enter ou saída do campo. */
    public void aoMudar(Runnable acao) {
        aoMudar.add(acao);
    }

    @Override
    public void setEnabled(boolean habilitado) {
        super.setEnabled(habilitado);
        texto.setEnabled(habilitado);
        abrir.setEnabled(habilitado);
    }

    /** Campo de texto interno (rótulos e foco). */
    public JTextField getCampoTexto() {
        return texto;
    }

    /** Converte "dd/MM/aaaa" em LocalDate; null se inválido. */
    public static LocalDate interpretar(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(valor.trim(), FORMATO);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private void confirmarDigitacao() {
        LocalDate atual = getData();
        if (atual != null) {
            texto.setText(atual.format(FORMATO)); // normaliza a exibição (espaços extras)
        }
        notificarSeMudou(atual);
    }

    private void notificarSeMudou(LocalDate atual) {
        boolean mudou = atual == null ? ultimoValor != null || temTextoInvalido() : !atual.equals(ultimoValor);
        ultimoValor = atual;
        if (mudou) {
            for (Runnable r : aoMudar) {
                r.run();
            }
        }
    }

    private void abrirCalendario() {
        if (!isEnabled()) {
            return;
        }
        LocalDate atual = getData();
        popup = new JPopupMenu();
        popup.setBorder(BorderFactory.createLineBorder(Tema.LINHA_FORTE));
        final Calendario calendario = new Calendario(atual, LocalDate.now(), data -> {
            setData(data);
            popup.setVisible(false);
            texto.requestFocusInWindow();
            ultimoValor = null; // força a notificação
            notificarSeMudou(data);
        });
        calendario.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "fechar");
        calendario.getActionMap().put("fechar", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                popup.setVisible(false);
                texto.requestFocusInWindow();
            }
        });
        popup.add(calendario);
        popup.setFocusable(true);
        popup.show(this, 0, getHeight() + 4);
        SwingUtilities.invokeLater(calendario::focar);
    }

    /** Calendário visível neste momento (para testes). */
    JPopupMenu getPopup() {
        return popup;
    }

    /** Botão com ícone de calendário desenhado (sem imagens externas). */
    private static class BotaoCalendario extends JButton {
        private static final long serialVersionUID = 1L;

        BotaoCalendario() {
            setIcon(new Icon() {
                @Override
                public void paintIcon(Component c, Graphics g, int x, int y) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(c.isEnabled() ? Tema.MARCA : Tema.LINHA_FORTE);
                    g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawRoundRect(x + 1, y + 3, 14, 12, 3, 3);
                    g2.drawLine(x + 1, y + 7, x + 15, y + 7);
                    g2.drawLine(x + 5, y + 1, x + 5, y + 4);
                    g2.drawLine(x + 11, y + 1, x + 11, y + 4);
                    g2.fillRect(x + 4, y + 10, 2, 2);
                    g2.fillRect(x + 8, y + 10, 2, 2);
                    g2.dispose();
                }

                @Override
                public int getIconWidth() {
                    return 17;
                }

                @Override
                public int getIconHeight() {
                    return 17;
                }
            });
            setToolTipText("Abrir calendário (Alt+↓)");
            getAccessibleContext().setAccessibleName("Abrir calendário");
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusable(false); // Alt+↓ no campo abre pelo teclado
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 2));
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (getModel().isRollover() && isEnabled()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Tema.MARCA_SUAVE);
                g2.fillRoundRect(0, -2, getWidth(), getHeight() + 4, 6, 6);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
