package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

/** O cavalo é uma Peca que anda em L, e pula as outras. */
public class Cavalo extends Peca {

    public Cavalo(Cor cor, Posicao posicao) {
        super(TipoPeca.CAVALO, cor, posicao, Movimento.EM_L);
    }

    public Cavalo(Cor cor, String casa) {
        this(cor, Posicao.de(casa));
    }
}
