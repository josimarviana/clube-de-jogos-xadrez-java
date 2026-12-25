package aula22;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 22: o material, os lances que passam num critério e as capturas possíveis. */
class PlacarTest {

    private static Partida partida(String fen) {
        return new Partida(new Socio("Ana"), new Socio("Davi"), Fen.tabuleiro(fen), Fen.vez(fen));
    }

    private static Partida inicial() {
        return new Partida(new Socio("Ana"), new Socio("Davi"));
    }

    private static List<String> textos(List<Lance> lances) {
        return lances.stream().map(Lance::toString).toList();
    }

    @Test
    void normal_oPlacarDaAbertura() {
        assertEquals("brancas 39 x 39 pretas (+0)", inicial().placar());
    }

    @Test
    void normal_oPlacarDepoisDeUmaCaptura() {
        Partida p = inicial();
        for (String lance : "e2e4 d7d5 e4d5".split(" ")) p.jogar(lance);
        assertEquals("brancas 39 x 38 pretas (+1)", p.placar());
        p.jogar("d8d5");
        assertEquals("brancas 38 x 38 pretas (+0)", p.placar());
    }

    @Test
    void limite_soOsReis() {
        assertEquals("brancas 0 x 0 pretas (+0)", partida("4k3/8/8/8/8/8/8/4K3 w - -").placar());
    }

    @Test
    void normal_asPretasNaFrente() {
        assertEquals("brancas 0 x 14 pretas (-14)", partida("4k3/8/8/2q5/8/r7/8/4K3 w - -").placar());
    }

    @Test
    void normal_contarPecasEAsTorresParadas() {
        Tabuleiro t = Tabuleiro.posicaoInicial();
        assertEquals(16, t.contarPecas(Cor.BRANCAS));
        assertEquals("[a1, h1]", t.torresSemMover(Cor.BRANCAS).toString());
        t.mover("h2h4");
        t.mover("h1h3");
        assertEquals("[a1]", t.torresSemMover(Cor.BRANCAS).toString());
    }

    @Test
    void limite_as64CasasEmOrdemESemRepetir() {
        assertEquals(64, Tabuleiro.CASAS.size());
        assertEquals(64, new HashSet<>(Tabuleiro.CASAS).size());
        assertEquals("a8", Tabuleiro.CASAS.getFirst().toString());
        assertEquals("b8", Tabuleiro.CASAS.get(1).toString());
        assertEquals("h1", Tabuleiro.CASAS.getLast().toString());
    }

    @Test
    void normal_os20LancesDaAberturaEmOrdem() {
        List<String> lances = textos(inicial().lancesValidos());
        assertEquals(20, lances.size());
        assertEquals(lances.stream().sorted().toList(), lances);
    }

    @Test
    void normal_soOsLancesQuePassamNoCriterio() {
        Partida p = inicial();
        assertEquals(List.of("b1a3", "b1c3", "g1f3", "g1h3"), textos(p.lancesValidos(
                lance -> p.pecaEm(lance.origem().toString()).orElseThrow().getTipo() == TipoPeca.CAVALO)));
    }

    @Test
    void limite_criterioQueNinguemPassa() {
        assertEquals(List.of(), inicial().lancesValidos(lance -> false));
    }

    @Test
    void normal_asCapturasDaMaisValiosaAMenos() {
        Partida p = partida("4k3/8/8/2p1q3/3P4/8/8/2R3K1 w - -");
        assertEquals(List.of("d4e5", "c1c5", "d4c5"), textos(p.capturasPossiveis()));
    }

    @Test
    void limite_semCapturas() {
        assertEquals(List.of(), inicial().capturasPossiveis());
    }

    @Test
    void normal_oValorDaCaptura() {
        Partida p = partida("4k3/8/8/2q1p3/3P4/8/8/4K3 w - -");
        assertEquals(9, p.valorDaCaptura(Lance.de("d4c5")));
        assertEquals(1, p.valorDaCaptura(Lance.de("d4e5")));
        assertEquals(0, p.valorDaCaptura(Lance.de("d4d5")));
    }

    @Test
    void normal_oGulosoSemOPorCaptura() {
        JogadorGuloso guloso = new JogadorGuloso();
        assertEquals(Lance.de("c1c5"), guloso.escolherLance(partida("4k3/8/8/2q1p3/3P4/8/8/2R1K3 w - -")),
                "duas tomam a dama: a primeira na ordem natural");
        assertEquals(Lance.de("a2a3"), guloso.escolherLance(inicial()), "sem captura, o primeiro lance");
    }

    @Test
    void invalido_oGulosoSemLanceAvisa() {
        Partida mate = inicial();
        for (String lance : "f2f3 e7e5 g2g4 d8h4".split(" ")) mate.jogar(lance);
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> new JogadorGuloso().escolherLance(mate));
        assertEquals("não há lance válido", e.getMessage());
    }
}
