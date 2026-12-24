package aula17;

// Igual à classe da aula 16. As novidades da aula 17 estão nas duas exceções, em Posicao, Tabuleiro, Partida, Pessoa, Mesa e Fichario.

/** O rei é uma Peca que anda como a dama, um passo só. O roque fica para mais adiante. */
public class Rei extends Peca {

    private static final Movimento UM_PASSO =
            Movimento.RETAS.mais(Movimento.DIAGONAIS).umPasso();

    public Rei(Cor cor, Posicao posicao) {
        super(TipoPeca.REI, cor, posicao, UM_PASSO);
    }

    public Rei(Cor cor, String casa) {
        this(cor, Posicao.de(casa));
    }
}
