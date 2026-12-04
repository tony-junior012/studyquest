/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package studyquest.model;

/**
 * Representa uma disciplina cursada pelo estudante. É o agrupador das tarefas
 * acadêmicas: guarda apenas os dados que identificam a disciplina (nome,
 * professor, carga horária e período) e garante que sejam sempre válidos.
 */

public class Disciplina {

    public static final int PERIODO_MAXIMO = 12;

    private Integer id; // Nulo até a disciplina ser gravada no banco.
    private String nome;
    private String professor;
    private int cargaHoraria;
    private int periodo;

    /**
     * Cria uma disciplina aplicando as mesmas validações dos setters.
     *
     * @param nome         nome da disciplina (não pode ser vazio)
     * @param professor    nome do professor (não pode ser vazio)
     * @param cargaHoraria carga horária total em horas (maior que zero)
     * @param periodo      período/semestre do curso (de 1 a PERIODO_MAXIMO)
     */
    public Disciplina(String nome, String professor, int cargaHoraria, int periodo) {
        setNome(nome);
        setProfessor(professor);
        setCargaHoraria(cargaHoraria);
        setPeriodo(periodo);
    }

    /** Altera o nome; rejeita valor vazio e mantém o nome anterior. */
    public void setNome(String nome) {
        this.nome = Validacao.exigirTextoPreenchido(nome, "Nome da disciplina");
    }

    /** Altera o professor; rejeita valor vazio e mantém o anterior. */
    public void setProfessor(String professor) {
        this.professor = Validacao.exigirTextoPreenchido(professor, "Professor");
    }

    /** Altera a carga horária; rejeita zero ou negativo e mantém a anterior. */
    public void setCargaHoraria(int cargaHoraria) {
        this.cargaHoraria = Validacao.exigirPositivo(cargaHoraria, "Carga horária");
    }

    /** Altera o período; rejeita valor fora de 1 a PERIODO_MAXIMO e mantém o anterior. */
    public void setPeriodo(int periodo) {
        this.periodo = Validacao.exigirNaFaixa(periodo, 1, PERIODO_MAXIMO, "Período");
    }

    public String getNome() {
        return nome;
    }

    public String getProfessor() {
        return professor;
    }

    public int getCargaHoraria() {
        return cargaHoraria;
    }

    public int getPeriodo() {
        return periodo;
    }

    /**
     * Define o identificador gerado pelo banco. Só pode ser atribuído uma vez.
     *
     * @param id identificador (maior que zero)
     */
    public void setId(int id) {
        this.id = Validacao.exigirIdUnico(this.id, id);
    }

    public Integer getId() {
        return id;
    }

    /**
     * Duas disciplinas gravadas são a mesma se tiverem o mesmo id, mesmo que
     * tenham sido carregadas do banco em objetos diferentes (necessário para
     * agrupar sessões e tarefas por disciplina). Sem id, vale a identidade.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Disciplina)) {
            return false;
        }
        Disciplina outra = (Disciplina) obj;
        return id != null && id.equals(outra.id);
    }

    @Override
    public int hashCode() {
        return (id != null) ? id.hashCode() : System.identityHashCode(this);
    }

    @Override
    public String toString() {
        return nome;
    }
}
