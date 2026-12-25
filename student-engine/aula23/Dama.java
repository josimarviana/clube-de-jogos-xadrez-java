package aula23;

// Igual à classe da aula 22. O que a aula 23 traz está na Partida, na Sumula, nas Repeticoes, no Telao e nas regras de empate.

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
