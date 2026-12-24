package aula18;

// Igual à classe da aula 17. O que a aula 18 traz é o roque, em Rei, Tabuleiro e Partida.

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
