package aula13;

/** O rei é uma Peca que anda uma casa em qualquer direção. O roque fica para mais adiante. */
public class Rei extends Peca {

    public Rei(Cor cor, Posicao posicao) {
        super(TipoPeca.REI, cor, posicao);
    }

    public Rei(Cor cor, String casa) {
        this(cor, Posicao.de(casa));
    }

    /** Uma casa para qualquer lado: nem a linha nem a coluna mudam mais de 1. */
    @Override
    public boolean alcanca(Posicao destino) {
        int dl = Math.abs(linhasAte(destino));
        int dc = Math.abs(colunasAte(destino));
        return Math.max(dl, dc) == 1;
    }
}
