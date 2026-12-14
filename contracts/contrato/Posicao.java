package contrato;

/**
 * Uma casa do tabuleiro. linha 0 = fileira 8 (lado das pretas), coluna 0 = 'a',
 * como na aula 3. (4, 3) é d4.
 */
public record Posicao(int linha, int coluna) {

    public Posicao {
        if (linha < 0 || linha > 7 || coluna < 0 || coluna > 7) {
            throw new IllegalArgumentException("casa fora do tabuleiro: (" + linha + ", " + coluna + ")");
        }
    }

    /** "e4" vira Posicao(4, 4). */
    public static Posicao de(String casa) {
        if (casa == null || casa.length() != 2) {
            throw new IllegalArgumentException("casa malformada: " + casa);
        }
        int coluna = casa.charAt(0) - 'a';
        int fileira = casa.charAt(1) - '0';
        return new Posicao(8 - fileira, coluna);
    }

    @Override
    public String toString() {
        return "" + (char) ('a' + coluna) + (8 - linha);
    }
}
