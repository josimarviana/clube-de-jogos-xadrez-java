package aula12;

// O Tabuleiro da aula 11. Novidades da aula 12: a fábrica cria as seis subclasses, o mover
// pergunta a qualquer peça com peca.alcanca (sem a escada de instanceof), confere o caminho
// livre e o lado da captura, e o movimentosValidos lista as casas para onde a peça pode ir.

import java.util.ArrayList;
import java.util.List;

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
            t.colocar(nova(TipoPeca.PEAO, Cor.PRETAS, new Posicao(1, c)));
            t.colocar(nova(TipoPeca.PEAO, Cor.BRANCAS, new Posicao(ultima - 1, c)));
            t.colocar(nova(NOBRES[c], Cor.BRANCAS, new Posicao(ultima, c)));
        }
        return t;
    }

    /** A peça de cada tipo. Sem default: um tipo novo no enum não compila até ganhar a sua linha. */
    private static Peca nova(TipoPeca tipo, Cor cor, Posicao posicao) {
        return switch (tipo) {
            case REI -> new Rei(cor, posicao);
            case DAMA -> new Dama(cor, posicao);
            case TORRE -> new Torre(cor, posicao);
            case BISPO -> new Bispo(cor, posicao);
            case CAVALO -> new Cavalo(cor, posicao);
            case PEAO -> new Peao(cor, posicao);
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
     * Faz o lance. Recusa, devolvendo false: casa de origem vazia ou lance que o tabuleiro
     * não permite (veja o permite). Peça adversária no destino é capturada.
     */
    public boolean mover(Lance lance) {
        Posicao origem = lance.origem();
        Posicao destino = lance.destino();
        Peca peca = pecaEm(origem);
        if (peca == null || !permite(peca, destino)) return false;
        Peca alvo = pecaEm(destino);
        if (alvo != null) {
            alvo.serCapturada();
        }
        casas[origem.linha()][origem.coluna()] = null;
        casas[destino.linha()][destino.coluna()] = peca;
        peca.irPara(destino);
        return true;
    }

    /**
     * As regras que valem para qualquer peça ficam aqui; o jeito de andar e de capturar,
     * quem responde é a própria peça. Recusa: destino com peça da mesma cor ou com o rei
     * do adversário, lance que a peça não faz e caminho ocupado.
     */
    private boolean permite(Peca peca, Posicao destino) {
        Peca alvo = pecaEm(destino);
        if (alvo == null) {
            if (!peca.alcanca(destino)) return false;       // a peça responde, seja qual for
        } else {
            if (alvo.ehDaCor(peca.getCor())) return false;
            if (alvo.getTipo() == TipoPeca.REI) return false;
            if (!peca.capturaEm(destino)) return false;
        }
        return caminhoLivre(peca.getPosicao(), destino);
    }

    /** Em linha reta ou na diagonal, as casas do meio têm de estar vazias. O L do cavalo não tem meio. */
    private boolean caminhoLivre(Posicao origem, Posicao destino) {
        int dl = destino.linha() - origem.linha();
        int dc = destino.coluna() - origem.coluna();
        if (dl != 0 && dc != 0 && Math.abs(dl) != Math.abs(dc)) return true;
        int passoL = Integer.signum(dl);
        int passoC = Integer.signum(dc);
        int l = origem.linha() + passoL;
        int c = origem.coluna() + passoC;
        while (l != destino.linha() || c != destino.coluna()) {
            if (casas[l][c] != null) return false;
            l += passoL;
            c += passoC;
        }
        return true;
    }

    /** As casas para onde a peça da casa pode ir agora, da fileira 8 para a 1. Vazia se não há peça. */
    public List<Posicao> movimentosValidos(Posicao origem) {
        List<Posicao> destinos = new ArrayList<>();
        Peca peca = pecaEm(origem);
        if (peca == null) return destinos;
        for (int l = 0; l < TAMANHO; l++) {
            for (int c = 0; c < TAMANHO; c++) {
                Posicao destino = new Posicao(l, c);
                if (permite(peca, destino)) {
                    destinos.add(destino);
                }
            }
        }
        return destinos;
    }

    public List<Posicao> movimentosValidos(String casa) {
        return movimentosValidos(Posicao.de(casa));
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
