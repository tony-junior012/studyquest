package studyquest.view;

import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.Window;
import java.io.File;
import java.net.URI;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import studyquest.model.Tarefa;
import studyquest.view.componentes.Botao;
import studyquest.view.componentes.Dialogo;
import studyquest.view.componentes.Formulario;

/**
 * Anexa, abre ou remove a evidência de uma missão. A evidência é um caminho
 * de arquivo ou um link (texto validado pelo domínio); o arquivo não é copiado.
 */
public class DialogoEvidencia {

    private static final int TAMANHO_MAXIMO = 1000;

    private final ContextoApp contexto;
    private final Tarefa tarefa;
    private final Dialogo dialogo;
    private final JTextField campo = Formulario.campoTexto(34);
    private final JLabel erro;
    private final Botao salvar = new Botao("Salvar evidência", Botao.Estilo.PRIMARIO);
    private String resultado;

    public DialogoEvidencia(Window dono, ContextoApp contexto, Tarefa tarefa) {
        this.contexto = contexto;
        this.tarefa = tarefa;
        if (tarefa.temEvidencia()) {
            campo.setText(tarefa.getEvidenciaString());
        }

        Botao escolher = new Botao("Escolher arquivo…", Botao.Estilo.SECUNDARIO);
        escolher.addActionListener(e -> escolherArquivo());
        JPanel linha = new JPanel(new BorderLayout(8, 0));
        linha.setOpaque(false);
        linha.add(campo, BorderLayout.CENTER);
        linha.add(escolher, BorderLayout.EAST);

        Formulario f = new Formulario();
        erro = f.adicionar("Arquivo ou link", true, linha,
                Formulario.quebrar("Ex.: C:\\Estudos\\resumo.pdf ou https://… — o arquivo continua no lugar original.",
                        480));
        campo.getAccessibleContext().setAccessibleName("Caminho do arquivo ou link da evidência");

        JPanel extras = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        extras.setOpaque(false);
        if (tarefa.temEvidencia()) {
            Botao abrir = new Botao("Abrir evidência atual", Botao.Estilo.DISCRETO);
            abrir.addActionListener(e -> abrir());
            Botao remover = new Botao("Remover evidência", Botao.Estilo.DISCRETO);
            remover.setForeground(Tema.PERIGO);
            remover.addActionListener(e -> remover());
            extras.add(abrir);
            extras.add(remover);
        }
        f.adicionarLinha(extras, new java.awt.Insets(4, -16, 0, 0));

        dialogo = new Dialogo(dono, "Evidência da missão", "\"" + tarefa.getTitulo() + "\"", f.getPainel());
        salvar.addActionListener(e -> salvar());
        dialogo.definirAcoes(new Botao("Cancelar", Botao.Estilo.SECUNDARIO), salvar);
    }

    /** @return mensagem de sucesso, ou null se nada foi alterado */
    public String exibir() {
        dialogo.exibir(560);
        return dialogo.foiConfirmado() ? resultado : null;
    }

    private void escolherArquivo() {
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Escolher arquivo de evidência");
        File atual = new File(campo.getText().trim());
        if (!campo.getText().trim().isEmpty() && atual.getParentFile() != null && atual.getParentFile().isDirectory()) {
            seletor.setCurrentDirectory(atual.getParentFile());
        }
        if (seletor.showOpenDialog(dialogo.getJanela()) == JFileChooser.APPROVE_OPTION) {
            campo.setText(seletor.getSelectedFile().getAbsolutePath());
            Formulario.erro(campo, erro, null);
        }
    }

    private void salvar() {
        final String valor = campo.getText().trim();
        if (valor.isEmpty()) {
            Formulario.erro(campo, erro, "Informe um caminho de arquivo ou um link.");
            return;
        }
        if (valor.length() > TAMANHO_MAXIMO) {
            Formulario.erro(campo, erro, "Use no máximo " + TAMANHO_MAXIMO + " caracteres.");
            return;
        }
        Formulario.erro(campo, erro, null);
        gravar(valor, "Evidência anexada a \"" + tarefa.getTitulo() + "\".");
    }

    private void remover() {
        if (Dialogo.confirmar(dialogo.getJanela(), "Remover evidência?",
                "O vínculo com a evidência será removido da missão. O arquivo em si não é apagado.",
                "Remover evidência", true)) {
            gravar(null, "Evidência removida de \"" + tarefa.getTitulo() + "\".");
        }
    }

    private void gravar(final String valor, final String mensagem) {
        salvar.setEnabled(false);
        contexto.executar(() -> {
            contexto.tarefas().anexarEvidencia(tarefa.getId(), valor);
            return mensagem;
        }, ok -> {
            resultado = ok;
            dialogo.concluir();
        }, falha -> {
            salvar.setEnabled(true);
            dialogo.mostrarErro(Mensagens.de(falha));
        });
    }

    private void abrir() {
        String valor = tarefa.getEvidenciaString();
        try {
            if (!Desktop.isDesktopSupported()) {
                dialogo.mostrarErro("Abrir arquivos não é suportado neste sistema.");
                return;
            }
            if (valor.matches("(?i)^https?://.*")) {
                Desktop.getDesktop().browse(new URI(valor));
            } else {
                File arquivo = new File(valor);
                if (!arquivo.exists()) {
                    dialogo.mostrarErro("O arquivo não foi encontrado em " + valor + ".");
                    return;
                }
                Desktop.getDesktop().open(arquivo);
            }
        } catch (Exception e) {
            dialogo.mostrarErro("Não foi possível abrir a evidência: " + e.getMessage());
        }
    }
}
