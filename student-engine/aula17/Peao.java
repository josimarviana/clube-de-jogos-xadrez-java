package aula17;

// Igual à classe da aula 16. As novidades da aula 17 estão nas duas exceções, em Posicao, Tabuleiro, Partida, Pessoa, Mesa e Fichario.

import java.util.List;

/**
 * O peão é uma Peca que anda para a frente e captura na diagonal: a única peça que
 * captura num lugar diferente de onde anda, e a única sem letra na notação. A promoção e o
 * en passant ficam para mais adiante.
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
