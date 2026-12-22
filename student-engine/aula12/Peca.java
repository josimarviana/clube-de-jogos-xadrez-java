package aula12;

// A Peca da aula 11. Novidades da aula 12: o alcanca e o capturaEm, que cada subclasse
// sobrescreve, e o casasAlcancadas, que chama o alcanca da subclasse sem saber qual é.

import java.util.ArrayList;
import java.util.List;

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

    /**
     * Se a peça anda até o destino, num tabuleiro vazio. A peça genérica não sabe andar:
     * cada subclasse sobrescreve com o próprio movimento.
     */
    public boolean alcanca(Posicao destino) {
        return false;
    }

    /** Se a peça captura no destino. Quase todas capturam onde andam; o peão sobrescreve. */
    public boolean capturaEm(Posicao destino) {
        return alcanca(destino);
    }

    /** As casas que a peça alcança num tabuleiro vazio, da fileira 8 para a 1. */
    public List<Posicao> casasAlcancadas() {
        List<Posicao> alcancadas = new ArrayList<>();
        for (int l = 0; l < Tabuleiro.TAMANHO; l++) {
            for (int c = 0; c < Tabuleiro.TAMANHO; c++) {
                Posicao casa = new Posicao(l, c);
                if (alcanca(casa)) {          // o alcanca de quem? Da classe do objeto.
                    alcancadas.add(casa);
                }
            }
        }
        return alcancadas;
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
