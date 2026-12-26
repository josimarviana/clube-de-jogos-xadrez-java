package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

/** Quem mostra o jogo: o telão, o celular, um teste. A Mesa só conhece este contrato. */
@FunctionalInterface
public interface Tela {

    /** Chamado no começo e depois de cada lance. Recebe uma cópia da partida. */
    void mostrar(Partida agora);
}
