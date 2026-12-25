package aula24;

/** A mesma posição apareceu cinco vezes (FIDE 9.6.1). */
public class QuintaVez implements RegraDeEmpate {
    private static final int VEZES = 5;

    @Override
    public boolean vale(DadosDoEmpate partida) {
        return partida.repeticoes() >= VEZES;
    }
}
