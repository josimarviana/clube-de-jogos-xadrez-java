package aula18;

// Igual à classe da aula 17. O que a aula 18 traz é o roque, em Rei, Tabuleiro e Partida.

/**
 * A torre é uma Peca: tem tipo, cor e casa, e o que a Peca sabe fazer ela sabe também.
 * O jeito de andar é o Movimento.RETAS. O que só ela sabe: lembrar se já se mexeu (o roque,
 * mais adiante, pergunta isso à torre).
 */
public class Torre extends Peca {

    private boolean moveu = false;

    public Torre(Cor cor, Posicao posicao) {
        super(TipoPeca.TORRE, cor, posicao, Movimento.RETAS);
    }

    public Torre(Cor cor, String casa) {
        this(cor, Posicao.de(casa));
    }

    public boolean jaSeMoveu() {
        return moveu;
    }

    /** Anda como toda peça anda, e anota que andou. */
    @Override
    void irPara(Posicao destino) {
        super.irPara(destino);
        moveu = true;
    }
}
