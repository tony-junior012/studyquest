package studyquest.view.componentes;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import studyquest.view.Tema;

/**
 * Data de calendário + horário (hora e minuto), para valores que no domínio
 * são {@link LocalDateTime}, como o prazo de uma missão. A hora e o minuto
 * usam campos numéricos limitados (0–23 e 0–59), então não há horário
 * inválido para digitar.
 */
public class CampoDataHora extends JPanel {

    private static final long serialVersionUID = 1L;

    private final CampoData data;
    private final JSpinner hora = new JSpinner(new SpinnerNumberModel(23, 0, 23, 1));
    private final JSpinner minuto = new JSpinner(new SpinnerNumberModel(59, 0, 59, 1));

    public CampoDataHora(String nomeAcessivel) {
        super(new GridBagLayout());
        setOpaque(false);
        data = new CampoData(nomeAcessivel + ": data");
        for (JSpinner s : new JSpinner[] {hora, minuto}) {
            s.setEditor(new JSpinner.NumberEditor(s, "00"));
            s.setPreferredSize(new Dimension(64, data.getPreferredSize().height));
        }
        hora.getAccessibleContext().setAccessibleName(nomeAcessivel + ": hora");
        minuto.getAccessibleContext().setAccessibleName(nomeAcessivel + ": minuto");
        hora.setToolTipText("Hora (0 a 23)");
        minuto.setToolTipText("Minuto (0 a 59)");

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        add(data, c);
        c.weightx = 0;
        c.insets = new Insets(0, 12, 0, 0);
        JLabel as = new JLabel("às");
        as.setFont(Tema.corpo());
        as.setForeground(Tema.TEXTO_SECUNDARIO);
        add(as, c);
        c.insets = new Insets(0, 8, 0, 0);
        add(hora, c);
        c.insets = new Insets(0, 4, 0, 4);
        JLabel dois = new JLabel(":");
        dois.setFont(Tema.subtitulo());
        add(dois, c);
        c.insets = new Insets(0, 0, 0, 0);
        add(minuto, c);
    }

    /** Data e hora informadas, ou null se a data estiver vazia ou inválida. */
    public LocalDateTime getDataHora() {
        LocalDate d = data.getData();
        if (d == null) {
            return null;
        }
        return LocalDateTime.of(d, LocalTime.of((Integer) hora.getValue(), (Integer) minuto.getValue()));
    }

    public void setDataHora(LocalDateTime valor) {
        data.setData(valor == null ? null : valor.toLocalDate());
        if (valor != null) {
            hora.setValue(valor.getHour());
            minuto.setValue(valor.getMinute());
        }
    }

    /** Parte da data (para marcar erro e dar foco). */
    public CampoData getCampoData() {
        return data;
    }

    @Override
    public void setEnabled(boolean habilitado) {
        super.setEnabled(habilitado);
        data.setEnabled(habilitado);
        hora.setEnabled(habilitado);
        minuto.setEnabled(habilitado);
    }
}
