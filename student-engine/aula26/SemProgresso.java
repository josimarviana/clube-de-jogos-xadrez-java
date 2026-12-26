package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

/** Setenta e cinco lances de cada lado sem captura e sem peão andar (FIDE 9.6.2). */
public class SemProgresso implements RegraDeEmpate {
    private static final int LANCES = 2 * 75;

    @Override
    public boolean vale(DadosDoEmpate partida) {
        return partida.semProgresso() >= LANCES;
    }
}
