package aula11;

// A Peca da aula 10, agora superclasse de Torre, Bispo e Cavalo. Novidade: as contas
// linhasAte e colunasAte, protected, que as subclasses usam para saber como andam.

/**
 * A Peca da aula 7, com um TipoPeca e uma Cor no lugar das duas Strings.
 * Invariante: toda peça tem tipo, cor e uma casa do tabuleiro.
 */
public class Peca {

    private final TipoPeca tipo;
    private final Cor cor;
    private Posicao posicao;
    private boolean capturada;

    public Peca(TipoPeca tipo, Cor cor, Posicao posicao) {
        if (tipo == null) {
            throw new IllegalArgumentException("a peça precisa de um tipo");
        }
        if (cor == null) {
            throw new IllegalArgumentException("a peça precisa de uma cor");
        }
        if (posicao == null) {
            throw new IllegalArgumentException("a peça precisa de uma casa");
        }
        this.tipo = tipo;
        this.cor = cor;
        this.posicao = posicao;
        this.capturada = false;
    }

    /** A casa pelo nome: new Peca(TipoPeca.TORRE, Cor.BRANCAS, "a1"). */
    public Peca(TipoPeca tipo, Cor cor, String casa) {
        this(tipo, cor, Posicao.de(casa));
    }

    public TipoPeca getTipo() {
        return tipo;
    }

    public Cor getCor() {
        return cor;
    }

    public Posicao getPosicao() {
        return posicao;
    }

    public boolean estaEmJogo() {
        return !capturada;
    }

    public boolean ehDaCor(Cor outra) {
        return cor == outra;
    }

    /** A letra do tabuleiro: quem sabe desenhar é o tipo. */
    public char simbolo() {
        return tipo.simbolo(cor);
    }

    /** "Torre das brancas em a1", e " (capturada)" no fim, se for o caso. */
    @Override
    public String toString() {
        return tipo.getNome() + " das " + cor + " em " + posicao + (capturada ? " (capturada)" : "");
    }

    /** Quantas linhas separam a peça do destino: negativo para cima (rumo à fileira 8). */
    protected int linhasAte(Posicao destino) {
        return destino.linha() - posicao.linha();
    }

    /** Quantas colunas separam a peça do destino: negativo para a esquerda (rumo à coluna a). */
    protected int colunasAte(Posicao destino) {
        return destino.coluna() - posicao.coluna();
    }

    void irPara(Posicao destino) {
        posicao = destino;
    }

    void serCapturada() {
        capturada = true;
    }
}
