package aula07;

/**
 * O tabuleiro da aula 6, agora com a Posicao e o Lance como records: o mover
 * recebe um Lance, e o toString desenha o tabuleiro.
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
        if (casas[p.linha()][p.coluna()] != null) {
            throw new IllegalArgumentException("a casa " + p + " já está ocupada");
        }
        casas[p.linha()][p.coluna()] = peca;
    }

    /** A peça da casa, ou null se a casa está vazia. */
    public Peca pecaEm(Posicao p) {
        return casas[p.linha()][p.coluna()];
    }

    public Peca pecaEm(String casa) {
        return pecaEm(Posicao.de(casa));
    }

    public boolean estaVazia(String casa) {
        return pecaEm(casa) == null;
    }

    /**
     * Faz o lance (ainda sem as regras de cada peça). Recusa, devolvendo false:
     * casa de origem vazia, destino com peça da mesma cor, ou destino com o rei
     * do adversário. Peça adversária no destino é capturada. O próprio Lance já
     * recusa a mesma casa.
     */
    public boolean mover(Lance lance) {
        Posicao origem = lance.origem();
        Posicao destino = lance.destino();
        Peca peca = pecaEm(origem);
        if (peca == null) return false;
        Peca alvo = pecaEm(destino);
        if (alvo != null) {
            if (alvo.ehDaCor(peca.getCor())) return false;
            if (alvo.getNome().equals("Rei")) return false;
            alvo.serCapturada();
        }
        casas[origem.linha()][origem.coluna()] = null;
        casas[destino.linha()][destino.coluna()] = peca;
        peca.irPara(destino);
        return true;
    }

    /** O lance pelo texto: mover("e2e4") ou mover("e2-e4"). */
    public boolean mover(String lance) {
        return mover(Lance.de(lance));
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

    /** O desenho da aula 1: fileiras 8 a 1, colunas a a h, '.' na casa vazia. Era o desenhar() da aula 6. */
    @Override
    public String toString() {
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
