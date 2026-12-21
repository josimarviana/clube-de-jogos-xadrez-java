package aula03;

/**
 * A Peca da aula 3, pronta, como está no capítulo: dados e regras juntos.
 * A linha 0 é a fileira 8, e a coluna 0 é a coluna a. A Peca do motor nasce de novo, abstrata, na aula 13.
 */
public class Peca {
    String nome;
    int linha;
    int coluna;
    boolean capturada;

    boolean estaEmJogo() {
        return !capturada;
    }

    boolean mover(int novaLinha, int novaColuna) {
        boolean dentro = novaLinha >= 0 && novaLinha <= 7 && novaColuna >= 0 && novaColuna <= 7;
        if (!estaEmJogo() || !dentro) {
            return false;
        }
        linha = novaLinha;
        coluna = novaColuna;
        return true;
    }

    void serCapturada() {
        capturada = true;
    }

    boolean capturar(Peca alvo) {
        if (!estaEmJogo() || !alvo.estaEmJogo()) {
            return false;
        }
        alvo.serCapturada();
        return mover(alvo.linha, alvo.coluna);
    }

    String casa() {
        return "" + (char) ('a' + coluna) + (8 - linha);
    }

    String descricao() {
        return nome + " em " + casa() + (estaEmJogo() ? "" : " (capturada)");
    }
}
