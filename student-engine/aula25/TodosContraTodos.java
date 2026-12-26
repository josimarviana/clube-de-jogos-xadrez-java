package aula25;

import aula24.Socio;

import java.util.ArrayList;
import java.util.List;

/** Monta as rodadas em que cada sócio enfrenta cada um dos outros uma vez. */
final class TodosContraTodos {

    private TodosContraTodos() {
    }

    /**
     * Duas fileiras, frente a frente. A cada rodada, a primeira cadeira de cima fica e as
     * outras pessoas andam uma. Com número ímpar, a que fica está vazia: quem para diante
     * dela folga.
     */
    static List<Rodada> rodadas(List<Socio> inscritos) {
        int metade = inscritos.size() / 2;
        List<Socio> cima = new ArrayList<>(inscritos.subList(0, metade));
        List<Socio> baixo = new ArrayList<>(inscritos.subList(metade, 2 * metade));
        if (inscritos.size() % 2 == 1) {
            cima.addFirst(null);                     // a cadeira vazia
            baixo.addFirst(inscritos.getLast());
        }
        List<Rodada> rodadas = new ArrayList<>();
        int total = 2 * cima.size() - 1;
        for (int numero = 1; numero <= total; numero++) {
            rodadas.add(rodada(numero, cima, baixo));
            cima.add(1, baixo.removeFirst());        // sobe um
            baixo.addLast(cima.removeLast());        // desce outro
        }
        return List.copyOf(rodadas);
    }

    private static Rodada rodada(int numero, List<Socio> cima, List<Socio> baixo) {
        List<Confronto> confrontos = new ArrayList<>();
        Socio folga = null;
        for (int mesa = 0; mesa < cima.size(); mesa++) {
            Socio a = cima.get(mesa);
            Socio b = baixo.get(mesa);
            if (a == null) {
                folga = b;
            } else if (mesa == 0 && numero % 2 == 0) {
                confrontos.add(new Confronto(b, a));  // quem não anda troca de cor
            } else {
                confrontos.add(new Confronto(a, b));
            }
        }
        return new Rodada(numero, confrontos, folga);
    }
}
