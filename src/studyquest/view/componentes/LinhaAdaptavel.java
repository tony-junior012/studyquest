package studyquest.view.componentes;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;

/**
 * Layout de barra com dois grupos: o primeiro à esquerda e o segundo à
 * direita. Quando os dois não cabem na mesma linha, o segundo desce para
 * uma linha própria (alinhado à direita) em vez de ser cortado.
 */
public class LinhaAdaptavel implements LayoutManager {

    private final int espacoHorizontal;
    private final int espacoVertical;

    public LinhaAdaptavel(int espacoHorizontal, int espacoVertical) {
        this.espacoHorizontal = espacoHorizontal;
        this.espacoVertical = espacoVertical;
    }

    @Override
    public void addLayoutComponent(String nome, Component c) {
        // Sem restrições: a ordem de inclusão define esquerda e direita.
    }

    @Override
    public void removeLayoutComponent(Component c) {
        // Nada a liberar.
    }

    private boolean cabeEmUmaLinha(Container pai, Component esquerda, Component direita) {
        Insets in = pai.getInsets();
        int largura = pai.getWidth() - in.left - in.right;
        return largura <= 0 || esquerda.getPreferredSize().width + espacoHorizontal
                + direita.getPreferredSize().width <= largura;
    }

    @Override
    public Dimension preferredLayoutSize(Container pai) {
        Insets in = pai.getInsets();
        if (pai.getComponentCount() < 2) {
            Dimension d = pai.getComponentCount() == 1 ? pai.getComponent(0).getPreferredSize() : new Dimension();
            return new Dimension(d.width + in.left + in.right, d.height + in.top + in.bottom);
        }
        Dimension e = pai.getComponent(0).getPreferredSize();
        Dimension d = pai.getComponent(1).getPreferredSize();
        if (cabeEmUmaLinha(pai, pai.getComponent(0), pai.getComponent(1))) {
            return new Dimension(e.width + espacoHorizontal + d.width + in.left + in.right,
                    Math.max(e.height, d.height) + in.top + in.bottom);
        }
        return new Dimension(Math.max(e.width, d.width) + in.left + in.right,
                e.height + espacoVertical + d.height + in.top + in.bottom);
    }

    @Override
    public Dimension minimumLayoutSize(Container pai) {
        return preferredLayoutSize(pai);
    }

    @Override
    public void layoutContainer(Container pai) {
        Insets in = pai.getInsets();
        int largura = pai.getWidth() - in.left - in.right;
        if (pai.getComponentCount() == 0) {
            return;
        }
        Component esquerda = pai.getComponent(0);
        Dimension e = esquerda.getPreferredSize();
        if (pai.getComponentCount() == 1) {
            esquerda.setBounds(in.left, in.top, Math.min(e.width, largura), e.height);
            return;
        }
        Component direita = pai.getComponent(1);
        Dimension d = direita.getPreferredSize();
        if (cabeEmUmaLinha(pai, esquerda, direita)) {
            int altura = Math.max(e.height, d.height);
            esquerda.setBounds(in.left, in.top + (altura - e.height) / 2, e.width, e.height);
            direita.setBounds(in.left + largura - d.width, in.top + (altura - d.height) / 2, d.width, d.height);
        } else {
            esquerda.setBounds(in.left, in.top, Math.min(e.width, largura), e.height);
            int w = Math.min(d.width, largura);
            direita.setBounds(in.left + largura - w, in.top + e.height + espacoVertical, w, d.height);
        }
    }
}
