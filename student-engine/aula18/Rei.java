package aula18;

/**
 * O rei é uma Peca que anda como a dama, um passo só. No roque ele anda duas
 * casas para o lado; se o roque vale, quem sabe é o Tabuleiro, que vê as outras peças.
 */
public class Rei extends Peca {

    private static final Movimento UM_PASSO =
            Movimento.RETAS.mais(Movimento.DIAGONAIS).umPasso();

    private boolean moveu = false;

    public Rei(Cor cor, Posicao posicao) {
        super(TipoPeca.REI, cor, posicao, UM_PASSO);
    }

    public Rei(Cor cor, String casa) {
        this(cor, Posicao.de(casa));
    }

    public boolean jaSeMoveu() {
        return moveu;
    }

    /** Duas casas para o lado, para qualquer lado: é assim que se pede o roque. */
    public boolean pedeRoque(Posicao destino) {
        return linhasAte(destino) == 0 && Math.abs(colunasAte(destino)) == 2;
    }

    /** Anda como toda peça anda, e anota que andou: o rei que se mexeu não roca mais. */
    @Override
    void irPara(Posicao destino) {
        super.irPara(destino);
        moveu = true;
    }
}
