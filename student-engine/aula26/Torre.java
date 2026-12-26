package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

/**
 * A torre é uma Peca: tem tipo, cor e casa, e o que a Peca sabe fazer ela sabe também.
 * O jeito de andar é o Movimento.RETAS. Lembrar se já se mexeu, desde a aula 19, é da Peca.
 */
public class Torre extends Peca {

    public Torre(Cor cor, Posicao posicao) {
        super(TipoPeca.TORRE, cor, posicao, Movimento.RETAS);
    }

    public Torre(Cor cor, String casa) {
        this(cor, Posicao.de(casa));
    }
}
