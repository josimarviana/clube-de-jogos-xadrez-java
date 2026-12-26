package aula26;

import java.util.List;

/**
 * O peão é uma Peca que anda para a frente e captura na diagonal: a única peça que
 * captura num lugar diferente de onde anda, e a única sem letra na notação. Ele sabe quando
 * anda duas casas e quando chega ao fim; o en passant e a promoção, quem faz é o Tabuleiro.
 */
public class Peao extends Peca {

    private static final Movimento SOBE = new Movimento(List.of(new Direcao(-1, 0, false)));
    private static final Movimento DESCE = new Movimento(List.of(new Direcao(1, 0, false)));

    public Peao(Cor cor, Posicao posicao) {
        super(TipoPeca.PEAO, cor, posicao, cor == Cor.BRANCAS ? SOBE : DESCE);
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

    /** Uma casa para a frente, que é o movimento dele, ou duas saindo da casa de início. */
    @Override
    public boolean alcanca(Posicao destino) {
        if (super.alcanca(destino)) return true;
        return naSaida() && colunasAte(destino) == 0
                && linhasAte(destino) == 2 * frente();
    }

    /** O lance é o avanço duplo, que deixa para trás uma casa de passagem? */
    boolean andaDuas(Posicao destino) {
        return Math.abs(linhasAte(destino)) == 2;
    }

    /** O destino é a última fileira? Lá, o peão vira outra peça. */
    boolean chegaAoFim(Posicao destino) {
        return destino.linha() == (ehDaCor(Cor.BRANCAS) ? 0 : Tabuleiro.TAMANHO - 1);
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
