package aula17;

// Igual à classe da aula 16. As novidades da aula 17 estão nas duas exceções, em Posicao, Tabuleiro, Partida, Pessoa, Mesa e Fichario.

/**
 * Quem escolhe lances: uma pessoa, um sorteio, um programa que pensa. A Mesa só conhece
 * este contrato. É a mesma ideia do Jogador de contracts/, que recebe um Motor.
 */
public interface Jogador {

    /** Um lance válido para quem tem a vez. Recebe uma cópia: a partida de verdade não muda. */
    Lance escolherLance(Partida copia);

    /** O nome na súmula. Quem não escrever o seu fica com o nome da classe. */
    default String getNome() {
        return getClass().getSimpleName();
    }
}
