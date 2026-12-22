package aula12;

/** A dama é uma Peca que anda como a torre e como o bispo, quantas casas quiser. */
public class Dama extends Peca {

    public Dama(Cor cor, Posicao posicao) {
        super(TipoPeca.DAMA, cor, posicao);
    }

    public Dama(Cor cor, String casa) {
        this(cor, Posicao.de(casa));
    }

    /** A mesma linha, a mesma coluna ou uma diagonal. */
    @Override
    public boolean alcanca(Posicao destino) {
        int dl = linhasAte(destino);
        int dc = colunasAte(destino);
        if (dl == 0 && dc == 0) return false;
        return dl == 0 || dc == 0 || Math.abs(dl) == Math.abs(dc);
    }
}
