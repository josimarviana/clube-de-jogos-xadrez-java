package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

/**
 * Um motivo para a partida acabar empatada sem ninguém pedir. A partida pergunta depois de
 * cada lance, quando não há mate nem afogamento. A regra só consulta, e só o que está nos
 * DadosDoEmpate.
 */
@FunctionalInterface
public interface RegraDeEmpate {
    boolean vale(DadosDoEmpate partida);
}
