package aula11;

// O Tabuleiro da aula 10. Novidades da aula 11: a posição inicial cria Torre, Bispo e
// Cavalo, e o mover pergunta a essas três peças se elas andam assim.

/**
 * O tabuleiro da aula 7, com a constante TAMANHO no lugar dos 8 e 7 soltos,
 * a Cor e o TipoPeca no lugar das Strings, e o material de cada lado.
 * Invariantes: cada casa tem no máximo uma peça; a peça que está na casa (l, c)
 * tem a posição (l, c); o rei nunca sai do tabuleiro.
 */
public class Tabuleiro {

    /** Linhas e colunas do tabuleiro de xadrez. */
    public static final int TAMANHO = 8;

    /** As peças da primeira e da última fileira, da coluna a à coluna h. */
    private static final TipoPeca[] NOBRES = {
        TipoPeca.TORRE, TipoPeca.CAVALO, TipoPeca.BISPO, TipoPeca.DAMA,
        TipoPeca.REI, TipoPeca.BISPO, TipoPeca.CAVALO, TipoPeca.TORRE
    };

    private final Peca[][] casas = new Peca[TAMANHO][TAMANHO];

    /** As 32 peças na casa de início da partida. */
    public static Tabuleiro posicaoInicial() {
        Tabuleiro t = new Tabuleiro();
        int ultima = TAMANHO - 1;
        for (int c = 0; c < TAMANHO; c++) {
            t.colocar(nova(NOBRES[c], Cor.PRETAS, new Posicao(0, c)));
            t.colocar(new Peca(TipoPeca.PEAO, Cor.PRETAS, new Posicao(1, c)));
            t.colocar(new Peca(TipoPeca.PEAO, Cor.BRANCAS, new Posicao(ultima - 1, c)));
            t.colocar(nova(NOBRES[c], Cor.BRANCAS, new Posicao(ultima, c)));
        }
        return t;
    }

    /** A peça de cada tipo: torre, bispo e cavalo já têm classe; o rei, a dama e o peão ainda são Peca. */
    private static Peca nova(TipoPeca tipo, Cor cor, Posicao posicao) {
        return switch (tipo) {
            case TORRE -> new Torre(cor, posicao);
            case BISPO -> new Bispo(cor, posicao);
            case CAVALO -> new Cavalo(cor, posicao);
            default -> new Peca(tipo, cor, posicao);
        };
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
     * Faz o lance. Recusa, devolvendo false: casa de origem vazia, lance que a peça
     * não faz (torre, bispo e cavalo), destino com peça da mesma cor, ou destino com
     * o rei do adversário. Peça adversária no destino é capturada.
     */
    public boolean mover(Lance lance) {
        Posicao origem = lance.origem();
        Posicao destino = lance.destino();
        Peca peca = pecaEm(origem);
        if (peca == null) return false;
        if (!anda(peca, destino)) return false;
        Peca alvo = pecaEm(destino);
        if (alvo != null) {
            if (alvo.ehDaCor(peca.getCor())) return false;
            if (alvo.getTipo() == TipoPeca.REI) return false;
            alvo.serCapturada();
        }
        casas[origem.linha()][origem.coluna()] = null;
        casas[destino.linha()][destino.coluna()] = peca;
        peca.irPara(destino);
        return true;
    }

    /**
     * Pergunta à peça se ela anda assim, num tabuleiro vazio. Quem tem classe própria responde;
     * o rei, a dama e o peão ainda aceitam qualquer casa.
     */
    private static boolean anda(Peca peca, Posicao destino) {
        if (peca instanceof Torre torre) return torre.alcanca(destino);
        if (peca instanceof Bispo bispo) return bispo.alcanca(destino);
        if (peca instanceof Cavalo cavalo) return cavalo.alcanca(destino);
        return true;
    }

    public boolean mover(String lance) {
        return mover(Lance.de(lance));
    }

    /** Quantas peças de uma cor estão no tabuleiro. */
    public int contarPecas(Cor cor) {
        int total = 0;
        for (Peca[] linha : casas) {
            for (Peca peca : linha) {
                if (peca != null && peca.ehDaCor(cor)) total++;
            }
        }
        return total;
    }

    /** A soma dos valores das peças de uma cor: 39 na posição inicial (o rei vale 0). */
    public int material(Cor cor) {
        int total = 0;
        for (Peca[] linha : casas) {
            for (Peca peca : linha) {
                if (peca != null && peca.ehDaCor(cor)) total += peca.getTipo().getValor();
            }
        }
        return total;
    }

    /** Fileiras 8 a 1, colunas a a h, '.' na casa vazia. */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int l = 0; l < TAMANHO; l++) {
            sb.append(TAMANHO - l).append(' ');
            for (int c = 0; c < TAMANHO; c++) {
                Peca peca = casas[l][c];
                sb.append(peca == null ? '.' : peca.simbolo());
                if (c < TAMANHO - 1) sb.append(' ');
            }
            sb.append('\n');
        }
        sb.append(' ');
        for (int c = 0; c < TAMANHO; c++) {
            sb.append(' ').append((char) (Notacao.PRIMEIRA_COLUNA + c));
        }
        return sb.toString();
    }
}
