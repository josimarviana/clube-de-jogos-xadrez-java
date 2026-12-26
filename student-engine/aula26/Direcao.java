package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

/**
 * Uma direção do tabuleiro: quantas linhas e quantas colunas a peça muda a cada passo.
 * Quem desliza repete o passo até a borda (torre, bispo); quem salta dá um passo só
 * (cavalo, rei). Linha negativa sobe, rumo à fileira 8.
 */
public record Direcao(int linhas, int colunas, boolean desliza) {

    public Direcao {
        if (linhas == 0 && colunas == 0) {
            throw new IllegalArgumentException("uma direção precisa sair do lugar");
        }
    }

    /** Se quem sai da origem nesta direção chega ao destino, num tabuleiro vazio. */
    public boolean leva(Posicao origem, Posicao destino) {
        int l = origem.linha() + linhas;
        int c = origem.coluna() + colunas;
        while (Notacao.dentro(l, c)) {
            if (l == destino.linha() && c == destino.coluna()) return true;
            if (!desliza) return false;      // quem salta dá um passo só
            l += linhas;
            c += colunas;
        }
        return false;
    }
}
