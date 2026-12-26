package aula25;

import aula24.Socio;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 25: a tabela de jogos, conferida contra o que a Carla pediu. */
class RodadasTest {

    static List<Socio> socios(int quantos) {
        return IntStream.rangeClosed(1, quantos).mapToObj(i -> new Socio("S" + i)).toList();
    }

    private static List<Rodada> tabela(int quantos) {
        return new Torneio(socios(quantos)).rodadas();
    }

    private static List<Confronto> todos(List<Rodada> rodadas) {
        return rodadas.stream().flatMap(r -> r.confrontos().stream()).toList();
    }

    @Test
    void normal_oitoSociosSeteRodadasDeQuatroMesas() {
        List<Rodada> rodadas = tabela(8);
        assertEquals(7, rodadas.size());
        for (Rodada rodada : rodadas) assertEquals(4, rodada.confrontos().size());
        assertEquals(List.of(1, 2, 3, 4, 5, 6, 7), rodadas.stream().map(Rodada::numero).toList());
    }

    @Test
    void normal_cadaParSeEnfrentaUmaVez() {
        for (int n = 2; n <= 12; n++) {
            Set<Set<Socio>> pares = new HashSet<>();
            List<Confronto> confrontos = todos(tabela(n));
            for (Confronto c : confrontos) pares.add(Set.of(c.brancas(), c.pretas()));
            assertEquals(n * (n - 1) / 2, confrontos.size(), n + " sócios");
            assertEquals(confrontos.size(), pares.size(), n + " sócios");
        }
    }

    @Test
    void normal_ninguemJogaEmDuasMesasNaMesmaRodada() {
        for (int n = 2; n <= 12; n++) {
            for (Rodada rodada : tabela(n)) {
                List<Socio> sentados = new ArrayList<>();
                for (Confronto c : rodada.confrontos()) {
                    sentados.add(c.brancas());
                    sentados.add(c.pretas());
                }
                rodada.folga().ifPresent(sentados::add);
                assertEquals(new HashSet<>(socios(n)), new HashSet<>(sentados));
                assertEquals(n, sentados.size());
            }
        }
    }

    @Test
    void limite_numeroImparCadaUmFolgaUmaVez() {
        List<Rodada> rodadas = tabela(7);
        assertEquals(7, rodadas.size());
        assertEquals(new HashSet<>(socios(7)), new HashSet<>(
                rodadas.stream().map(Rodada::folga).flatMap(Optional::stream).toList()));
    }

    @Test
    void limite_numeroParNinguemFolga() {
        for (Rodada rodada : tabela(8)) assertTrue(rodada.folga().isEmpty());
    }

    @Test
    void normal_asCoresFicamDivididas() {
        for (int n = 2; n <= 12; n++) {
            List<Confronto> confrontos = todos(tabela(n));
            for (Socio socio : socios(n)) {
                long brancas = confrontos.stream().filter(c -> c.brancas().equals(socio)).count();
                long pretas = confrontos.stream().filter(c -> c.pretas().equals(socio)).count();
                assertEquals(n % 2 == 0 ? 1 : 0, Math.abs(brancas - pretas), n + ": " + socio);
            }
        }
    }

    @Test
    void limite_doisSociosUmaRodada() {
        assertEquals("[S1 x S2]", tabela(2).getFirst().confrontos().toString());
        assertEquals(1, tabela(2).size());
    }

    @Test
    void invalido_poucosSociosOuRepetidos() {
        assertThrows(IllegalArgumentException.class, () -> new Torneio(null));
        assertThrows(IllegalArgumentException.class, () -> new Torneio(socios(1)));
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Torneio(List.of(new Socio("Ana"), new Socio("Ana"))));
        assertEquals("há um sócio inscrito duas vezes", e.getMessage());
    }

    @Test
    void invalido_ninguemMexeNaTabela() {
        List<Rodada> rodadas = tabela(4);
        assertThrows(UnsupportedOperationException.class, () -> rodadas.removeFirst());
        assertThrows(UnsupportedOperationException.class,
                () -> rodadas.getFirst().confrontos().removeFirst());
    }
}
