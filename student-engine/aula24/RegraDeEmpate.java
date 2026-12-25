package aula24;

/**
 * Um motivo para a partida acabar empatada sem ninguém pedir. A partida pergunta depois de
 * cada lance, quando não há mate nem afogamento. A regra só consulta, e só o que está nos
 * DadosDoEmpate.
 */
@FunctionalInterface
public interface RegraDeEmpate {
    boolean vale(DadosDoEmpate partida);
}
