package aula19;

// Igual à classe da aula 18. O que a aula 19 traz está em Fen, Peca, Tabuleiro e Partida.

/** A dama é uma Peca. Tem o movimento da torre somado ao do bispo, e não é nenhum dos dois. */
public class Dama extends Peca {

    private static final Movimento RETAS_E_DIAGONAIS =
            Movimento.RETAS.mais(Movimento.DIAGONAIS);

    public Dama(Cor cor, Posicao posicao) {
        super(TipoPeca.DAMA, cor, posicao, RETAS_E_DIAGONAIS);
    }

    public Dama(Cor cor, String casa) {
        this(cor, Posicao.de(casa));
    }
}
