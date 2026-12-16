package aula02.xadrez;

/** O tabuleiro de xadrez em texto. A linha 0 do desenho é a fileira 8, do lado das pretas. */
public class Tabuleiro {

    /** A posição inicial: minúsculas são as pretas, maiúsculas as brancas. */
    public static char[][] posicaoInicial() {
        String[] linhas = {
            "tcbdrbct", "pppppppp", "........", "........",
            "........", "........", "PPPPPPPP", "TCBDRBCT"
        };
        char[][] tab = new char[8][];
        for (int linha = 0; linha < 8; linha++) {
            tab[linha] = linhas[linha].toCharArray();
        }
        return tab;
    }

    /** A fileira (de 8 a 1) que corresponde a uma linha do desenho (de 0 a 7). */
    public static int fileira(int linha) {
        if (linha < 0 || linha > 7) {
            throw new IllegalArgumentException("linha fora do tabuleiro: " + linha);
        }
        return 8 - linha;
    }

    /** O tabuleiro em texto, com a fileira à esquerda e as colunas embaixo. */
    public static String desenhar(char[][] tab) {
        String texto = "";
        for (int linha = 0; linha < 8; linha++) {
            texto += fileira(linha) + " ";
            for (int coluna = 0; coluna < 8; coluna++) {
                texto += " " + tab[linha][coluna];
            }
            texto += "\n";
        }
        return texto + "   a b c d e f g h\n";
    }
}
