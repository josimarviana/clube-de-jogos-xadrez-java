package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

/**
 * Classe utilitária: só constantes e métodos static, para trocar a linha e a
 * coluna do array pelo nome da casa e de volta. Ninguém cria um objeto Notacao.
 * Linha 0 é a fileira 8; coluna 0 é a coluna a.
 */
public final class Notacao {

    public static final char PRIMEIRA_COLUNA = 'a';

    private Notacao() {
        // não há o que guardar: o construtor privado impede o new Notacao()
    }

    /** A casa existe no tabuleiro? */
    public static boolean dentro(int linha, int coluna) {
        return linha >= 0 && linha < Tabuleiro.TAMANHO
                && coluna >= 0 && coluna < Tabuleiro.TAMANHO;
    }

    /** A fileira '8' é a linha 0, e a fileira '1' é a linha 7. */
    public static int linha(char fileira) {
        return Tabuleiro.TAMANHO - (fileira - '0');
    }

    /** A coluna 'a' é a 0, e a 'h' é a 7. */
    public static int coluna(char letra) {
        return letra - PRIMEIRA_COLUNA;
    }

    /** (4, 4) é "e4". */
    public static String casa(int linha, int coluna) {
        return "" + (char) (PRIMEIRA_COLUNA + coluna) + (Tabuleiro.TAMANHO - linha);
    }
}
