package aula19;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 19: xeque e xeque-mate, com a posição montada por um texto. */
class XequeMateTest {

    private static Partida de(String fen) {
        return new Partida(new Socio("Carla"), new Socio("Davi"),
                Fen.tabuleiro(fen), Fen.vez(fen));
    }

    @ParameterizedTest(name = "{1}")
    @CsvSource({"4k3/8/8/8/8/8/8/4R1K1 b - -, torre na coluna",
                "4k3/8/8/7B/8/8/8/6K1 b - -, bispo na diagonal",
                "4k3/8/3N4/8/8/8/8/6K1 b - -, cavalo",
                "4k3/3P4/8/8/8/8/8/6K1 b - -, peão na diagonal",
                "8/8/8/8/8/8/3p4/4K1k1 w - -, peão das pretas"})
    void normal_xeque(String fen, String quem) {
        assertTrue(de(fen).estaEmXeque(), quem);
    }

    @ParameterizedTest(name = "{1}")
    @CsvSource({"4k3/4p3/8/8/8/8/8/4R1K1 b - -, uma peça no caminho",
                "4k3/4P3/8/8/8/8/8/6K1 b - -, o peão não captura para a frente",
                "4k3/8/8/8/8/8/8/4r1K1 b - -, a torre é do próprio rei",
                "4k3/8/8/8/8/8/8/4R1K1 w - -, o xeque é no rei de quem não joga"})
    void limite_naoEXeque(String fen, String porque) {
        assertFalse(de(fen).estaEmXeque(), porque);
    }

    @ParameterizedTest(name = "{1}")
    @CsvSource({"R5k1/5ppp/8/8/8/8/8/6K1 b - -, mate do corredor",
                "r1bqkb1r/pppp1Qpp/2n2n2/4p3/2B1P3/8/PPPP1PPP/RNB1K1NR b KQkq -, mate do pastor",
                "1n1Rkb1r/p4ppp/4q3/4p1B1/4P3/8/PPP2PPP/2K5 b k -, Morphy",
                "rnb1kbnr/pppp1ppp/8/4p3/6Pq/5P2/PPPPP2P/RNBQKBNR w KQkq -, mate nas brancas"})
    void normal_xequeMate(String fen, String nome) {
        assertTrue(de(fen).estaEmXequeMate(), nome);
    }

    @ParameterizedTest(name = "{1}")
    @CsvSource({"R5k1/5pp1/7p/8/8/8/8/6K1 b - -, o rei foge por h7",
                "R5k1/5ppp/8/8/8/8/3r4/6K1 b - -, a torre cobre em d8",
                "R5k1/5ppp/8/8/4b3/8/8/6K1 b - -, o bispo captura em a8"})
    void limite_xequeComUmaSaidaNaoEMate(String fen, String saida) {
        assertTrue(de(fen).estaEmXeque());
        assertFalse(de(fen).estaEmXequeMate(), saida);
    }

    @Test
    void limite_semLanceESemXequeNaoEMate() {
        assertFalse(de("7k/5Q2/6K1/8/8/8/8/8 b - -").estaEmXequeMate(), "é afogamento");
    }

    @Test
    void limite_oRoqueNaoSalvaDoMate() {
        // a torre de e8 dá xeque e o bispo de a6 cobre f1: só o roque tiraria o rei dali
        assertTrue(de("4r1k1/8/b7/8/8/8/3P1P2/3RK2R w K -").estaEmXequeMate());
    }

    @Test
    void normal_depoisDoMateNinguemJoga() {
        Partida p = new Partida(new Socio("Carla"), new Socio("Davi"));
        for (String lance : "e2e4 e7e5 f1c4 b8c6 d1h5 g8f6 h5f7".split(" ")) p.jogar(lance);

        LanceIlegalException e =
                assertThrows(LanceIlegalException.class, () -> p.jogar("a7a6"));

        assertEquals("lance ilegal a7a6: a partida acabou em xeque-mate", e.getMessage());
        assertEquals("Carla (brancas) x Davi (pretas), 7 lances, xeque-mate das brancas",
                p.toString());
    }
}
