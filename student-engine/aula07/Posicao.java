package aula07;

/**
 * Uma casa do tabuleiro, agora um record: o Java escreve o construtor, os
 * métodos linha() e coluna(), o equals, o hashCode e um toString. Duas
 * posições com a mesma linha e a mesma coluna são iguais. linha 0 é a
 * fileira 8, coluna 0 é a coluna a; (4, 4) é e4.
 */
public record Posicao(int linha, int coluna) {

    /** Construtor compacto: confere a casa antes de o record guardar os valores. */
    public Posicao {
        if (linha < 0 || linha > 7 || coluna < 0 || coluna > 7) {
            throw new IllegalArgumentException("casa fora do tabuleiro: (" + linha + ", " + coluna + ")");
        }
    }

    /** "e4" vira a posição (4, 4). */
    public static Posicao de(String casa) {
        if (casa == null || casa.length() != 2) {
            throw new IllegalArgumentException("casa malformada: " + casa);
        }
        return new Posicao('8' - casa.charAt(1), casa.charAt(0) - 'a');
    }

    /** O nome da casa: (4, 4) é "e4". Troca o toString que o record escreveria, Posicao[linha=4, coluna=4]. */
    @Override
    public String toString() {
        return "" + (char) ('a' + coluna) + (8 - linha);
    }
}
