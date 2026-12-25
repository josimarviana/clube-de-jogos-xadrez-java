package aula24;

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
