package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

/**
 * A casa da aula 7, sem números mágicos: o tamanho vem do Tabuleiro, e as
 * contas da notação vêm da classe utilitária Notacao.
 */
public record Posicao(int linha, int coluna) {

    public Posicao {
        if (!Notacao.dentro(linha, coluna)) {
            throw new IllegalArgumentException(
                    "casa fora do tabuleiro: (" + linha + ", " + coluna + ")");
        }
    }

    /** "e4" vira a posição (4, 4). A mensagem do erro fala em "e9", como quem digitou. */
    public static Posicao de(String casa) {
        if (casa == null || casa.length() != 2) {
            throw new IllegalArgumentException("casa malformada: " + casa);
        }
        int linha = Notacao.linha(casa.charAt(1));
        int coluna = Notacao.coluna(casa.charAt(0));
        if (!Notacao.dentro(linha, coluna)) {
            throw new IllegalArgumentException("casa fora do tabuleiro: " + casa);
        }
        return new Posicao(linha, coluna);
    }

    @Override
    public String toString() {
        return Notacao.casa(linha, coluna);
    }
}
