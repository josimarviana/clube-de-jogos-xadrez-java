package aula26;

import java.util.ArrayList;
import java.util.List;

/**
 * Lê e escreve uma posição em FEN, o texto que os programas de xadrez usam:
 * "6k1/5ppp/8/8/8/8/8/R5K1 w - -". Os campos são as fileiras (da 8 à 1), a vez, os roques
 * que ainda podem acontecer e a casa do en passant. As letras são as do inglês: R é rook,
 * a torre, e o rei é K. Os dois contadores do fim, se vierem, são ignorados.
 */
public final class Fen {

    private Fen() {
        // só métodos static
    }

    /** O tabuleiro do texto, com um rei de cada cor e as torres que ainda podem rocar. */
    public static Tabuleiro tabuleiro(String fen) {
        String[] campos = campos(fen);
        Tabuleiro t = new Tabuleiro();
        String[] fileiras = campos[0].split("/", -1);
        if (fileiras.length != Tabuleiro.TAMANHO) {
            throw new IllegalArgumentException("são 8 fileiras, vieram " + fileiras.length);
        }
        for (int l = 0; l < fileiras.length; l++) {
            lerFileira(t, l, fileiras[l]);
        }
        conferirReis(t);
        conferirPeoes(t);
        marcarRoques(t, campos[2]);
        if (!campos[3].equals("-")) {
            marcarPassagem(t, Posicao.de(campos[3]), vez(fen));
        }
        return t;
    }

    /** De quem é a vez: w (white) são as brancas; b (black), as pretas. */
    public static Cor vez(String fen) {
        String vez = campos(fen)[1];
        return switch (vez) {
            case "w" -> Cor.BRANCAS;
            case "b" -> Cor.PRETAS;
            default -> throw new IllegalArgumentException("a vez é w ou b: " + vez);
        };
    }

    /** O contrário da leitura. */
    public static String escrever(Tabuleiro t, Cor vez) {
        StringBuilder sb = new StringBuilder();
        for (int l = 0; l < Tabuleiro.TAMANHO; l++) {
            if (l > 0) sb.append('/');
            int vazias = 0;
            for (int c = 0; c < Tabuleiro.TAMANHO; c++) {
                Peca peca = t.pecaEm(new Posicao(l, c));
                if (peca == null) {
                    vazias++;
                } else {
                    if (vazias > 0) sb.append(vazias);
                    vazias = 0;
                    sb.append(letra(peca));
                }
            }
            if (vazias > 0) sb.append(vazias);
        }
        return sb + (vez == Cor.BRANCAS ? " w " : " b ") + roques(t)
                + " " + t.passagem().map(Posicao::toString).orElse("-");
    }

    private static String[] campos(String fen) {
        String[] campos = fen == null ? new String[0] : fen.trim().split("\\s+");
        if (campos.length != 4 && campos.length != 6) {
            throw new IllegalArgumentException(
                    "o FEN tem 4 campos, ou 6 com os contadores: " + fen);
        }
        return campos;
    }

    /** Uma letra é uma peça; um número, tantas casas vazias. */
    private static void lerFileira(Tabuleiro t, int linha, String texto) {
        int coluna = 0;
        for (char x : texto.toCharArray()) {
            if (x >= '1' && x <= '8') {
                coluna += x - '0';
            } else {
                if (coluna < Tabuleiro.TAMANHO) {
                    Cor cor = Character.isUpperCase(x) ? Cor.BRANCAS : Cor.PRETAS;
                    t.colocar(Peca.nova(tipo(x), cor, new Posicao(linha, coluna)));
                }
                coluna++;
            }
        }
        if (coluna != Tabuleiro.TAMANHO) {
            throw new IllegalArgumentException("a fileira " + (Tabuleiro.TAMANHO - linha)
                    + " tem " + coluna + " casas: " + texto);
        }
    }

    private static TipoPeca tipo(char letra) {
        return switch (Character.toUpperCase(letra)) {
            case 'K' -> TipoPeca.REI;
            case 'Q' -> TipoPeca.DAMA;
            case 'R' -> TipoPeca.TORRE;
            case 'B' -> TipoPeca.BISPO;
            case 'N' -> TipoPeca.CAVALO;
            case 'P' -> TipoPeca.PEAO;
            default -> throw new IllegalArgumentException(
                    "peça desconhecida no FEN: " + letra);
        };
    }

