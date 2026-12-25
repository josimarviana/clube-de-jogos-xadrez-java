package aula24;

// Igual à classe da aula 23. O que a aula 24 traz está no Jogo, no JogadorQuePensa, nos DadosDoEmpate, na Tela e na Mesa.

import java.util.List;

/** As listas de regras do clube. Regra nova entra aqui, numa linha. */
public final class Regulamento {

    /** No treino, dois reis sozinhos podem continuar: é assim que se treina a oposição. */
    public static final List<RegraDeEmpate> TREINO = List.of(new QuintaVez());

    public static final List<RegraDeEmpate> TORNEIO =
            List.of(new QuintaVez(), new SemProgresso(), new FaltaMaterial());

    private Regulamento() {
    }
}
