package aula23;

/** Setenta e cinco lances de cada lado sem captura e sem peão andar (FIDE 9.6.2). */
public class SemProgresso implements RegraDeEmpate {
    private static final int LANCES = 2 * 75;

    @Override
    public boolean vale(Partida partida) {
        return partida.semProgresso() >= LANCES;
    }
}
