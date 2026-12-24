package aula16;

// Igual à classe da aula 15. As novidades da aula 16 estão em Tabuleiro, Partida, Pessoa, Mesa e Fichario.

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

    /** "e4" vira a posição (4, 4). */
    public static Posicao de(String casa) {
        if (casa == null || casa.length() != 2) {
            throw new IllegalArgumentException("casa malformada: " + casa);
        }
        return new Posicao(Notacao.linha(casa.charAt(1)), Notacao.coluna(casa.charAt(0)));
    }

    @Override
    public String toString() {
        return Notacao.casa(linha, coluna);
    }
}
