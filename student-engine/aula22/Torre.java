package aula22;

// Igual à classe da aula 21. O que a aula 22 traz está em Peca, Tabuleiro, Partida e JogadorGuloso.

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
