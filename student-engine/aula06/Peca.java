package aula06;

/**
 * A Peca da aula 5, agora com a porta trancada: os atributos são private, o
 * nome e a cor são final, e a casa só muda pelo Tabuleiro.
 * Invariante: toda peça tem nome, cor "brancas" ou "pretas" e uma casa do tabuleiro.
 */
public class Peca {

    private final String nome;
    private final String cor;
    private Posicao posicao;
    private boolean capturada;

    public Peca(String nome, String cor, Posicao posicao) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("a peça precisa de um nome");
        }
        if (!"brancas".equals(cor) && !"pretas".equals(cor)) {
            throw new IllegalArgumentException("cor inválida: " + cor + " (use brancas ou pretas)");
        }
        if (posicao == null) {
            throw new IllegalArgumentException("a peça precisa de uma casa");
        }
        this.nome = nome;
        this.cor = cor;
        this.posicao = posicao;
        this.capturada = false;
    }

    /** A casa pelo nome, como na notação: new Peca("Torre", "brancas", "a1"). */
    public Peca(String nome, String cor, String casa) {
        this(nome, cor, Posicao.de(casa));
    }

    public String getNome() {
        return nome;
    }

    public String getCor() {
        return cor;
    }

    /** A Posicao é imutável: devolver a referência não abre nenhuma porta. */
    public Posicao getPosicao() {
        return posicao;
    }

    public boolean estaEmJogo() {
        return !capturada;
    }

    public boolean ehDaCor(String outraCor) {
        return cor.equals(outraCor);
    }

    /** A letra do tabuleiro: maiúscula para as brancas, minúscula para as pretas ("Peão" é P). */
    public char simbolo() {
        char letra = nome.charAt(0);
        return "brancas".equals(cor) ? Character.toUpperCase(letra) : Character.toLowerCase(letra);
    }

    public String descricao() {
        return nome + " das " + cor + " em " + posicao.casa() + (capturada ? " (capturada)" : "");
    }

    // Sem modificador: só as classes do pacote aula06 (o Tabuleiro) chamam.
    void irPara(Posicao destino) {
        posicao = destino;
    }

    void serCapturada() {
        capturada = true;
    }
}
