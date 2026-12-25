package aula23;

// Igual à classe da aula 22. O que a aula 23 traz está na Partida, na Sumula, nas Repeticoes, no Telao e nas regras de empate.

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
