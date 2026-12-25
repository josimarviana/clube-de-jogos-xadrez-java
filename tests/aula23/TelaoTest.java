package aula23;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 23: o que a Carla vê, separado do que a partida decide. */
class TelaoTest {

    private static final String PERPETUO = "6k1/6p1/8/7Q/8/8/rr6/6K1 w - -";

    private static Partida de(String fen) {
        return new Partida(new Socio("Carla"), new Socio("Davi"), Fen.tabuleiro(fen), Fen.vez(fen));
    }

    private static Partida escandinava() {
        Partida p = new Partida(new Socio("Carla"), new Socio("Davi"));
        jogar(p, "e2e4 d7d5 e4d5 d8d5 b1c3 d5d2 c1d2");
        return p;
    }

    private static void jogar(Partida p, String lances) {
        for (String lance : lances.split(" ")) p.jogar(lance);
    }

    @Test
    void normal_oFenDaAbertura() {
        Telao telao = new Telao(new Partida(new Socio("Carla"), new Socio("Davi")));
        assertEquals("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1", telao.fen());
    }

    @Test
    void normal_osContadoresAndamEVoltamAZero() {
        Partida p = new Partida(new Socio("Carla"), new Socio("Davi"));
        Telao telao = new Telao(p);
        jogar(p, "g1f3 g8f6 f3g1");
        assertTrue(telao.fen().endsWith(" b KQkq - 3 2"), telao.fen());
        p.jogar("e7e5");
        assertTrue(telao.fen().endsWith(" w KQkq - 0 3"), telao.fen());
    }

    @Test
    void limite_aCapturaTambemZera() {
        Partida p = de("4k3/8/8/2p5/8/8/8/2R1K3 w - -");
        jogar(p, "e1e2 e8e7");
        assertEquals(2, p.semProgresso());
        p.jogar("c1c5");
        assertEquals(0, p.semProgresso());
    }

    @Test
    void limite_oFenDaCarlaEOEmpateDaElisaNoMesmoDia() {
        Partida p = de(PERPETUO);
        Telao telao = new Telao(p);
        for (int i = 0; i < 2; i++) jogar(p, "h5e8 g8h7 e8h5 h7g8");

        assertEquals(PERPETUO + " 8 5", telao.fen());
        assertEquals(3, p.repeticoes(), "o texto muda a cada lance; a posição, não");
        assertTrue(p.podePedirEmpate());
    }

    @Test
    void normal_oPlacarEAsCapturadas() {
        Telao telao = new Telao(escandinava());
        assertEquals("brancas 37 x 29 pretas (+8)", telao.placar());
        assertEquals(List.of(TipoPeca.DAMA, TipoPeca.PEAO),
                telao.capturadasPorValor(Cor.PRETAS).stream().map(Peca::getTipo).toList());
        assertEquals(Map.of(TipoPeca.PEAO, 2L), telao.contarPerdidas(Cor.BRANCAS));
        assertEquals(List.of(TipoPeca.DAMA, TipoPeca.PEAO), telao.perdidas(Cor.PRETAS));
    }

    @Test
    void normal_asCapturasDaMaisValiosaAMenos() {
        Telao telao = new Telao(de("4k3/8/8/2p1q3/3P4/8/8/2R3K1 w - -"));
        assertEquals("[d4e5, c1c5, d4c5]", telao.capturasPossiveis().toString());
    }

    @Test
    void limite_oTelaoAcompanhaAPartida() {
        Partida p = escandinava();
        Telao telao = new Telao(p);
        p.desfazer();
        assertEquals("brancas 37 x 38 pretas (-1)", telao.placar());
        assertEquals(List.of(TipoPeca.PEAO),
                telao.capturadasPorValor(Cor.PRETAS).stream().map(Peca::getTipo).toList());
    }

    @Test
    void invalido_semPartida() {
        assertThrows(IllegalArgumentException.class, () -> new Telao(null));
    }
}
