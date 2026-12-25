package aula24;

/** Quem mostra o jogo: o telão, o celular, um teste. A Mesa só conhece este contrato. */
@FunctionalInterface
public interface Tela {

    /** Chamado no começo e depois de cada lance. Recebe uma cópia da partida. */
    void mostrar(Partida agora);
}
