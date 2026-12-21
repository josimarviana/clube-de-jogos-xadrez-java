package aula09;

/**
 * Uma partida de xadrez entre dois sócios.
 * Composição: a partida cria o próprio tabuleiro e o próprio histórico, e não entrega
 * nenhum dos dois para fora. Agregação: os sócios vêm de fora e podem estar em outras partidas.
 * Invariantes: a vez alterna a cada lance aceito; o histórico tem só os lances aceitos, em ordem.
 */
public class Partida {
    /** Quantos lances o histórico guarda. Na aula 10, a lista cresce sozinha. */
    public static final int MAX_LANCES = 300;

    private final Socio brancas;
    private final Socio pretas;
    private final Tabuleiro tabuleiro;
    private final Lance[] lances = new Lance[MAX_LANCES];
    private int totalDeLances = 0;
    private Cor vez = Cor.BRANCAS;

    public Partida(Socio brancas, Socio pretas) {
        if (brancas == null || pretas == null) {
            throw new IllegalArgumentException("a partida precisa de dois sócios");
        }
        if (brancas.equals(pretas)) {
            throw new IllegalArgumentException("ninguém joga contra si mesmo: " + brancas);
        }
        this.brancas = brancas;
        this.pretas = pretas;
        this.tabuleiro = Tabuleiro.posicaoInicial();   // a partida cria o seu
    }

    public Socio getBrancas() {
        return brancas;
    }

    public Socio getPretas() {
        return pretas;
    }

    public Cor getVez() {
        return vez;
    }

    /** O sócio que joga agora. */
    public Socio daVez() {
        return switch (vez) {
            case BRANCAS -> brancas;
            case PRETAS -> pretas;
        };
    }

    /**
     * Joga o lance de quem tem a vez. Recusa, devolvendo false: casa de origem vazia,
     * peça do adversário, lance que o tabuleiro recusa, ou histórico cheio.
     */
    public boolean jogar(Lance lance) {
        Peca peca = tabuleiro.pecaEm(lance.origem());
        if (peca == null || !peca.ehDaCor(vez)) return false;
        if (totalDeLances == MAX_LANCES) return false;
        if (!tabuleiro.mover(lance)) return false;
        lances[totalDeLances] = lance;
        totalDeLances++;
        vez = vez.adversaria();
        return true;
    }

    public boolean jogar(String lance) {
        return jogar(Lance.de(lance));
    }

    /** Pergunta ao tabuleiro, sem entregá-lo: a partida repassa o pedido (delegação). */
    public Peca pecaEm(String casa) {
        return tabuleiro.pecaEm(casa);
    }

    public int numeroDeLances() {
        return totalDeLances;
    }

    /** Uma cópia dos lances jogados, em ordem: mexer nela não muda a partida. */
    public Lance[] historico() {
        Lance[] copia = new Lance[totalDeLances];
        for (int i = 0; i < totalDeLances; i++) {
            copia[i] = lances[i];
        }
        return copia;
    }

    /** Os lances numerados, dois por número: "1. e2e4 e7e5 2. g1f3". */
    public String notacao() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < totalDeLances; i++) {
            if (i % 2 == 0) {
                if (i > 0) sb.append(' ');
                sb.append(i / 2 + 1).append(". ");
            } else {
                sb.append(' ');
            }
            sb.append(lances[i]);
        }
        return sb.toString();
    }

    /** O desenho do tabuleiro desta partida. */
    public String desenhar() {
        return tabuleiro.toString();
    }

    /** "Ana (brancas) x Davi (pretas), 3 lances, vez das pretas". */
    @Override
    public String toString() {
        return brancas + " (brancas) x " + pretas + " (pretas), " + totalDeLances
                + (totalDeLances == 1 ? " lance" : " lances") + ", vez das " + vez;
    }
}
