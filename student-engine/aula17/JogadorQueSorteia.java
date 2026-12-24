package aula17;

// Igual à classe da aula 16. As novidades da aula 17 estão nas duas exceções, em Posicao, Tabuleiro, Partida, Pessoa, Mesa e Fichario.

import java.util.List;
import java.util.Random;

/** O computador que sorteia um lance válido. Com a mesma semente, sorteia a mesma partida. */
public class JogadorQueSorteia implements Jogador {
    private final long semente;
    private final Random sorteio;

    public JogadorQueSorteia(long semente) {
        this.semente = semente;
        this.sorteio = new Random(semente);
    }

    @Override
    public String getNome() {
        return "Sorteio " + semente;
    }

    @Override
    public Lance escolherLance(Partida copia) {
        List<Lance> lances = copia.lancesValidos();
        if (lances.isEmpty()) {
            throw new IllegalStateException("não há lance válido");
        }
        return lances.get(sorteio.nextInt(lances.size()));
    }
}
