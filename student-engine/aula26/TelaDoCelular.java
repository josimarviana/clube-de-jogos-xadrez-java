package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

import java.io.PrintStream;

/** Uma linha por lance, que cabe na tela da Carla: "3. Cf3 | +1 | vez das pretas". */
public class TelaDoCelular implements Tela {
    private final PrintStream saida;

    public TelaDoCelular(PrintStream saida) {
        if (saida == null) {
            throw new IllegalArgumentException("a tela precisa de uma saída");
        }
        this.saida = saida;
    }

    @Override
    public void mostrar(Partida agora) {
        int vantagem = agora.material(Cor.BRANCAS) - agora.material(Cor.PRETAS);
        saida.println("%s | %+d | %s".formatted(
                ultimaJogada(agora), vantagem, fim(agora)));
    }

    /** O fim da súmula: "3. Cf3" das brancas, "3... Cf6" das pretas. */
    private static String ultimaJogada(Partida agora) {
        if (agora.numeroDeLances() == 0) return "começo";
        String[] sumula = agora.notacao().split(" ");
        String jogada = sumula[sumula.length - 1];
        return agora.getVez() == Cor.PRETAS
                ? agora.numeroDoLance() + ". " + jogada
                : agora.numeroDoLance() - 1 + "... " + jogada;
    }

    private static String fim(Partida agora) {
        return switch (agora.getSituacao()) {
            case EM_ANDAMENTO -> "vez das " + agora.getVez();
            case EMPATE -> "empate";
            default -> "xeque-mate";
        };
    }
}
