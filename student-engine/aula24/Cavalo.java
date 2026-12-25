package aula24;

// Igual à classe da aula 23. O que a aula 24 traz está no Jogo, no JogadorQuePensa, nos DadosDoEmpate, na Tela e na Mesa.

/** O cavalo é uma Peca que anda em L, e pula as outras. */
public class Cavalo extends Peca {

    public Cavalo(Cor cor, Posicao posicao) {
        super(TipoPeca.CAVALO, cor, posicao, Movimento.EM_L);
    }

    public Cavalo(Cor cor, String casa) {
        this(cor, Posicao.de(casa));
    }
}
