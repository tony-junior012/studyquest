package studyquest.view.componentes;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;
import studyquest.view.Tema;

/**
 * Botão do StudyQuest, desenhado com as cores do tema. Mantém todo o
 * comportamento do JButton (teclado, foco, atalhos, acessibilidade).
 */
public class Botao extends JButton {

    private static final long serialVersionUID = 1L;

    /** Variações visuais conforme a importância da ação. */
    public enum Estilo {
        /** Ação principal da tela (uma por contexto). */
        PRIMARIO,
        /** Ações comuns. */
        SECUNDARIO,
        /** Ações destrutivas (excluir). */
        PERIGO,
        /** Ações discretas, sem contorno. */
        DISCRETO
    }

    private final Estilo estilo;
    /** 0 = repouso, 1 = mouse sobre: a cor de fundo transita em vez de trocar de uma vez. */
    private double sobre;
    /** 0 = solto, 1 = pressionado: o botão "afunda" levemente. */
    private double pressao;
    private javax.swing.Timer animSobre;
    private javax.swing.Timer animPressao;
    private boolean ultimoSobre;
    private boolean ultimoPressionado;

    public Botao(String texto, Estilo estilo) {
        super(texto);
        this.estilo = estilo;
        setFont(Tema.rotulo().deriveFont(13.5f));
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        setForeground(corTexto());
        getModel().addChangeListener(e -> reagir());
    }

    private void reagir() {
        boolean agoraSobre = getModel().isRollover() && isEnabled();
        boolean agoraPressionado = getModel().isArmed() && getModel().isPressed();
        if (agoraSobre != ultimoSobre) {
            ultimoSobre = agoraSobre;
            if (animSobre != null) {
                animSobre.stop();
            }
            final double de = sobre;
            final double ate = agoraSobre ? 1 : 0;
            animSobre = Movimento.animar(140, t -> {
                sobre = de + (ate - de) * t;
                repaint();
            }, null);
        }
        if (agoraPressionado != ultimoPressionado) {
            ultimoPressionado = agoraPressionado;
            if (animPressao != null) {
                animPressao.stop();
            }
            final double de = pressao;
            final double ate = agoraPressionado ? 1 : 0;
            animPressao = Movimento.animar(agoraPressionado ? 70 : 180, t -> {
                pressao = de + (ate - de) * (agoraPressionado ? t : Movimento.elastico(t));
                repaint();
            }, null);
        }
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width, 72), Math.max(d.height, 36));
    }

    @Override
    public Insets getInsets() {
        return new Insets(8, 16, 8, 16);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // Pressionado: escala até 96% em torno do centro (fundo e texto juntos).
        double escala = 1 - 0.04 * Math.max(0, Math.min(1, pressao));
        if (escala < 1) {
            g2.translate(getWidth() / 2.0, getHeight() / 2.0);
            g2.scale(escala, escala);
            g2.translate(-getWidth() / 2.0, -getHeight() / 2.0);
        }
        ButtonModel modelo = getModel();
        int w = getWidth();
        int h = getHeight();
        Color fundo = corFundo(modelo);
        if (fundo != null) {
            g2.setColor(fundo);
            g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
        }
        Color contorno = corContorno();
        if (contorno != null) {
            g2.setColor(contorno);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
        }
        if (isFocusOwner()) {
            // Anel de foco visível para quem navega pelo teclado.
            g2.setColor(new Color(Tema.MARCA.getRed(), Tema.MARCA.getGreen(), Tema.MARCA.getBlue(), 110));
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, w - 3, h - 3, 9, 9);
        }
        setForeground(isEnabled() ? corTexto() : Tema.LINHA_FORTE);
        super.paintComponent(g2);
        g2.dispose();
    }

    /** Fundo transitando entre repouso e "mouse sobre" (o pressionado é imediato). */
    private Color corFundo(ButtonModel modelo) {
        boolean pressionado = modelo.isArmed() && modelo.isPressed();
        if (!isEnabled() || pressionado || isSelected() || sobre <= 0) {
            return corFundo(modelo, false);
        }
        Color repouso = corFundo(modelo, false);
        Color destino = corFundo(modelo, true);
        if (repouso == null) {
            repouso = new Color(destino.getRed(), destino.getGreen(), destino.getBlue(), 0);
        }
        return Movimento.misturar(repouso, destino, sobre);
    }

    private Color corFundo(ButtonModel modelo, boolean sobre) {
        boolean pressionado = modelo.isArmed() && modelo.isPressed();
        if (!isEnabled()) {
            return (estilo == Estilo.PRIMARIO) ? Tema.LINHA : (estilo == Estilo.DISCRETO ? null : Tema.SUPERFICIE);
        }
        switch (estilo) {
            case PRIMARIO:
                return pressionado ? Tema.MARCA_ESCURA : (sobre ? new Color(0x0D5452) : Tema.MARCA);
            case PERIGO:
                return pressionado || sobre ? Tema.PERIGO_SUAVE : Tema.SUPERFICIE;
            case DISCRETO:
                // Selecionado = atalho/filtro aplicado (ex.: período "7 dias").
                return pressionado || sobre || isSelected() ? Tema.MARCA_SUAVE : null;
            default:
                return pressionado ? Tema.LINHA : (sobre ? Tema.SUPERFICIE_SUAVE : Tema.SUPERFICIE);
        }
    }

    private Color corContorno() {
        switch (estilo) {
            case PRIMARIO:
            case DISCRETO:
                return null;
            case PERIGO:
                return isEnabled() ? new Color(0xE2B4AE) : Tema.LINHA;
            default:
                return isEnabled() ? Tema.LINHA_FORTE : Tema.LINHA;
        }
    }

    private Color corTexto() {
        switch (estilo) {
            case PRIMARIO:
                return isEnabled() ? Color.WHITE : Tema.TEXTO_SECUNDARIO;
            case PERIGO:
                return Tema.PERIGO;
            case DISCRETO:
                return Tema.MARCA;
            default:
                return Tema.TEXTO;
        }
    }
}
