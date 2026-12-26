package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

/**
 * Dois jogadores, uma partida e uma tela. A mesa não sabe se os jogadores são pessoas ou
 * programas, nem onde a tela desenha: recebe tudo pronto e só conhece os contratos.
 */
public class Mesa {
    private final Jogador brancas;
    private final Jogador pretas;
    private final Partida partida;
    private final Tela tela;
    private boolean emAndamento = false;             // a placa do telão

    /** Uma partida desde a abertura, sem tela. */
    public Mesa(Jogador brancas, Jogador pretas) {
        this(brancas, pretas, abertura(brancas, pretas), agora -> { });
    }

    /** Continua a partida dada, numa cópia, e avisa a tela a cada lance. */
    public Mesa(Jogador brancas, Jogador pretas, Partida partida, Tela tela) {
        conferir(brancas, pretas);
        if (partida == null || tela == null) {
            throw new IllegalArgumentException("a mesa precisa de uma partida e de uma tela");
        }
        this.brancas = brancas;
        this.pretas = pretas;
        this.partida = partida.copiar();
        this.tela = tela;
    }

    private static Partida abertura(Jogador brancas, Jogador pretas) {
        conferir(brancas, pretas);
        return new Partida(new Socio(brancas.getNome()), new Socio(pretas.getNome()));
    }

    private static void conferir(Jogador brancas, Jogador pretas) {
        if (brancas == null || pretas == null) {
            throw new IllegalArgumentException("a mesa precisa de dois jogadores");
        }
    }

    /**
     * Joga até o limite de lances, ou até quem tem a vez não ter nenhum. Devolve quantos jogou.
     *
     * @throws IllegalStateException se um jogador responde com um lance que não vale;
     *         a causa é a recusa da partida
     */
    public int jogar(int limite) {
        emAndamento = true;
        try {
            int jogados = 0;
            tela.mostrar(partida.copiar());
            while (jogados < limite && !partida.lancesValidos().isEmpty()) {
                umLance();
                tela.mostrar(partida.copiar());
                jogados++;
            }
            return jogados;
        } finally {
            emAndamento = false;                     // com erro ou sem erro
        }
    }

    private void umLance() {
        Jogador daVez = partida.getVez() == Cor.BRANCAS ? brancas : pretas;
        Lance lance = daVez.escolherLance(partida.copiar());
        try {
            partida.jogar(lance);
        } catch (IllegalArgumentException | LanceIlegalException e) {   // null ou ilegal
            throw new IllegalStateException(daVez.getNome() + " não jogou um lance válido", e);
        }
    }

    /** A placa "partida em andamento" está acesa? */
    public boolean estaEmAndamento() {
        return emAndamento;
    }

    /** A partida da mesa, para conferir: também uma cópia. */
    public Partida partida() {
        return partida.copiar();
    }
}
