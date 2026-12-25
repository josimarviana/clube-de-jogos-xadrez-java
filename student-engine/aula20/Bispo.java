package aula20;

// Igual à classe da aula 19. O que a aula 20 traz está em Tabuleiro, Partida e Situacao.

/** O bispo é uma Peca que anda quantas casas quiser na diagonal. */
public class Bispo extends Peca {

    public Bispo(Cor cor, Posicao posicao) {
        super(TipoPeca.BISPO, cor, posicao, Movimento.DIAGONAIS);
    }

    public Bispo(Cor cor, String casa) {
        this(cor, Posicao.de(casa));
    }
}
