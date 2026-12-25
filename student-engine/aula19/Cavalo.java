package aula19;

// Igual à classe da aula 18. O que a aula 19 traz está em Fen, Peca, Tabuleiro e Partida.

/** O cavalo é uma Peca que anda em L, e pula as outras. */
public class Cavalo extends Peca {

    public Cavalo(Cor cor, Posicao posicao) {
        super(TipoPeca.CAVALO, cor, posicao, Movimento.EM_L);
    }

    public Cavalo(Cor cor, String casa) {
        this(cor, Posicao.de(casa));
    }
}
