package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

import java.util.ArrayList;
import java.util.List;

/**
 * Um jeito de andar: uma lista de direções. Não é uma peça e não sabe de cor, de casa
 * nem de tabuleiro ocupado. Não muda depois de criado: várias peças usam o mesmo.
 */
public final class Movimento {

    public static final Movimento RETAS = new Movimento(List.of(
            new Direcao(-1, 0, true), new Direcao(1, 0, true),
            new Direcao(0, -1, true), new Direcao(0, 1, true)));

    public static final Movimento DIAGONAIS = new Movimento(List.of(
            new Direcao(-1, -1, true), new Direcao(-1, 1, true),
            new Direcao(1, -1, true), new Direcao(1, 1, true)));

    public static final Movimento EM_L = new Movimento(List.of(
            new Direcao(-2, -1, false), new Direcao(-2, 1, false),
            new Direcao(-1, -2, false), new Direcao(-1, 2, false),
            new Direcao(1, -2, false), new Direcao(1, 2, false),
            new Direcao(2, -1, false), new Direcao(2, 1, false)));

    private final List<Direcao> direcoes;

    public Movimento(List<Direcao> direcoes) {
        if (direcoes == null || direcoes.isEmpty()) {
            throw new IllegalArgumentException("um movimento precisa de uma direção");
        }
        this.direcoes = List.copyOf(direcoes);
    }

    /** Se alguma das direções leva da origem ao destino, num tabuleiro vazio. */
    public boolean alcanca(Posicao origem, Posicao destino) {
        for (Direcao direcao : direcoes) {
            if (direcao.leva(origem, destino)) return true;
        }
        return false;
    }

    /** Um movimento novo, com as direções deste e as do outro. Os dois ficam como estavam. */
    public Movimento mais(Movimento outro) {
        List<Direcao> juntas = new ArrayList<>(direcoes);
        juntas.addAll(outro.direcoes);
        return new Movimento(juntas);
    }

    /** As mesmas direções, com um passo só: as retas mais as diagonais viram o rei. */
    public Movimento umPasso() {
        List<Direcao> curtas = new ArrayList<>();
        for (Direcao d : direcoes) {
            curtas.add(new Direcao(d.linhas(), d.colunas(), false));
        }
        return new Movimento(curtas);
    }
}
