package aula21;

// Igual à classe da aula 20. O que a aula 21 traz está em Pilha, Extremos, Partida, Pessoa e PorCaptura.

import java.util.List;

/** O computador que captura sempre a peça mais valiosa. Sem captura, o primeiro lance na ordem natural. */
public class JogadorGuloso implements Jogador {

    @Override
    public Lance escolherLance(Partida copia) {
        List<Lance> lances = copia.lancesValidos();   // já na ordem natural
        if (lances.isEmpty()) {
            throw new IllegalStateException("não há lance válido");
        }
        lances.sort(new PorCaptura(copia));   // o empate mantém a ordem natural
        return lances.getFirst();
    }
}
