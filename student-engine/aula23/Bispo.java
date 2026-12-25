package aula23;

// Igual à classe da aula 22. O que a aula 23 traz está na Partida, na Sumula, nas Repeticoes, no Telao e nas regras de empate.

/** O bispo é uma Peca que anda quantas casas quiser na diagonal. */
public class Bispo extends Peca {

    public Bispo(Cor cor, Posicao posicao) {
        super(TipoPeca.BISPO, cor, posicao, Movimento.DIAGONAIS);
    }

    public Bispo(Cor cor, String casa) {
        this(cor, Posicao.de(casa));
    }
}
