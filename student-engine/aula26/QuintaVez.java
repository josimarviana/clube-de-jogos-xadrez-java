package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

/** A mesma posição apareceu cinco vezes (FIDE 9.6.1). */
public class QuintaVez implements RegraDeEmpate {
    private static final int VEZES = 5;

    @Override
    public boolean vale(DadosDoEmpate partida) {
        return partida.repeticoes() >= VEZES;
    }
}
