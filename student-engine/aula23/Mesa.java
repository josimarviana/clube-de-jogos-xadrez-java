package aula23;

// Igual à classe da aula 22. O que a aula 23 traz está na Partida, na Sumula, nas Repeticoes, no Telao e nas regras de empate.

/**
 * Dois jogadores e uma partida. A mesa não sabe se eles são pessoas ou programas:
 * pede o lance a quem tem a vez, sempre com uma cópia, e joga na partida de verdade.
 */
public class Mesa {
    private final Jogador brancas;
    private final Jogador pretas;
    private final Partida partida;
    private boolean emAndamento = false;             // a placa do telão

    public Mesa(Jogador brancas, Jogador pretas) {
        if (brancas == null || pretas == null) {
            throw new IllegalArgumentException("a mesa precisa de dois jogadores");
        }
        this.brancas = brancas;
        this.pretas = pretas;
        this.partida = new Partida(
                new Socio(brancas.getNome()), new Socio(pretas.getNome()));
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
            while (jogados < limite && !partida.lancesValidos().isEmpty()) {
                umLance();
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
