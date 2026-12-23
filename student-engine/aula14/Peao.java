package aula14;

/**
 * O peão é uma Peca que anda para a frente e captura na diagonal: a única peça que
 * captura num lugar diferente de onde anda, e a única sem letra na notação. A promoção e o
 * en passant ficam para mais adiante.
 */
public class Peao extends Peca {

    public Peao(Cor cor, Posicao posicao) {
        super(TipoPeca.PEAO, cor, posicao);
    }

    public Peao(Cor cor, String casa) {
        this(cor, Posicao.de(casa));
    }

    /** As brancas sobem, rumo à fileira 8 (linha 0); as pretas descem. */
    private int frente() {
        return ehDaCor(Cor.BRANCAS) ? -1 : 1;
    }

    /** Na casa de saída (fileira 2 das brancas, 7 das pretas), o peão pode andar duas casas. */
    private boolean naSaida() {
        int saida = ehDaCor(Cor.BRANCAS) ? Tabuleiro.TAMANHO - 2 : 1;
        return getPosicao().linha() == saida;
    }

    /** Uma casa para a frente, ou duas saindo da casa de início. Nunca para trás nem para o lado. */
    @Override
    public boolean alcanca(Posicao destino) {
        if (colunasAte(destino) != 0) return false;
        int dl = linhasAte(destino);
        return dl == frente() || (dl == 2 * frente() && naSaida());
    }

    /** Uma casa na diagonal, para a frente. */
    @Override
    public boolean capturaEm(Posicao destino) {
        return linhasAte(destino) == frente() && Math.abs(colunasAte(destino)) == 1;
    }

    /** O peão não tem letra: anda "e4"; captura com a coluna de onde sai, "exd5". */
    @Override
    protected String prefixo(boolean captura) {
        if (!captura) return "";
        return "" + (char) (Notacao.PRIMEIRA_COLUNA + getPosicao().coluna());
    }
}
