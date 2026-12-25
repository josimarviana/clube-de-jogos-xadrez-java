package aula24;

// Igual à classe da aula 23. O que a aula 24 traz está no Jogo, no JogadorQuePensa, nos DadosDoEmpate, na Tela e na Mesa.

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
