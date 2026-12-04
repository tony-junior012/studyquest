package studyquest.view;

import java.awt.Window;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import studyquest.model.Disciplina;
import studyquest.view.componentes.BordaCampo;
import studyquest.view.componentes.Botao;
import studyquest.view.componentes.Dialogo;
import studyquest.view.componentes.Formulario;

/** Formulário de cadastro/edição de disciplina, com validação junto aos campos. */
public class DialogoDisciplina {

    private static final int TAMANHO_TEXTO = 100;

    private final ContextoApp contexto;
    private final Disciplina existente;
    private final Dialogo dialogo;
    private final JTextField nome = Formulario.campoTexto(28);
    private final JTextField professor = Formulario.campoTexto(28);
    private final JTextField carga = Formulario.campoTexto(6);
    private final JSpinner periodo = new JSpinner(new SpinnerNumberModel(1, 1, Disciplina.PERIODO_MAXIMO, 1));
    private final JLabel erroNome;
    private final JLabel erroProfessor;
    private final JLabel erroCarga;
    private final Botao salvar;
    private String nomeGravado;

    public DialogoDisciplina(Window dono, ContextoApp contexto, Disciplina existente) {
        this.contexto = contexto;
        this.existente = existente;
        periodo.setFont(Tema.corpo());
        BordaCampo.aplicar(periodo);
        javax.swing.JFormattedTextField textoPeriodo = ((JSpinner.DefaultEditor) periodo.getEditor()).getTextField();
        textoPeriodo.setHorizontalAlignment(javax.swing.JTextField.LEFT);
        textoPeriodo.setBackground(Tema.SUPERFICIE);
        periodo.getAccessibleContext().setAccessibleName("Período");

        Formulario f = new Formulario();
        erroNome = f.adicionar("Nome", true, nome, null);
        erroProfessor = f.adicionar("Professor(a)", true, professor, null);
        erroCarga = f.adicionar("Carga horária (horas)", true, carga, "Número inteiro maior que zero, ex.: 60.");
        f.adicionar("Período", true, periodo, "Semestre do curso, de 1 a " + Disciplina.PERIODO_MAXIMO + ".");

        if (existente != null) {
            nome.setText(existente.getNome());
            professor.setText(existente.getProfessor());
            carga.setText(String.valueOf(existente.getCargaHoraria()));
            periodo.setValue(existente.getPeriodo());
        }

        dialogo = new Dialogo(dono, existente == null ? "Nova disciplina" : "Editar disciplina",
                existente == null ? "Campos com * são obrigatórios." : null, f.getPainel());
        salvar = new Botao(existente == null ? "Cadastrar" : "Salvar alterações", Botao.Estilo.PRIMARIO);
        salvar.addActionListener(e -> salvar());
        dialogo.definirAcoes(new Botao("Cancelar", Botao.Estilo.SECUNDARIO), salvar);
    }

    /** @return true se a disciplina foi gravada */
    public boolean exibir() {
        javax.swing.SwingUtilities.invokeLater(nome::requestFocusInWindow);
        dialogo.exibir(460);
        return dialogo.foiConfirmado();
    }

    public String getNomeGravado() {
        return nomeGravado;
    }

    private void salvar() {
        dialogo.ocultarAviso();
        final String nomeTexto = nome.getText().trim();
        final String professorTexto = professor.getText().trim();
        boolean valido = validarTexto(nome, erroNome, nomeTexto, "Informe o nome da disciplina.");
        valido &= validarTexto(professor, erroProfessor, professorTexto, "Informe o nome do(a) professor(a).");

        int cargaValor = 0;
        try {
            cargaValor = Integer.parseInt(carga.getText().trim());
            if (cargaValor <= 0) {
                Formulario.erro(carga, erroCarga, "A carga horária deve ser maior que zero.");
                valido = false;
            } else {
                Formulario.erro(carga, erroCarga, null);
            }
        } catch (NumberFormatException e) {
            Formulario.erro(carga, erroCarga, "Use apenas números inteiros.");
            valido = false;
        }
        if (!valido) {
            return;
        }

        final int cargaFinal = cargaValor;
        final int periodoValor = (Integer) periodo.getValue();
        final int usuarioId = contexto.getUsuarioId();
        salvar.setEnabled(false);
        contexto.executar(() -> {
            if (existente == null) {
                contexto.disciplinas().cadastrarDisciplina(usuarioId, nomeTexto, professorTexto, cargaFinal, periodoValor);
            } else {
                contexto.disciplinas().editarDisciplina(existente.getId(), nomeTexto, professorTexto, cargaFinal, periodoValor);
            }
            return nomeTexto;
        }, gravado -> {
            nomeGravado = gravado;
            dialogo.concluir();
        }, erro -> {
            salvar.setEnabled(true);
            dialogo.mostrarErro(Mensagens.de(erro));
        });
    }

    private static boolean validarTexto(JTextField campo, JLabel erro, String valor, String mensagemVazio) {
        if (valor.isEmpty()) {
            Formulario.erro(campo, erro, mensagemVazio);
            return false;
        }
        if (valor.length() > TAMANHO_TEXTO) {
            Formulario.erro(campo, erro, "Use no máximo " + TAMANHO_TEXTO + " caracteres (atual: " + valor.length() + ").");
            return false;
        }
        Formulario.erro(campo, erro, null);
        return true;
    }
}
