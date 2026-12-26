package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

import java.util.List;
import java.util.Optional;

/** O maior item de uma lista, de qualquer tipo que saiba se comparar. */
public final class Extremos {

    private Extremos() {
    }

    /** O maior na ordem do compareTo; o primeiro deles, se há empate. Vazio na lista vazia. */
    public static <T extends Comparable<T>> Optional<T> maior(List<T> itens) {
        if (itens.isEmpty()) return Optional.empty();
        T maior = itens.getFirst();
        for (T item : itens) {
            if (item.compareTo(maior) > 0) maior = item;
        }
        return Optional.of(maior);
    }
}
