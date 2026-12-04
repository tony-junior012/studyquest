package studyquest.view.componentes;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import studyquest.view.Tema;

/**
 * Calendário mensal em português do Brasil (semana começando no domingo).
 * Navega por mês e por ano, destaca hoje e a data escolhida e funciona pelo
 * teclado: setas mudam o dia, PageUp/PageDown o mês, Shift+PageUp/PageDown
 * o ano, Home vai para hoje, Enter/Espaço escolhem.
 *
 * <p>Só apresenta e devolve {@link LocalDate}; não impõe restrições de data
 * (as regras ficam no domínio).</p>
 */
public class Calendario extends JPanel {

    private static final long serialVersionUID = 1L;
    static final Locale PT_BR = new Locale("pt", "BR");
    private static final DateTimeFormatter EXTENSO = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' uuuu", PT_BR);

    private final Consumer<LocalDate> aoEscolher;
    private final JLabel tituloMes = new JLabel("", SwingConstants.CENTER);
    private final Grade grade = new Grade();
    private final LocalDate hoje;
    private LocalDate selecionada;
    private LocalDate cursor;
    private YearMonth mes;

    public Calendario(LocalDate selecionada, LocalDate hoje, Consumer<LocalDate> aoEscolher) {
        super(new BorderLayout(0, 8));
        this.hoje = hoje;
        this.selecionada = selecionada;
        this.aoEscolher = aoEscolher;
        this.cursor = selecionada != null ? selecionada : hoje;
        this.mes = YearMonth.from(cursor);
        setBackground(Tema.SUPERFICIE);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 10, 12));

        JPanel topo = new JPanel(new BorderLayout(4, 0));
        topo.setOpaque(false);
        JPanel antes = new JPanel(new GridLayout(1, 2, 2, 0));
        antes.setOpaque(false);
        antes.add(navegacao("«", "Ano anterior (Shift+PageUp)", 0, -1));
        antes.add(navegacao("‹", "Mês anterior (PageUp)", -1, 0));
        JPanel depois = new JPanel(new GridLayout(1, 2, 2, 0));
        depois.setOpaque(false);
        depois.add(navegacao("›", "Próximo mês (PageDown)", 1, 0));
        depois.add(navegacao("»", "Próximo ano (Shift+PageDown)", 0, 1));
        tituloMes.setFont(Tema.subtitulo());
        tituloMes.setForeground(Tema.TEXTO);
        topo.add(antes, BorderLayout.WEST);
        topo.add(tituloMes, BorderLayout.CENTER);
        topo.add(depois, BorderLayout.EAST);
        add(topo, BorderLayout.NORTH);
        add(grade, BorderLayout.CENTER);

        Botao botaoHoje = new Botao("Hoje", Botao.Estilo.DISCRETO);
        botaoHoje.setToolTipText("Escolher a data de hoje (" + hoje.format(DateTimeFormatter.ofPattern("dd/MM/uuuu")) + ")");
        botaoHoje.addActionListener(e -> escolher(hoje));
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.add(botaoHoje, BorderLayout.WEST);
        JLabel dica = new JLabel("Setas e Enter também funcionam");
        dica.setFont(Tema.pequena());
        dica.setForeground(Tema.TEXTO_SECUNDARIO);
        rodape.add(dica, BorderLayout.EAST);
        add(rodape, BorderLayout.SOUTH);
        atualizar();
    }

    /** Coloca o foco do teclado na grade de dias. */
    public void focar() {
        grade.requestFocusInWindow();
    }

    /** Mês exibido (para testes e acessibilidade). */
    public YearMonth getMes() {
        return mes;
    }

    /** Dia sob o cursor do teclado. */
    public LocalDate getDiaEmDestaque() {
        return cursor;
    }

    /** Move o cursor; se sair do mês, o mês acompanha. */
    public void moverCursor(LocalDate data) {
        YearMonth anterior = mes;
        cursor = data;
        mes = YearMonth.from(data);
        if (!mes.equals(anterior)) {
            grade.deslizar(mes.isAfter(anterior) ? 1 : -1);
        }
        atualizar();
    }

    /** Primeiro dia mostrado na grade: o domingo da semana do dia 1. */
    static LocalDate inicioDaGrade(YearMonth mes) {
        LocalDate primeiro = mes.atDay(1);
        int recuo = primeiro.getDayOfWeek().getValue() % 7; // domingo = 0
        return primeiro.minusDays(recuo);
    }

    private Botao navegacao(String texto, String dica, final int meses, final int anos) {
        Botao b = new Botao(texto, Botao.Estilo.DISCRETO) {
            private static final long serialVersionUID = 1L;

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(32, 32);
            }

            @Override
            public java.awt.Insets getInsets() {
                return new java.awt.Insets(0, 0, 0, 0);
            }
        };
        b.setFont(Tema.subtitulo().deriveFont(17f));
        b.setToolTipText(dica);
        b.getAccessibleContext().setAccessibleName(dica);
        b.addActionListener(e -> {
            moverCursor(cursor.plusMonths(meses).plusYears(anos));
            focar();
        });
        return b;
    }

    private void escolher(LocalDate data) {
        selecionada = data;
        cursor = data;
        mes = YearMonth.from(data);
        atualizar();
        aoEscolher.accept(data);
    }

    private void atualizar() {
        String nomeMes = mes.getMonth().getDisplayName(TextStyle.FULL, PT_BR);
        tituloMes.setText(Character.toUpperCase(nomeMes.charAt(0)) + nomeMes.substring(1) + " de " + mes.getYear());
        String descricao = cursor.format(EXTENSO) + (cursor.equals(selecionada) ? ", selecionada" : "")
                + (cursor.equals(hoje) ? ", hoje" : "");
        grade.getAccessibleContext().setAccessibleDescription(descricao);
        grade.setToolTipText(null);
        grade.repaint();
    }

    /** Grade 7 x 6 de dias, desenhada (mais leve e precisa que 42 botões). */
    private class Grade extends JComponent {
        private static final long serialVersionUID = 1L;
        private static final int LARGURA = 38;
        private static final int ALTURA = 32;
        private static final int CABECALHO = 24;
        private LocalDate sobre;
        /** Troca de mês: 0 = começando a entrar, 1 = no lugar. */
        private float deslize = 1f;
        private int direcao;
        private javax.swing.Timer animacao;

        void deslizar(int sentido) {
            direcao = sentido;
            if (animacao != null) {
                animacao.stop();
            }
            animacao = Movimento.animar(220, t -> {
                deslize = (float) t;
                repaint();
            }, null);
        }

        @Override
        public javax.accessibility.AccessibleContext getAccessibleContext() {
            // JComponent puro não cria contexto acessível; a descrição anuncia o dia em destaque.
            if (accessibleContext == null) {
                accessibleContext = new AccessibleJComponent() {
                    private static final long serialVersionUID = 1L;

                    @Override
                    public javax.accessibility.AccessibleRole getAccessibleRole() {
                        return javax.accessibility.AccessibleRole.TABLE;
                    }
                };
            }
            return accessibleContext;
        }

        Grade() {
            setFocusable(true);
            setPreferredSize(new Dimension(LARGURA * 7, CABECALHO + ALTURA * 6));
            getAccessibleContext().setAccessibleName("Dias do mês");
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    LocalDate d = diaEm(e.getX(), e.getY());
                    if (d != null) {
                        escolher(d);
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    sobre = null;
                    repaint();
                }
            });
            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    LocalDate d = diaEm(e.getX(), e.getY());
                    if (d == null ? sobre != null : !d.equals(sobre)) {
                        sobre = d;
                        setCursor(java.awt.Cursor.getPredefinedCursor(d != null
                                ? java.awt.Cursor.HAND_CURSOR : java.awt.Cursor.DEFAULT_CURSOR));
                        repaint();
                    }
                }
            });
            addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    teclar(e);
                }
            });
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaint();
                }
            });
        }

        private void teclar(KeyEvent e) {
            boolean shift = e.isShiftDown();
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT:
                    moverCursor(cursor.minusDays(1));
                    break;
                case KeyEvent.VK_RIGHT:
                    moverCursor(cursor.plusDays(1));
                    break;
                case KeyEvent.VK_UP:
                    moverCursor(cursor.minusWeeks(1));
                    break;
                case KeyEvent.VK_DOWN:
                    moverCursor(cursor.plusWeeks(1));
                    break;
                case KeyEvent.VK_PAGE_UP:
                    moverCursor(shift ? cursor.minusYears(1) : cursor.minusMonths(1));
                    break;
                case KeyEvent.VK_PAGE_DOWN:
                    moverCursor(shift ? cursor.plusYears(1) : cursor.plusMonths(1));
                    break;
                case KeyEvent.VK_HOME:
                    moverCursor(hoje);
                    break;
                case KeyEvent.VK_ENTER:
                case KeyEvent.VK_SPACE:
                    escolher(cursor);
                    break;
                default:
                    return;
            }
            e.consume();
        }

        private LocalDate diaEm(int x, int y) {
            int x0 = (getWidth() - LARGURA * 7) / 2;
            int col = (x - x0) / LARGURA;
            int lin = (y - CABECALHO) / ALTURA;
            if (x < x0 || col > 6 || y < CABECALHO || lin > 5) {
                return null;
            }
            return inicioDaGrade(mes).plusDays(lin * 7L + col);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int x0 = (getWidth() - LARGURA * 7) / 2;

            g2.setFont(Tema.rotulo().deriveFont(11.5f));
            g2.setColor(Tema.TEXTO_SECUNDARIO);
            FontMetrics fmCab = g2.getFontMetrics();
            DayOfWeek dia = DayOfWeek.SUNDAY;
            for (int c = 0; c < 7; c++) {
                String nome = dia.getDisplayName(TextStyle.SHORT, PT_BR).replace(".", "");
                nome = Character.toUpperCase(nome.charAt(0)) + nome.substring(1);
                g2.drawString(nome, x0 + c * LARGURA + (LARGURA - fmCab.stringWidth(nome)) / 2, 16);
                dia = dia.plus(1);
            }

            if (deslize < 1f) {
                // O mês novo entra pelo lado da navegação (próximo = da direita).
                g2.setComposite(java.awt.AlphaComposite.SrcOver.derive(Math.max(0f, deslize)));
                g2.translate(Math.round(direcao * 28 * (1 - deslize)), 0);
            }
            Font normal = Tema.corpo();
            Font forte = normal.deriveFont(Font.BOLD);
            LocalDate d = inicioDaGrade(mes);
            for (int lin = 0; lin < 6; lin++) {
                for (int col = 0; col < 7; col++, d = d.plusDays(1)) {
                    int x = x0 + col * LARGURA;
                    int y = CABECALHO + lin * ALTURA;
                    boolean doMes = YearMonth.from(d).equals(mes);
                    boolean escolhida = d.equals(selecionada);
                    boolean ehHoje = d.equals(hoje);
                    int bx = x + 3;
                    int by = y + 2;
                    int bw = LARGURA - 6;
                    int bh = ALTURA - 4;
                    if (escolhida) {
                        g2.setColor(Tema.MARCA);
                        g2.fillRoundRect(bx, by, bw, bh, 8, 8);
                    } else if (d.equals(sobre)) {
                        g2.setColor(Tema.MARCA_SUAVE);
                        g2.fillRoundRect(bx, by, bw, bh, 8, 8);
                    }
                    if (ehHoje && !escolhida) {
                        g2.setColor(Tema.MARCA);
                        g2.setStroke(new BasicStroke(1.2f));
                        g2.drawRoundRect(bx, by, bw - 1, bh - 1, 8, 8);
                    }
                    if (isFocusOwner() && d.equals(cursor)) {
                        g2.setColor(escolhida ? Color.WHITE : Tema.XP);
                        g2.setStroke(new BasicStroke(2f));
                        g2.drawRoundRect(bx + 1, by + 1, bw - 3, bh - 3, 7, 7);
                    }
                    String n = String.valueOf(d.getDayOfMonth());
                    g2.setFont(escolhida || ehHoje ? forte : normal);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.setColor(escolhida ? Color.WHITE : (doMes ? Tema.TEXTO : Tema.LINHA_FORTE));
                    g2.drawString(n, x + (LARGURA - fm.stringWidth(n)) / 2,
                            y + (ALTURA + fm.getAscent() - fm.getDescent()) / 2);
                }
            }
            g2.dispose();
        }
    }
}
