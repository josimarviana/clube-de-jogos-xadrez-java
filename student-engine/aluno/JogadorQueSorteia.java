package aluno;

import contrato.Jogador;
import contrato.Lance;
import contrato.Motor;

/**
 * Aula 14: o computador que sorteia um lance legal. Com a mesma semente, sorteia o mesmo lance.
 * A versão da aula, com a Partida, está em aula14/. Esta usa o Motor do contrato, e os testes
 * dela estão em tests/aula24, quando o seu motor já monta uma posição.
 */
public class JogadorQueSorteia implements Jogador {

    public JogadorQueSorteia(long semente) {
        // aula 14: escreva aqui (guarde um java.util.Random com a semente)
    }

    @Override
    public Lance escolherLance(Motor copia) {
        // aula 14: escreva aqui (IllegalStateException se não houver lance legal)
        throw new UnsupportedOperationException("aula 14: escolherLance ainda não foi escrito");
    }
}
