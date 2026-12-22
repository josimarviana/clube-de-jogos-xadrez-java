package aula12;

/** O bispo é uma Peca que anda quantas casas quiser na diagonal. */
public class Bispo extends Peca {

    public Bispo(Cor cor, Posicao posicao) {
        super(TipoPeca.BISPO, cor, posicao);
    }

    public Bispo(Cor cor, String casa) {
        this(cor, Posicao.de(casa));
    }

    /** Num tabuleiro vazio: tantas linhas quantas colunas. */
    @Override
    public boolean alcanca(Posicao destino) {
        int dl = linhasAte(destino);
        int dc = colunasAte(destino);
        return dl != 0 && Math.abs(dl) == Math.abs(dc);
    }
}
