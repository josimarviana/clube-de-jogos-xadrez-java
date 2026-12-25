package aluno;

import java.util.Optional;

/** Aula 21: a sua pilha genérica, para o desfazer do motor (aula 24). */
public class Pilha<T> {

    public void empilhar(T item) {
        // aula 21: escreva aqui
    }

    /** Tira e devolve o item do topo; vazio se a pilha estiver vazia. */
    public Optional<T> desempilhar() {
        // aula 21: escreva aqui
        return Optional.empty();
    }

    /** Devolve o item do topo sem tirar; vazio se a pilha estiver vazia. */
    public Optional<T> topo() {
        // aula 21: escreva aqui
        return Optional.empty();
    }

    public boolean estaVazia() {
        // aula 21: escreva aqui
        return true;
    }

    public int tamanho() {
        // aula 21: escreva aqui
        return 0;
    }
}
