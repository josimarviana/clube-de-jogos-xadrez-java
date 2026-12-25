package aula23;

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
