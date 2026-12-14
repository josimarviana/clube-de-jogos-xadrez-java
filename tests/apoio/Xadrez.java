package apoio;

import contrato.FabricaDeMotor;
import contrato.Lance;
import contrato.Motor;
import contrato.Posicao;

import java.util.List;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/** Ajuda dos testes: acha o motor pela FabricaDeMotor e monta posições. Só usa o contrato. */
public final class Xadrez {

    private Xadrez() {
    }

    public static FabricaDeMotor fabrica() {
        return ServiceLoader.load(FabricaDeMotor.class).findFirst()
                .orElseThrow(() -> new IllegalStateException("nenhuma FabricaDeMotor em META-INF/services"));
    }

    public static Motor inicial() {
        return fabrica().novaPartida();
    }

    public static Motor fen(String fen) {
        return fabrica().daPosicao(fen);
    }

    /** As casas de destino dos lances legais que saem de uma casa, ex.: destinos(m, "d4"). */
    public static Set<String> destinos(Motor m, String casa) {
        Posicao o = Posicao.de(casa);
        return m.lancesLegais().stream().filter(x -> x.origem().equals(o))
                .map(x -> x.destino().toString()).collect(Collectors.toCollection(TreeSet::new));
    }

    /** Os lances legais em texto ("e2e4", "e7e8=D"), em ordem. */
    public static List<String> legais(Motor m) {
        return m.lancesLegais().stream().map(Lance::toString).sorted().toList();
    }

    public static void jogar(Motor m, String... lances) {
        for (String s : lances) m.jogar(Lance.de(s));
    }

    public static long perft(Motor m, int profundidade) {
        if (profundidade == 0) return 1;
        long n = 0;
        for (Lance x : m.lancesLegais()) {
            if (profundidade == 1) { n++; continue; }
            m.jogar(x);
            n += perft(m, profundidade - 1);
            m.desfazer();
        }
        return n;
    }
}
