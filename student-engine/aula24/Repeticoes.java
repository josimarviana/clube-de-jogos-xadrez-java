package aula24;

// Igual à classe da aula 23. O que a aula 24 traz está no Jogo, no JogadorQuePensa, nos DadosDoEmpate, na Tela e na Mesa.

import java.util.HashMap;
import java.util.Map;

/**
 * Quantas vezes cada posição já apareceu. Muda quando muda a ideia de "mesma posição":
 * mesmas peças nas mesmas casas, mesma vez e mesmos direitos de roque (FIDE 9.2.3).
 */
class Repeticoes {
    private final Map<String, Integer> vezes = new HashMap<>();

    void contar(Tabuleiro tabuleiro, Cor vez) {
        vezes.merge(chave(tabuleiro, vez), 1, Integer::sum);
    }

    /** Uma aparição a menos. Na última, a posição sai do mapa. */
    void descontar(Tabuleiro tabuleiro, Cor vez) {
        vezes.computeIfPresent(chave(tabuleiro, vez),
                (posicao, n) -> n == 1 ? null : n - 1);
    }

    int vezes(Tabuleiro tabuleiro, Cor vez) {
        return vezes.getOrDefault(chave(tabuleiro, vez), 0);
    }

    /** O FEN de quatro campos: sem contadores, que mudam a cada lance. */
    private static String chave(Tabuleiro tabuleiro, Cor vez) {
        return Fen.escrever(tabuleiro, vez);
    }
}
