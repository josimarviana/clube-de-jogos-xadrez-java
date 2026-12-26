package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

import java.util.List;

/**
 * O que uma regra de empate pode perguntar, e mais nada. Quem recebe isto não joga, não
 * desfaz e não pergunta se a partida acabou: esses métodos não estão aqui.
 */
public interface DadosDoEmpate {

    /** As peças que estão no tabuleiro. */
    List<Peca> pecas();

    /** Quantas vezes a posição de agora já apareceu, contando esta. */
    int repeticoes();

    /** Quantos lances seguidos, das duas cores, sem captura e sem peão andar. */
    int semProgresso();
}
