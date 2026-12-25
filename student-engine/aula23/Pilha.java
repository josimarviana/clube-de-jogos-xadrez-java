package aula23;

// Igual à classe da aula 22. O que a aula 23 traz está na Partida, na Sumula, nas Repeticoes, no Telao e nas regras de empate.

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Uma pilha: o último que entra é o primeiro que sai. O T é o tipo do que ela guarda, e
 * quem cria a pilha o escolhe: Pilha&lt;Lance&gt;, Pilha&lt;Tabuleiro&gt;.
 */
public class Pilha<T> {
    private final List<T> itens = new ArrayList<>();      // o topo é o último da lista

    /** Põe o item no topo. */
    public void empilhar(T item) {
        if (item == null) {
            throw new IllegalArgumentException("a pilha não guarda null");
        }
        itens.add(item);
    }

    /** Tira e devolve o item do topo; vazio se a pilha estiver vazia. */
    public Optional<T> desempilhar() {
        if (itens.isEmpty()) return Optional.empty();
        return Optional.of(itens.removeLast());
    }

    /** Devolve o item do topo sem tirar; vazio se a pilha estiver vazia. */
    public Optional<T> topo() {
        if (itens.isEmpty()) return Optional.empty();
        return Optional.of(itens.getLast());
    }

    public boolean estaVazia() {
        return itens.isEmpty();
    }

    public int tamanho() {
        return itens.size();
    }

    public void esvaziar() {
        itens.clear();
    }

    /** Do fundo para o topo: [e2e4, e7e5]. */
    @Override
    public String toString() {
        return itens.toString();
    }
}
