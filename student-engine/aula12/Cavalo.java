package aula12;

/** O cavalo é uma Peca que anda em L: duas casas numa direção e uma na outra. */
public class Cavalo extends Peca {

    public Cavalo(Cor cor, Posicao posicao) {
        super(TipoPeca.CAVALO, cor, posicao);
    }

    public Cavalo(Cor cor, String casa) {
        this(cor, Posicao.de(casa));
    }

    /** Duas linhas e uma coluna, ou uma linha e duas colunas. O cavalo pula as peças. */
    @Override
    public boolean alcanca(Posicao destino) {
        int dl = Math.abs(linhasAte(destino));
        int dc = Math.abs(colunasAte(destino));
        return (dl == 2 && dc == 1) || (dl == 1 && dc == 2);
    }
}
