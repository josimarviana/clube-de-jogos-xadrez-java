package aula03;

/**
 * A Peca da aula 3, pronta: dados e regras juntos. Ela fica aqui como está na aula
 * (a do motor nasce de novo, abstrata, na aula 13). linha 0 é a fileira 8, coluna 0 é a coluna a.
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

    public boolean capturar(Peca alvo) {
        if (capturada || alvo == null || alvo.capturada) return false;
        if (!mover(alvo.linha, alvo.coluna)) return false;
        alvo.serCapturada();
        return true;
    }

    public String casa() {
        return "" + (char) ('a' + coluna) + (8 - linha);
    }

    public String descricao() {
        return nome + " em " + casa() + (capturada ? " (capturada)" : "");
    }
}
