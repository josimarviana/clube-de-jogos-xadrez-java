package aula13;

// A Peca da aula 12. Novidades da aula 13: a classe é abstrata (ninguém cria uma Peca
// genérica), o alcanca é abstrato (toda subclasse é obrigada a escrevê-lo), a fábrica nova
// veio do Tabuleiro, e dois métodos modelo, casasAlcancadas e notacao, são final.

import java.util.ArrayList;
import java.util.List;

/**
 * O que toda peça tem: tipo, cor, casa, e o jeito de se desenhar e de se anotar.
 * O que cada peça faz do seu jeito, a Peca não sabe: o alcanca fica para as subclasses.
 * Invariante: toda peça tem tipo, cor e uma casa do tabuleiro.
 */
public abstract class Peca {

    private final TipoPeca tipo;
    private final Cor cor;
    private Posicao posicao;
    private boolean capturada;

    /** Só as subclasses chamam, pelo super(...): não existe new Peca. */
    protected Peca(TipoPeca tipo, Cor cor, Posicao posicao) {   // só pelo super(...)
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

    /**
     * A peça de cada tipo, já com a classe certa: Peca.nova(TipoPeca.TORRE, ...) é uma Torre.
     * Sem default: um tipo novo no enum não compila até ganhar a sua linha.
     */
    public static Peca nova(TipoPeca tipo, Cor cor, Posicao posicao) {
        if (tipo == null) {
            throw new IllegalArgumentException("a peça precisa de um tipo");
        }
        return switch (tipo) {
            case REI -> new Rei(cor, posicao);
            case DAMA -> new Dama(cor, posicao);
            case TORRE -> new Torre(cor, posicao);
            case BISPO -> new Bispo(cor, posicao);
            case CAVALO -> new Cavalo(cor, posicao);
            case PEAO -> new Peao(cor, posicao);
        };
    }

    /** A casa pelo nome: Peca.nova(TipoPeca.TORRE, Cor.BRANCAS, "d4"). */
    public static Peca nova(TipoPeca tipo, Cor cor, String casa) {
        return nova(tipo, cor, Posicao.de(casa));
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
        return tipo.getNome() + " das " + cor + " em " + posicao
                + (capturada ? " (capturada)" : "");
    }

    /** Se a peça anda até o destino, num tabuleiro vazio. Sem corpo: cada subclasse escreve o seu. */
    public abstract boolean alcanca(Posicao destino);       // sem corpo

    /** Gancho: quase todas capturam onde andam; o peão sobrescreve. */
    public boolean capturaEm(Posicao destino) {            // gancho
        return alcanca(destino);
    }

    /**
     * Método modelo: o laço pelas 64 casas é igual para todas, e o passo que muda,
     * o alcanca, é de cada subclasse. O final impede que uma subclasse troque o laço.
     */
    public final List<Posicao> casasAlcancadas() {         // método modelo
        List<Posicao> alcancadas = new ArrayList<>();
        for (int l = 0; l < Tabuleiro.TAMANHO; l++) {
            for (int c = 0; c < Tabuleiro.TAMANHO; c++) {
                Posicao casa = new Posicao(l, c);
                if (alcanca(casa)) {               // o passo de cada subclasse
                    alcancadas.add(casa);
                }
            }
        }
        return alcancadas;
    }

    /**
     * Método modelo: o lance na notação algébrica, antes de a peça sair da casa.
     * O esqueleto é o mesmo para todas: quem anda, um x se captura, e a casa de chegada
     * ("Cf3", "Bxf7"). Quem anda, cada peça diz pelo prefixo. Simplificada: sem as
     * letras ou números que desfazem a dúvida entre duas peças iguais, sem + e #, sem roque.
     */
    public final String notacao(Posicao destino, boolean captura) {   // método modelo
        return prefixo(captura) + (captura ? "x" : "") + destino;
    }

    /** Gancho: a letra da peça ("C" do cavalo). O peão sobrescreve. */
    protected String prefixo(boolean captura) {            // gancho
        return tipo.getLetra();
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
