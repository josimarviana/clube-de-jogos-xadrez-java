package aula23;

// Igual à classe da aula 22. O que a aula 23 traz está na Partida, na Sumula, nas Repeticoes, no Telao e nas regras de empate.

/** O cavalo é uma Peca que anda em L, e pula as outras. */
public class Cavalo extends Peca {

    public Cavalo(Cor cor, Posicao posicao) {
        super(TipoPeca.CAVALO, cor, posicao, Movimento.EM_L);
    }

    public Cavalo(Cor cor, String casa) {
        this(cor, Posicao.de(casa));
    }
}
