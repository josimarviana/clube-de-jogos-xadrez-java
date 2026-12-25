package aula23;

/**
 * Um motivo para a partida acabar empatada sem ninguém pedir. A partida pergunta depois de
 * cada lance, quando não há mate nem afogamento. A regra só consulta: não joga, e não
 * pergunta se a partida acabou, porque é ela quem está respondendo isso.
 */
@FunctionalInterface
public interface RegraDeEmpate {
    boolean vale(Partida partida);
}
