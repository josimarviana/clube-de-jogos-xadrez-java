package aula26;

import java.util.HashMap;
import java.util.Map;

/**
 * Quantas vezes cada posição já apareceu. Muda quando muda a ideia de "mesma posição":
 * mesmas peças nas mesmas casas, mesma vez, mesmos direitos de roque e o mesmo en passant (FIDE 9.2.3).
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

    /**
     * O FEN de quatro campos: sem contadores, que mudam a cada lance. A casa de passagem só
     * entra quando alguém pode mesmo tomar: sem isso, os lances possíveis são os mesmos.
     */
    private static String chave(Tabuleiro tabuleiro, Cor vez) {
        String fen = Fen.escrever(tabuleiro, vez);
        if (tabuleiro.passagem().isEmpty() || tabuleiro.podeTomarDePassagem(vez)) return fen;
        return fen.substring(0, fen.lastIndexOf(' ')) + " -";
    }
}
