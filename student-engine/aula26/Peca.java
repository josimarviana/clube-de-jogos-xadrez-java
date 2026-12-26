package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

import java.util.Comparator;
import java.util.List;

/**
 * O que toda peça tem: tipo, cor, casa, um movimento, e o jeito de se desenhar e de se anotar.
 * Como a peça anda, a Peca não sabe: quem sabe é o movimento que a subclasse entregou.
 * Invariante: toda peça tem tipo, cor, uma casa do tabuleiro e um movimento.
 */
public abstract class Peca {

    /** Da mais valiosa à menos; no empate de valor, a ordem do enum: bispos antes de cavalos. */
    public static final Comparator<Peca> POR_VALOR =
            Comparator.comparingInt(Peca::getValor).reversed()
                    .thenComparing(Peca::getTipo);

    private final TipoPeca tipo;
    private final Cor cor;
    private final Movimento movimento;             // tem um
    private Posicao posicao;
    private boolean capturada;
    private boolean moveu;

    /** Só as subclasses chamam, pelo super(...): não existe new Peca. */
    protected Peca(TipoPeca tipo, Cor cor, Posicao posicao, Movimento movimento) {
        if (tipo == null) {
            throw new IllegalArgumentException("a peça precisa de um tipo");
        }
        if (cor == null) {
            throw new IllegalArgumentException("a peça precisa de uma cor");
        }
        if (posicao == null) {
            throw new IllegalArgumentException("a peça precisa de uma casa");
        }
        if (movimento == null) {
            throw new IllegalArgumentException("a peça precisa de um movimento");
        }
        this.tipo = tipo;
        this.cor = cor;
        this.posicao = posicao;
        this.movimento = movimento;
        this.capturada = false;
        this.moveu = false;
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

    /** O valor em material: 9 da dama, 0 do rei. */
    public int getValor() {
        return tipo.getValor();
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

    /** A peça já saiu do lugar? O roque pergunta isto ao rei e à torre. */
    public boolean jaSeMoveu() {
        return moveu;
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

    /** Se a peça anda até o destino, num tabuleiro vazio. Quem responde é o movimento. */
    public boolean alcanca(Posicao destino) {              // delega
        return movimento.alcanca(posicao, destino);
    }

    /** Gancho: quase todas capturam onde andam; o peão sobrescreve. */
    public boolean capturaEm(Posicao destino) {            // gancho
        return alcanca(destino);
    }

    /**
     * Método modelo: o caminho pelas 64 casas é igual para todas, e o passo que muda,
     * o alcanca, depende do movimento de cada uma. O final impede que uma subclasse troque o caminho.
     */
    public final List<Posicao> casasAlcancadas() {         // método modelo
        return Tabuleiro.CASAS.stream().filter(this::alcanca).toList();   // o passo que muda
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
        moveu = true;
    }

    /** Para quem monta uma posição: esta peça já andou, mesmo que esteja na casa de início. */
    void darPorMovida() {
        moveu = true;
    }

    /** Outra peça igual, na mesma casa, que se lembra do mesmo que esta. */
    Peca copiar() {
        Peca copia = nova(tipo, cor, posicao);
        copia.moveu = moveu;
        return copia;
    }

    void serCapturada() {
        capturada = true;
    }
}
