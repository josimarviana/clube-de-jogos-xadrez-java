package aula04;

/**
 * A Peca da aula 3, com um método novo: copia(), que faz uma peça nova com os mesmos valores.
 * linha 0 é a fileira 8, coluna 0 é a coluna a.
 */
public class Peca {

    public String nome;
    public int linha;
    public int coluna;
    public boolean capturada;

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
        return nome + " em " + casa() + (capturada ? " (capturada)" : "");
    }

    /** Uma peça nova, em outro lugar da memória, com os mesmos valores desta. */
    public Peca copia() {
        Peca nova = new Peca();
        nova.nome = nome;
        nova.linha = linha;
        nova.coluna = coluna;
        nova.capturada = capturada;
        return nova;
    }
}
