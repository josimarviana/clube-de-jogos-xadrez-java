package aula16;

// Igual à classe da aula 15. As novidades da aula 16 estão em Tabuleiro, Partida, Pessoa, Mesa e Fichario.

import java.util.Comparator;

/** Outra ordem para os lances: primeiro o que captura a peça mais valiosa da posição. */
public class PorCaptura implements Comparator<Lance> {
    private final Partida partida;

    public PorCaptura(Partida partida) {
        this.partida = partida;
    }

    @Override
    public int compare(Lance a, Lance b) {
        return Integer.compare(valor(b), valor(a));   // do maior para o menor
    }

    /** O valor da peça que o lance captura, ou 0. */
    private int valor(Lance lance) {
        Peca alvo = partida.pecaEm(lance.destino().toString());
        return alvo == null ? 0 : alvo.getTipo().getValor();
    }
}
