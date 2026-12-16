package aula04;

/** Cópias de propósito: cada linha do tabuleiro é um array novo. */
public class Copia {

    /** Copia o tabuleiro inteiro: o array de fora e cada uma das linhas. */
    public static char[][] doTabuleiro(char[][] tab) {
        if (tab == null) {
            throw new IllegalArgumentException("não há tabuleiro para copiar");
        }
        char[][] copia = new char[tab.length][];
        for (int linha = 0; linha < tab.length; linha++) {
            copia[linha] = tab[linha].clone();
        }
        return copia;
    }
}