    private static char letra(Peca peca) {
        char letra = switch (peca.getTipo()) {
            case REI -> 'K';
            case DAMA -> 'Q';
            case TORRE -> 'R';
            case BISPO -> 'B';
            case CAVALO -> 'N';
            case PEAO -> 'P';
        };
        return peca.ehDaCor(Cor.BRANCAS) ? letra : Character.toLowerCase(letra);
    }

    private static void conferirReis(Tabuleiro t) {
        for (Cor cor : Cor.values()) {
            int reis = 0;
            for (Peca peca : t.pecas()) {
                if (peca instanceof Rei && peca.ehDaCor(cor)) reis++;
            }
            if (reis != 1) {
                throw new IllegalArgumentException("as " + cor + " têm " + reis + " reis");
            }
        }
    }

    /** Um peão não volta à primeira fileira, e na última já virou outra peça. */
    private static void conferirPeoes(Tabuleiro t) {
        for (Peca peca : t.pecas()) {
            int linha = peca.getPosicao().linha();
            if (peca.getTipo() == TipoPeca.PEAO && (linha == 0 || linha == Tabuleiro.TAMANHO - 1)) {
                throw new IllegalArgumentException("peão na fileira " + (Tabuleiro.TAMANHO - linha)
                        + ": " + peca.getPosicao());
            }
        }
    }

    /** Quem está num roque possível fica como nunca mexido; as outras peças, como já mexidas. */
    private static void marcarRoques(Tabuleiro t, String roques) {
        List<Peca> paradas = new ArrayList<>();
        if (!roques.equals("-")) {
            for (char x : roques.toCharArray()) {
                Cor cor = Character.isUpperCase(x) ? Cor.BRANCAS : Cor.PRETAS;
                char fileira = cor == Cor.BRANCAS ? '1' : '8';
                char coluna = switch (Character.toUpperCase(x)) {
                    case 'K' -> 'h';
                    case 'Q' -> 'a';
                    default -> throw new IllegalArgumentException(
                            "roque desconhecido: " + x);
                };
                paradas.add(naCasa(t, TipoPeca.REI, cor, "e" + fileira));
                paradas.add(naCasa(t, TipoPeca.TORRE, cor, "" + coluna + fileira));
            }
        }
        for (Peca peca : t.pecas()) {
            if (!paradas.contains(peca)) peca.darPorMovida();
        }
    }

    /** A casa de passagem fica vazia, logo atrás de um peão de quem acabou de jogar. */
    private static void marcarPassagem(Tabuleiro t, Posicao casa, Cor vez) {
        int linha = vez == Cor.BRANCAS ? 2 : Tabuleiro.TAMANHO - 3;
        int linhaDoPeao = vez == Cor.BRANCAS ? 3 : Tabuleiro.TAMANHO - 4;
        if (casa.linha() != linha || t.pecaEm(casa) != null
                || !(t.pecaEm(new Posicao(linhaDoPeao, casa.coluna())) instanceof Peao peao)
                || peao.ehDaCor(vez)) {
            throw new IllegalArgumentException("casa de en passant inválida: " + casa);
        }
        t.deixarPassagem(casa);
    }

    private static Peca naCasa(Tabuleiro t, TipoPeca tipo, Cor cor, String casa) {
        Peca peca = t.pecaEm(casa);
        if (peca == null || peca.getTipo() != tipo || !peca.ehDaCor(cor)) {
            throw new IllegalArgumentException("roque sem " + tipo.getNome().toLowerCase()
                    + " das " + cor + " em " + casa);
        }
        return peca;
    }

    private static String roques(Tabuleiro t) {
        String direitos = "";
        for (Cor cor : Cor.values()) {
            char fileira = cor == Cor.BRANCAS ? '1' : '8';
            if (!(t.pecaEm("e" + fileira) instanceof Rei rei)
                    || !rei.ehDaCor(cor) || rei.jaSeMoveu()) continue;
            List<Posicao> torres = t.torresSemMover(cor);
            String lados = (torres.contains(Posicao.de("h" + fileira)) ? "K" : "")
                    + (torres.contains(Posicao.de("a" + fileira)) ? "Q" : "");
            direitos += cor == Cor.BRANCAS ? lados : lados.toLowerCase();
        }
        return direitos.isEmpty() ? "-" : direitos;
    }
}
