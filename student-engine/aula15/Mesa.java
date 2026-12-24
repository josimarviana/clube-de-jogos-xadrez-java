package aula15;

/**
 * Dois jogadores e uma partida. A mesa não sabe se eles são pessoas ou programas:
 * pede o lance a quem tem a vez, sempre com uma cópia, e joga na partida de verdade.
 */
public class Mesa {
    private final Jogador brancas;
    private final Jogador pretas;
    private final Partida partida;

    public Mesa(Jogador brancas, Jogador pretas) {
        if (brancas == null || pretas == null) {
            throw new IllegalArgumentException("a mesa precisa de dois jogadores");
        }
        this.brancas = brancas;
        this.pretas = pretas;
        this.partida = new Partida(
                new Socio(brancas.getNome()), new Socio(pretas.getNome()));
    }

    /** Joga até o limite de lances, ou até quem tem a vez não ter nenhum. Devolve quantos jogou. */
    public int jogar(int limite) {
        int jogados = 0;
        while (jogados < limite && !partida.lancesValidos().isEmpty()) {
            Jogador daVez = partida.getVez() == Cor.BRANCAS ? brancas : pretas;
            Lance lance = daVez.escolherLance(partida.copiar());
            if (lance == null || !partida.jogar(lance)) {
                throw new IllegalStateException(
                        daVez.getNome() + " escolheu um lance inválido: " + lance);
            }
            jogados++;
        }
        return jogados;
    }

    /** A partida da mesa, para conferir: também uma cópia. */
    public Partida partida() {
        return partida.copiar();
    }
}
