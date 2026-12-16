package aula02.damas;

/** O tabuleiro de damas do livro 1, agora em Java. A linha 0 é a do lado das pretas. */
public class Tabuleiro {

    /** A posição inicial: 'p' peão preto, 'b' peão branco, '.' casa vazia. */
    public static String[] posicaoInicial() {
        return new String[] {
            ".p.p.p.p", "p.p.p.p.", ".p.p.p.p", "........",
            "........", "b.b.b.b.", ".b.b.b.b", "b.b.b.b."
        };
    }

    /** O tabuleiro em texto, uma linha por fileira, como no livro 1. */
    public static String desenhar(String[] tab) {
        String texto = "";
        for (String linha : tab) {
            texto += linha + "\n";
        }
        return texto;
    }
}
