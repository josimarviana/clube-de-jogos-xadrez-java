package contrato;

/** Quem escolhe lances: uma pessoa pela tela, o computador do aluno ou a IA do autor. */
public interface Jogador {

    /** Recebe uma cópia do motor e devolve um lance legal. Nunca mexe na partida original. */
    Lance escolherLance(Motor copia);
}
