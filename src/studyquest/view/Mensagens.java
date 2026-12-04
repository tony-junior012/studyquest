package studyquest.view;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import studyquest.controller.RegraNegocioException;
import studyquest.controller.ResultadoRecompensa;
import studyquest.util.StudyQuestException;
import studyquest.util.TratadorExcecoes;

/**
 * Textos exibidos ao usuário: tradução de exceções em mensagens e formatação
 * de datas para exibição (as datas continuam LocalDateTime em todo o sistema).
 */
public final class Mensagens {

    public static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    public static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DIA_SEMANA =
            DateTimeFormatter.ofPattern("EEE, dd/MM", new Locale("pt", "BR"));

    private Mensagens() {
        // Classe utilitária: não deve ser instanciada.
    }

    /**
     * Mensagem compreensível para o usuário. Erros de regra e de banco já
     * trazem texto próprio; erros inesperados são registrados no console
     * (sem stack trace na tela).
     */
    public static String de(Throwable erro) {
        boolean inesperado = erro.getMessage() == null
                || erro.getMessage().startsWith("Erro inesperado"); // embrulhado pelo BaseController
        if ((erro instanceof RegraNegocioException || erro instanceof StudyQuestException) && !inesperado) {
            return erro.getMessage();
        }
        TratadorExcecoes.tratar(erro);
        return "Ocorreu um erro inesperado. A operação não foi concluída; tente novamente.";
    }

    /** Resumo da recompensa, ex.: "+60 XP · Energia +5 (agora 100)". */
    public static String recompensa(ResultadoRecompensa r) {
        StringBuilder texto = new StringBuilder("+").append(r.getXpGanho()).append(" XP");
        if (r.getVariacaoEnergia() != 0) {
            texto.append(" · Energia ").append(r.getVariacaoEnergia() > 0 ? "+" : "")
                    .append(r.getVariacaoEnergia());
        }
        texto.append(" (Energia atual: ").append(r.getEnergiaAtual()).append(")");
        if (r.isSubiuNivel()) {
            texto.append(". Você subiu para o nível ").append(r.getNivelAtual()).append("!");
        }
        return texto.toString();
    }

    /** Prazo relativo ao momento atual: "hoje, 23:59", "amanhã, 18:00", "em 3 dias", "atrasada há 2 dias". */
    public static String prazoRelativo(LocalDateTime prazo, LocalDateTime agora) {
        LocalDate dia = prazo.toLocalDate();
        LocalDate hoje = agora.toLocalDate();
        long dias = ChronoUnit.DAYS.between(hoje, dia);
        if (prazo.isBefore(agora)) {
            if (dias == 0) {
                return "venceu hoje às " + prazo.format(HORA);
            }
            long atraso = -dias;
            return "atrasada há " + atraso + (atraso == 1 ? " dia" : " dias");
        }
        if (dias == 0) {
            return "hoje, " + prazo.format(HORA);
        }
        if (dias == 1) {
            return "amanhã, " + prazo.format(HORA);
        }
        if (dias < 7) {
            return prazo.format(DIA_SEMANA) + ", " + prazo.format(HORA);
        }
        return "em " + dias + " dias (" + prazo.format(DATA) + ")";
    }

    /** Duração em minutos como texto: "25 min", "1 h 40 min". */
    public static String minutos(long minutos) {
        if (minutos < 60) {
            return minutos + " min";
        }
        Duration d = Duration.ofMinutes(minutos);
        long resto = d.toMinutes() % 60;
        return d.toHours() + " h" + (resto > 0 ? " " + resto + " min" : "");
    }
}
