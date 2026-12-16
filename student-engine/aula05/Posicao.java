package aula05;

/**
 * Uma casa do tabuleiro, válida desde o nascimento: o construtor recusa o que
 * está fora. linha 0 é a fileira 8, coluna 0 é a coluna a; (4, 4) é e4.
 * Na aula 7, esta classe vira um record.
 */
public class Posicao {

    public int linha;
    public int coluna;

    public Posicao(int linha, int coluna) {
        if (linha < 0 || linha > 7 || coluna < 0 || coluna > 7) {
            throw new IllegalArgumentException("casa fora do tabuleiro: (" + linha + ", " + coluna + ")");
        }
        this.linha = linha;
        this.coluna = coluna;
    }

    /** "e4" vira a posição (4, 4). */
    public static Posicao de(String casa) {
        if (casa == null || casa.length() != 2) {
            throw new IllegalArgumentException("casa malformada: " + casa);
        }
        return new Posicao('8' - casa.charAt(1), casa.charAt(0) - 'a');
    }

    /** O nome da casa: (4, 4) é "e4". */
    public String casa() {
        return "" + (char) ('a' + coluna) + (8 - linha);
    }
}
