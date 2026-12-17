package aula06;

/**
 * O tabuleiro de xadrez com a porta trancada: ninguém de fora mexe nas casas.
 * Invariantes: cada casa tem no máximo uma peça; a peça que está na casa (l, c)
 * tem a posição (l, c); o rei nunca sai do tabuleiro.
 */
public class Tabuleiro {

    private final Peca[][] casas = new Peca[8][8];

    /** As 32 peças na casa de início da partida. */
    public static Tabuleiro posicaoInicial() {
        String[] nobres = {"Torre", "Cavalo", "Bispo", "Dama", "Rei", "Bispo", "Cavalo", "Torre"};
        Tabuleiro t = new Tabuleiro();
        for (int c = 0; c < 8; c++) {
            t.colocar(new Peca(nobres[c], "pretas", new Posicao(0, c)));
            t.colocar(new Peca("Peão", "pretas", new Posicao(1, c)));
            t.colocar(new Peca("Peão", "brancas", new Posicao(6, c)));
            t.colocar(new Peca(nobres[c], "brancas", new Posicao(7, c)));
        }
        return t;
    }

    /** Põe uma peça na casa que ela diz ter. Recusa peça nula, capturada ou casa ocupada. */
    public void colocar(Peca peca) {
        if (peca == null || !peca.estaEmJogo()) {
            throw new IllegalArgumentException("só uma peça em jogo entra no tabuleiro");
        }
        Posicao p = peca.getPosicao();
        if (casas[p.getLinha()][p.getColuna()] != null) {
            throw new IllegalArgumentException("a casa " + p.casa() + " já está ocupada");
        }
        casas[p.getLinha()][p.getColuna()] = peca;
    }

    /** A peça da casa, ou null se a casa está vazia. */
    public Peca pecaEm(Posicao p) {
        return casas[p.getLinha()][p.getColuna()];
    }

    public Peca pecaEm(String casa) {
        return pecaEm(Posicao.de(casa));
    }

    public boolean estaVazia(String casa) {
        return pecaEm(casa) == null;
    }

    /**
     * Move a peça de uma casa para outra (ainda sem as regras de cada peça).
     * Recusa, devolvendo false: casa de origem vazia, mesma casa, destino com
     * peça da mesma cor, ou destino com o rei do adversário. Peça adversária no
     * destino é capturada.
     */
    public boolean mover(String de, String para) {
        Posicao origem = Posicao.de(de);
        Posicao destino = Posicao.de(para);
        Peca peca = pecaEm(origem);
        if (peca == null || de.equals(para)) return false;
        Peca alvo = pecaEm(destino);
        if (alvo != null) {
            if (alvo.ehDaCor(peca.getCor())) return false;
            if (alvo.getNome().equals("Rei")) return false;
            alvo.serCapturada();
        }
        casas[origem.getLinha()][origem.getColuna()] = null;
        casas[destino.getLinha()][destino.getColuna()] = peca;
        peca.irPara(destino);
        return true;
    }

    /** Quantas peças de uma cor estão no tabuleiro. */
    public int contarPecas(String cor) {
        int total = 0;
        for (Peca[] linha : casas) {
            for (Peca peca : linha) {
                if (peca != null && peca.ehDaCor(cor)) total++;
            }
        }
        return total;
    }

    /** O desenho da aula 1: fileiras 8 a 1, colunas a a h, '.' na casa vazia. */
    public String desenhar() {
        StringBuilder sb = new StringBuilder();
        for (int l = 0; l < 8; l++) {
            sb.append(8 - l).append(' ');
            for (int c = 0; c < 8; c++) {
                Peca peca = casas[l][c];
                sb.append(peca == null ? '.' : peca.simbolo());
                if (c < 7) sb.append(' ');
            }
            sb.append('\n');
        }
        sb.append("  a b c d e f g h");
        return sb.toString();
    }
}
