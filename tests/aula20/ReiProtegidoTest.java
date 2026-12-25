package aula20;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 20: nenhum lance deixa o próprio rei em xeque, e o rei não roca por casa atacada. */
class ReiProtegidoTest {

    private static Partida de(String fen) {
        return new Partida(new Socio("Elisa"), new Socio("Bruno"),
                Fen.tabuleiro(fen), Fen.vez(fen));
    }

    @ParameterizedTest(name = "{2}")
    @CsvSource({
        "4r1k1/5ppp/8/8/8/8/5PPP/3QK3 w - -, d1d2, a dama ignora o xeque",
        "4r1k1/8/8/8/8/8/4B3/4K3 w - -, e2d3, o bispo está cravado",
        "4r1k1/8/8/8/8/8/4N3/4K3 w - -, e2c3, o cavalo está cravado",
        "3r2k1/8/8/8/8/8/8/4K3 w - -, e1d1, o rei entra na coluna da torre",
        "4r1k1/8/8/8/4K3/8/8/8 w - -, e4e3, o rei foge na mesma linha do ataque",
        "3r2k1/8/8/8/8/8/3n4/4K3 w - -, e1d2, o cavalo está protegido",
        "8/8/8/4k3/8/4K3/8/8 w - -, e3e4, um rei ao lado do outro",
        "3k4/8/8/8/3r4/6K1/8/3R4 w - -, g3g4, a torre cravada também ataca",
        "4k3/8/8/8/8/8/8/4RK2 b - -, e8e7, as pretas também"
    })
    void invalido_oReiFicariaEmXeque(String fen, String lance, String caso) {
        Partida p = de(fen);

        LanceIlegalException e =
                assertThrows(LanceIlegalException.class, () -> p.jogar(lance), caso);

        assertTrue(e.getMessage().endsWith("o rei das " + p.getVez() + " ficaria em xeque"),
                e.getMessage());
        assertFalse(p.lancesValidos().contains(Lance.de(lance)));
        assertEquals(fen, p.paraFen(), "a recusa não muda nada");
    }

    @Test
    void normal_emXequeSobramOsLancesQueSalvam() {
        assertEquals("[d1e2, e1d2, e1f1]",
                de("4r1k1/5ppp/8/8/8/8/5PPP/3QK3 w - -").lancesValidos().toString());
    }

    @Test
    void limite_aPecaCravadaAndaNaLinhaDoAtaque() {
        Partida p = de("4r1k1/8/8/8/8/8/4R3/4K3 w - -");

        assertFalse(p.movimentosValidos("e2").contains(Posicao.de("d2")));
        assertTrue(p.movimentosValidos("e2").contains(Posicao.de("e5")));
        assertTrue(p.movimentosValidos("e2").contains(Posicao.de("e8")), "e captura a torre");
    }

    @Test
    void limite_oReiTomaAPecaSemProtecao() {
        Partida p = de("6k1/8/8/8/8/8/3n4/4K3 w - -");

        p.jogar("e1d2");

        assertEquals("Rei das brancas em d2", p.pecaEm("d2").toString());
    }

    @ParameterizedTest(name = "{2}")
    @CsvSource({
        "4r1k1/8/8/8/8/8/8/4K2R w K -, e1g1, o rei não roca em xeque",
        "5rk1/8/8/8/8/8/8/4K2R w K -, e1g1, o rei não roca pela casa atacada f1",
        "6rk/8/8/8/8/8/8/4K2R w K -, e1g1, o rei não roca pela casa atacada g1",
        "3r2k1/8/8/8/8/8/8/R3K3 w Q -, e1c1, o rei não roca pela casa atacada d1",
        "2r3k1/8/8/8/8/8/8/R3K3 w Q -, e1c1, o rei não roca pela casa atacada c1",
        "4k2r/8/8/8/8/8/8/5RK1 b k -, e8g8, o rei não roca pela casa atacada f8"
    })
    void invalido_oRoquePorCasaAtacada(String fen, String lance, String motivo) {
        LanceIlegalException e =
                assertThrows(LanceIlegalException.class, () -> de(fen).jogar(lance));

        assertTrue(e.getMessage().endsWith(motivo), e.getMessage());
    }

    @ParameterizedTest(name = "{2}")
    @CsvSource({
        "1r4k1/8/8/8/8/8/8/R3K3 w Q -, e1c1, a torre passa por b1 atacada e o rei não",
        "r5k1/8/8/8/8/8/8/R3K3 w Q -, e1c1, a torre pode estar atacada"
    })
    void limite_oRoqueQueVale(String fen, String lance, String caso) {
        assertDoesNotThrow(() -> de(fen).jogar(lance), caso);
    }
}
