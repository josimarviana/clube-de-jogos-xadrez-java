package aula23;

// Igual à classe da aula 22. O que a aula 23 traz está na Partida, na Sumula, nas Repeticoes, no Telao e nas regras de empate.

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
