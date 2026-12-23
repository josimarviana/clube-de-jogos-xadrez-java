package aula14;

/**
 * A torre é uma Peca: tem tipo, cor e casa, e o que a Peca sabe fazer ela sabe também.
 * O que só ela sabe: andar em linha reta, e lembrar se já se mexeu (o roque, mais adiante,
 * pergunta isso à torre).
 */
public class Torre extends Peca {

    private boolean moveu = false;

    public Torre(Cor cor, Posicao posicao) {
        super(TipoPeca.TORRE, cor, posicao);   // a Peca confere a cor e a casa
    }

    public Torre(Cor cor, String casa) {
        this(cor, Posicao.de(casa));
    }

    /** Num tabuleiro vazio: a mesma linha ou a mesma coluna, quantas casas quiser. */
    @Override
    public boolean alcanca(Posicao destino) {
        int dl = linhasAte(destino);
        int dc = colunasAte(destino);
        if (dl == 0 && dc == 0) return false;
        return dl == 0 || dc == 0;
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
