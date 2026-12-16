package aula05;

/**
 * A Peca das aulas 3 e 4, agora com cor e com construtores: ela só nasce válida.
 * Invariante: toda peça tem nome, cor "brancas" ou "pretas" e casa dentro do tabuleiro.
 * linha 0 é a fileira 8, coluna 0 é a coluna a.
 */
public class Peca {

    public String nome;
    public String cor;
    public int linha;
    public int coluna;
    public boolean capturada;

    /** O construtor principal: confere tudo e só então guarda. */
    public Peca(String nome, String cor, int linha, int coluna) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("a peça precisa de um nome");
        }
        if (!"brancas".equals(cor) && !"pretas".equals(cor)) {
            throw new IllegalArgumentException("cor inválida: " + cor + " (use brancas ou pretas)");
        }
        if (linha < 0 || linha > 7 || coluna < 0 || coluna > 7) {
            throw new IllegalArgumentException("casa fora do tabuleiro: (" + linha + ", " + coluna + ")");
        }
        this.nome = nome;
        this.cor = cor;
        this.linha = linha;
        this.coluna = coluna;
        this.capturada = false;
    }

    /** A casa como posição: passa a vez ao construtor principal. */
    public Peca(String nome, String cor, Posicao posicao) {
        this(nome, cor, posicao.linha, posicao.coluna);
    }

    /** A casa pelo nome, como na notação: new Peca("Torre", "brancas", "a1"). */
    public Peca(String nome, String cor, String casa) {
        this(nome, cor, Posicao.de(casa));
    }

    /** Construtor de cópia: a copia() da aula 4, agora como construtor. */
    public Peca(Peca outra) {
        this(outra.nome, outra.cor, outra.linha, outra.coluna);
        this.capturada = outra.capturada;
    }

    public boolean estaEmJogo() {
        return !capturada;
    }

    public boolean mover(int novaLinha, int novaColuna) {
        if (capturada) return false;
        if (novaLinha < 0 || novaLinha > 7 || novaColuna < 0 || novaColuna > 7) return false;
        linha = novaLinha;
        coluna = novaColuna;
        return true;
    }

    public void serCapturada() {
        capturada = true;
    }

    public String casa() {
        return "" + (char) ('a' + coluna) + (8 - linha);
    }

    public String descricao() {
        return nome + " das " + cor + " em " + casa() + (capturada ? " (capturada)" : "");
    }
}
