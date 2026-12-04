package studyquest.view.componentes;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import studyquest.model.Status;
import studyquest.view.Tema;

/**
 * Configuração visual comum das tabelas e renderizadores das colunas
 * especiais (status, dificuldade).
 */
public final class Tabelas {

    private Tabelas() {
        // Classe utilitária: não deve ser instanciada.
    }

    /** Aplica o estilo do tema: linhas altas, só divisórias horizontais, seleção única. */
    public static JScrollPane estilizar(JTable tabela) {
        tabela.setRowHeight(38);
        tabela.setShowVerticalLines(false);
        tabela.setShowHorizontalLines(true);
        tabela.setGridColor(Tema.LINHA);
        tabela.setIntercellSpacing(new Dimension(0, 1));
        tabela.setFillsViewportHeight(true);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setBackground(Tema.SUPERFICIE);
        tabela.setForeground(Tema.TEXTO);
        tabela.setFont(Tema.corpo());
        tabela.setAutoCreateRowSorter(false);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.setDefaultRenderer(Object.class, new CelulaTexto());

        JTableHeader cabecalho = tabela.getTableHeader();
        cabecalho.setPreferredSize(new Dimension(0, 34));
        cabecalho.setDefaultRenderer(new CelulaCabecalho());

        // Linha sob o mouse ganha um realce leve (mostra o que será selecionado).
        java.awt.event.MouseAdapter sobre = new java.awt.event.MouseAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                definirLinhaSobre(tabela, tabela.rowAtPoint(e.getPoint()));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                definirLinhaSobre(tabela, -1);
            }
        };
        tabela.addMouseMotionListener(sobre);
        tabela.addMouseListener(sobre);

        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createLineBorder(Tema.LINHA));
        rolagem.getViewport().setBackground(Tema.SUPERFICIE);
        return rolagem;
    }

    private static final String LINHA_SOBRE = "studyquest.linhaSobre";
    private static final String DESTAQUE = "studyquest.destaque";
    private static final Color FUNDO_SOBRE = new Color(0xF1F6F5);

    private static void definirLinhaSobre(JTable tabela, int linha) {
        Object atual = tabela.getClientProperty(LINHA_SOBRE);
        if (atual instanceof Integer && (Integer) atual == linha) {
            return;
        }
        tabela.putClientProperty(LINHA_SOBRE, linha);
        tabela.repaint();
    }

    /**
     * Destaca uma linha com um brilho âmbar que se desfaz (ex.: missão aberta
     * a partir do Painel), para o olho achar onde ela está.
     */
    public static void destacarLinha(final JTable tabela, final int linha) {
        Movimento.animar(1100, t -> {
            tabela.putClientProperty(DESTAQUE, new double[] {linha, t});
            tabela.repaint();
        }, () -> {
            tabela.putClientProperty(DESTAQUE, null);
            tabela.repaint();
        });
    }

    /** Fundo de uma célula conforme seleção, destaque animado e mouse sobre a linha. */
    public static Color fundoLinha(JTable t, int linha, boolean selecionada) {
        Color base = selecionada ? Tema.SELECAO : Tema.SUPERFICIE;
        Object sobre = t.getClientProperty(LINHA_SOBRE);
        if (!selecionada && sobre instanceof Integer && (Integer) sobre == linha) {
            base = FUNDO_SOBRE;
        }
        Object destaque = t.getClientProperty(DESTAQUE);
        if (destaque instanceof double[] && (int) ((double[]) destaque)[0] == linha) {
            return Movimento.misturar(Tema.XP_SUAVE, base, ((double[]) destaque)[1]);
        }
        return base;
    }

    /** Célula de texto com recuo e texto secundário para valores vazios. */
    public static class CelulaTexto extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean selecionada,
                                                       boolean foco, int linha, int coluna) {
            super.getTableCellRendererComponent(t, valor, selecionada, false, linha, coluna);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            boolean vazio = valor == null || "—".equals(valor);
            setForeground(vazio ? Tema.TEXTO_SECUNDARIO : Tema.TEXTO);
            setBackground(fundoLinha(t, linha, selecionada));
            setText(valor == null ? "—" : valor.toString());
            // Texto cortado por falta de largura: a dica mostra o valor completo.
            int largura = t.getColumnModel().getColumn(coluna).getWidth() - 24;
            boolean cortado = !vazio && getFontMetrics(getFont()).stringWidth(getText()) > largura;
            setToolTipText(cortado ? getText() : null);
            return this;
        }
    }

    private static class CelulaCabecalho extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean selecionada,
                                                       boolean foco, int linha, int coluna) {
            super.getTableCellRendererComponent(t, valor, false, false, linha, coluna);
            setFont(Tema.rotulo());
            setForeground(Tema.TEXTO_SECUNDARIO);
            setBackground(Tema.SUPERFICIE_SUAVE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.LINHA),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }

    /** Selo colorido do status da tarefa (Pendente, Atrasada, Concluída). */
    public static TableCellRenderer seloStatus() {
        return new TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean selecionada,
                                                           boolean foco, int linha, int coluna) {
                Status status = (Status) valor;
                Selo selo = new Selo(status == null ? "" : status.getValor(), corTexto(status), corFundo(status));
                selo.setBackground(fundoLinha(t, linha, selecionada));
                return selo;
            }
        };
    }

    public static Color corTexto(Status status) {
        if (status == Status.ATRASADA) {
            return Tema.PERIGO;
        }
        return (status == Status.CONCLUIDA) ? Tema.SUCESSO : Tema.MARCA;
    }

    public static Color corFundo(Status status) {
        if (status == Status.ATRASADA) {
            return Tema.PERIGO_SUAVE;
        }
        return (status == Status.CONCLUIDA) ? Tema.SUCESSO_SUAVE : Tema.MARCA_SUAVE;
    }

    /** Dificuldade de 1 a 5 desenhada como pontos preenchidos. */
    public static TableCellRenderer pontosDificuldade() {
        return new TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean selecionada,
                                                           boolean foco, int linha, int coluna) {
                Pontos pontos = new Pontos(valor == null ? 0 : (Integer) valor);
                pontos.setBackground(fundoLinha(t, linha, selecionada));
                return pontos;
            }
        };
    }

    /** Pílula com texto, usada no status. */
    public static class Selo extends JLabel {
        private static final long serialVersionUID = 1L;
        private final Color fundoSelo;

        public Selo(String texto, Color corTexto, Color fundoSelo) {
            super(texto);
            this.fundoSelo = fundoSelo;
            setOpaque(true);
            setFont(Tema.rotulo());
            setForeground(corTexto);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRect(0, 0, getWidth(), getHeight());
            int largura = getFontMetrics(getFont()).stringWidth(getText()) + 18;
            int altura = 22;
            g2.setColor(fundoSelo);
            g2.fillRoundRect(8, (getHeight() - altura) / 2, largura, altura, altura, altura);
            g2.setColor(getForeground());
            g2.setFont(getFont());
            int base = (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
            g2.drawString(getText(), 17, base);
            g2.dispose();
        }
    }

    private static class Pontos extends JLabel {
        private static final long serialVersionUID = 1L;
        private final int valor;

        Pontos(int valor) {
            this.valor = valor;
            setOpaque(true);
            getAccessibleContext().setAccessibleName("Dificuldade " + valor + " de 5");
            setToolTipText("Dificuldade " + valor + " de 5");
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRect(0, 0, getWidth(), getHeight());
            int y = getHeight() / 2 - 4;
            for (int i = 0; i < 5; i++) {
                g2.setColor(i < valor ? Tema.XP : Tema.LINHA);
                g2.fillOval(12 + i * 13, y, 8, 8);
            }
            g2.dispose();
        }
    }
}
