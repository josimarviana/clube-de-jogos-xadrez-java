package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

/**
 * O rei é uma Peca que anda como a dama, um passo só. No roque ele anda duas
 * casas para o lado; se o roque vale, quem sabe é o Tabuleiro, que vê as outras peças.
 */
public class Rei extends Peca {

    private static final Movimento UM_PASSO =
            Movimento.RETAS.mais(Movimento.DIAGONAIS).umPasso();

    public Rei(Cor cor, Posicao posicao) {
        super(TipoPeca.REI, cor, posicao, UM_PASSO);
    }

    public Rei(Cor cor, String casa) {
        this(cor, Posicao.de(casa));
    }

    /** Duas casas para o lado, para qualquer lado: é assim que se pede o roque. */
    public boolean pedeRoque(Posicao destino) {
        return linhasAte(destino) == 0 && Math.abs(colunasAte(destino)) == 2;
    }
}
