package aula17;

// Igual à classe da aula 16. As novidades da aula 17 estão nas duas exceções, em Posicao, Tabuleiro, Partida, Pessoa, Mesa e Fichario.

/** O bispo é uma Peca que anda quantas casas quiser na diagonal. */
public class Bispo extends Peca {

    public Bispo(Cor cor, Posicao posicao) {
        super(TipoPeca.BISPO, cor, posicao, Movimento.DIAGONAIS);
    }

    public Bispo(Cor cor, String casa) {
        this(cor, Posicao.de(casa));
    }
}
