package aula07;

/**
 * A Peca da aula 6, agora com toString. Ela continua uma classe, e não um
 * record: a casa e a captura mudam durante a partida. E não sobrescreve o
 * equals: dois peões brancos em e2 e em d2 são peças diferentes, e o mesmo
 * peão continua o mesmo quando muda de casa. Cada peça só é igual a si mesma.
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

    /** A Posicao é um record, imutável: devolver a referência não abre nenhuma porta. */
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

    /** "Torre das brancas em a1", e " (capturada)" no fim, se for o caso. Era o descricao() da aula 6. */
    @Override
    public String toString() {
        return nome + " das " + cor + " em " + posicao + (capturada ? " (capturada)" : "");
    }

    // Sem modificador: só as classes do pacote aula07 (o Tabuleiro) chamam.
    void irPara(Posicao destino) {
        posicao = destino;
    }

    void serCapturada() {
        capturada = true;
    }
}
