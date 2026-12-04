package studyquest.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;

/**
 * Identidade visual do StudyQuest: paleta, tipografia e configuração do Swing.
 * Todas as telas usam estas constantes, para manter a interface consistente.
 *
 * <p>Paleta: teal profundo (marca, foco, estudo), âmbar (XP, conquista) e
 * neutros quentes de papel. Os textos sobre fundo claro têm contraste
 * mínimo de 4,5:1.</p>
 */
public final class Tema {

    // Neutros
    public static final Color FUNDO = new Color(0xF5F3EE);
    public static final Color SUPERFICIE = Color.WHITE;
    public static final Color SUPERFICIE_SUAVE = new Color(0xFAF9F6);
    public static final Color TEXTO = new Color(0x1D2228);
    public static final Color TEXTO_SECUNDARIO = new Color(0x59606A);
    public static final Color LINHA = new Color(0xE3DFD6);
    public static final Color LINHA_FORTE = new Color(0xC9C3B6);

    // Marca
    public static final Color MARCA = new Color(0x0F5F5C);
    public static final Color MARCA_ESCURA = new Color(0x0A4542);
    public static final Color MARCA_SUAVE = new Color(0xE1EEEC);
    /** Linha selecionada em listas e tabelas (contraste visível sobre o branco). */
    public static final Color SELECAO = new Color(0xCFE4E0);

    // Gamificação
    public static final Color XP = new Color(0xD3951B);
    public static final Color XP_TEXTO = new Color(0x8A5D06);
    public static final Color XP_SUAVE = new Color(0xF7ECD4);
    public static final Color ENERGIA_ALTA = new Color(0x2F8F5B);
    public static final Color ENERGIA_MEDIA = new Color(0xC9862A);
    public static final Color ENERGIA_BAIXA = new Color(0xC2453D);

    // Estados
    public static final Color PERIGO = new Color(0xB0362E);
    public static final Color PERIGO_SUAVE = new Color(0xF8E5E2);
    public static final Color SUCESSO = new Color(0x2B7349);
    public static final Color SUCESSO_SUAVE = new Color(0xE2F0E6);
    public static final Color ALERTA = new Color(0x8C5A0B);
    public static final Color ALERTA_SUAVE = new Color(0xFBF0D9);

    // Barra lateral
    public static final Color LATERAL = new Color(0x14302D);
    public static final Color LATERAL_ATIVO = new Color(0x21463F);
    public static final Color LATERAL_TEXTO = new Color(0xE7EFED);
    public static final Color LATERAL_SECUNDARIO = new Color(0xA3B9B5);

    /** Espaçamento base (múltiplos de 4 px). */
    public static final int ESPACO = 8;

    private static final String FAMILIA = escolherFamilia();

    private Tema() {
        // Classe de constantes: não deve ser instanciada.
    }

    /** Fonte do tema no tamanho informado. */
    public static Font fonte(int estilo, float tamanho) {
        return new Font(FAMILIA, estilo, Math.round(tamanho)).deriveFont(tamanho);
    }

    public static Font titulo() {
        return fonte(Font.BOLD, 22f);
    }

    public static Font subtitulo() {
        return fonte(Font.BOLD, 15f);
    }

    public static Font corpo() {
        return fonte(Font.PLAIN, 14f);
    }

    public static Font pequena() {
        return fonte(Font.PLAIN, 12.5f);
    }

    public static Font rotulo() {
        return fonte(Font.BOLD, 12.5f);
    }

    public static Font numero() {
        return fonte(Font.BOLD, 26f);
    }

    /** Cor da Energia conforme a faixa (verde, âmbar ou vermelho). */
    public static Color corEnergia(int energia) {
        if (energia >= 60) {
            return ENERGIA_ALTA;
        }
        return (energia >= 30) ? ENERGIA_MEDIA : ENERGIA_BAIXA;
    }

    /**
     * Configura o Swing: Metal sem gradientes, fontes do tema e cores neutras
     * nos componentes padrão (campos, tabelas, listas, diálogos).
     */
    public static void instalar() {
        try {
            UIManager.put("swing.boldMetal", Boolean.FALSE);
            MetalLookAndFeel.setCurrentTheme(new DefaultMetalTheme());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception e) {
            System.err.println("[Tema] Look and Feel padrão mantido: " + e.getMessage());
        }
        FontUIResource fonteBase = new FontUIResource(corpo());
        Enumeration<Object> chaves = UIManager.getDefaults().keys();
        while (chaves.hasMoreElements()) {
            Object chave = chaves.nextElement();
            if (chave instanceof String && ((String) chave).endsWith(".font")) {
                UIManager.put(chave, fonteBase);
            }
        }
        cor("Panel.background", FUNDO);
        cor("OptionPane.background", SUPERFICIE);
        cor("Viewport.background", SUPERFICIE);
        cor("ScrollPane.background", SUPERFICIE);
        cor("TextField.selectionBackground", MARCA_SUAVE);
        cor("TextArea.selectionBackground", MARCA_SUAVE);
        cor("FormattedTextField.selectionBackground", MARCA_SUAVE);
        cor("Table.selectionBackground", SELECAO);
        cor("Table.selectionForeground", TEXTO);
        cor("Table.gridColor", LINHA);
        cor("List.selectionBackground", SELECAO);
        cor("List.selectionForeground", TEXTO);
        cor("ComboBox.background", SUPERFICIE);
        cor("ComboBox.selectionForeground", TEXTO);
        cor("ToolTip.background", TEXTO);
        cor("ToolTip.foreground", Color.WHITE);
        cor("Label.foreground", TEXTO);
        cor("RadioButton.background", SUPERFICIE);
        cor("CheckBox.background", SUPERFICIE);
        UIManager.put("ScrollBarUI", "studyquest.view.componentes.BarraRolagemUI");
        // Caixas de seleção e campos numéricos com o mesmo desenho dos campos de texto.
        UIManager.put("ComboBoxUI", "studyquest.view.componentes.CaixaSelecaoUI");
        UIManager.put("SpinnerUI", "studyquest.view.componentes.CampoNumericoUI");
        UIManager.put("CheckBox.icon", studyquest.view.componentes.IconeEscolha.caixa());
        UIManager.put("RadioButton.icon", studyquest.view.componentes.IconeEscolha.opcao());
        cor("ComboBox.selectionBackground", SELECAO);
        cor("ComboBox.disabledBackground", SUPERFICIE_SUAVE);
        cor("ComboBox.disabledForeground", TEXTO_SECUNDARIO);
        cor("TextField.inactiveForeground", TEXTO_SECUNDARIO);
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(4, 8, 4, 8));
        UIManager.put("ScrollBar.width", 11);
    }

    private static void cor(String chave, Color cor) {
        UIManager.put(chave, new ColorUIResource(cor));
    }

    /** Usa Segoe UI (Windows) quando disponível; senão, a fonte sem serifa padrão do Java. */
    private static String escolherFamilia() {
        List<String> disponiveis = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String preferida : new String[] {"Segoe UI", "Inter", "Helvetica Neue", "Arial"}) {
            if (disponiveis.contains(preferida)) {
                return preferida;
            }
        }
        return Font.SANS_SERIF;
    }
}
