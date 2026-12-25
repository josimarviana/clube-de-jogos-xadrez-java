package aula19;

// Igual à classe da aula 18. O que a aula 19 traz está em Fen, Peca, Tabuleiro e Partida.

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
