package aula01;

import java.util.Random;

class TabuleiroTexto {
    /** A posição inicial: linha 0 = fileira 8 (pretas, minúsculas); linha 7 = fileira 1 (brancas). */
    static char[][] posicaoInicial() {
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

    /** O tabuleiro em texto, com o número da fileira à esquerda e as letras das colunas embaixo. */
    static String desenhar(char[][] tab) {
        String texto = "";
        for (int linha = 0; linha < 8; linha++) {
            texto += (8 - linha) + " ";
            for (int coluna = 0; coluna < 8; coluna++) {
                texto += " " + tab[linha][coluna];
            }
            texto += "\n";
        }
        return texto + "   a b c d e f g h\n";
    }

    /** O nome da casa na notação do xadrez ("a8"), ou "" se a casa não existe. */
    static String casa(int linha, int coluna) {
        if (linha < 0 || linha > 7 || coluna < 0 || coluna > 7) {
            return "";
        }
        return "" + (char) ('a' + coluna) + (8 - linha);
    }

    /** Sorteia quem joga de brancas. Com a mesma semente, o resultado se repete. */
    static String quemJogaDeBrancas(String a, String b, Random sorteio) {
        return sorteio.nextBoolean() ? a : b;
    }
}
