package aula19;

// Igual à classe da aula 18. O que a aula 19 traz está em Fen, Peca, Tabuleiro e Partida.

/** O bispo é uma Peca que anda quantas casas quiser na diagonal. */
public class Bispo extends Peca {

    public Bispo(Cor cor, Posicao posicao) {
        super(TipoPeca.BISPO, cor, posicao, Movimento.DIAGONAIS);
    }

    public Bispo(Cor cor, String casa) {
        this(cor, Posicao.de(casa));
    }
}
