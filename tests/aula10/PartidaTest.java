package aula10;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 10: a Partida com o histórico e as capturadas em listas que crescem. */
class PartidaTest {

    private final Socio ana = new Socio("Ana");
    private final Socio davi = new Socio("Davi");

    /** A partida da Ópera (Morphy, Paris, 1858) até o 11.º lance das pretas. */
    static final List<String> OPERA = List.of(
            "e2e4", "e7e5", "g1f3", "d7d6", "d2d4", "c8g4", "d4e5", "g4f3",
            "d1f3", "d6e5", "f1c4", "g8f6", "f3b3", "d8e7", "b1c3", "c7c6",
            "c1g5", "b7b5", "c3b5", "c6b5", "c4b5", "b8d7");

    static Partida jogada(Socio brancas, Socio pretas, List<String> lances) {
        Partida p = new Partida(brancas, pretas);
        for (String lance : lances) {
            assertTrue(p.jogar(lance), lance);
        }
        return p;
    }

    @Test
    void normal_partidaNova() {
        Partida p = new Partida(ana, davi);
        assertEquals(0, p.numeroDeLances());
        assertTrue(p.historico().isEmpty());
        assertTrue(p.capturadas().isEmpty());
        assertNull(p.ultimoLance());
        assertEquals("Ana (brancas) x Davi (pretas), 0 lances, vez das brancas", p.toString());
    }

    @Test
    void normal_oHistoricoGuardaOsLancesEmOrdem() {
        Partida p = jogada(ana, davi, List.of("e2e4", "e7e5", "g1f3"));
        assertEquals(List.of(Lance.de("e2e4"), Lance.de("e7e5"), Lance.de("g1f3")), p.historico());
        assertEquals(Lance.de("g1f3"), p.ultimoLance());
        assertEquals("1. e2e4 e7e5 2. g1f3", p.notacao());
        assertSame(davi, p.daVez());
    }

    @Test
    void normal_asCapturadasDaEscandinava() {
        Partida p = jogada(ana, davi, List.of("e2e4", "d7d5", "e4d5", "d8d5"));
        List<Peca> capturadas = p.capturadas();
        assertEquals(2, capturadas.size());
        assertEquals("Peão das pretas em d5 (capturada)", capturadas.get(0).toString());
        assertEquals("Peão das brancas em d5 (capturada)", capturadas.get(1).toString());
        assertEquals(List.of(TipoPeca.PEAO), p.perdidas(Cor.PRETAS));
        assertEquals(38, p.material(Cor.BRANCAS));
        assertEquals(38, p.material(Cor.PRETAS));
    }

    @Test
    void normal_asPerdidasDaMaisFortePraMaisFraca() {
        Partida p = jogada(ana, davi, OPERA);
        assertEquals(List.of(TipoPeca.CAVALO, TipoPeca.CAVALO, TipoPeca.PEAO), p.perdidas(Cor.BRANCAS));
        assertEquals(List.of(TipoPeca.BISPO, TipoPeca.PEAO, TipoPeca.PEAO, TipoPeca.PEAO), p.perdidas(Cor.PRETAS));
        assertEquals(7, p.capturadas().size());
        assertEquals(32, p.material(Cor.BRANCAS));
        assertEquals(33, p.material(Cor.PRETAS));
    }

    @Test
    void limite_passaDosTrezentosLances() {
        Partida p = new Partida(ana, davi);
        String[] ida = {"g1f3", "g8f6", "f3g1", "f6g8"};
        for (int i = 0; i < 400; i++) {
            assertTrue(p.jogar(ida[i % 4]), "lance " + (i + 1));
        }
        assertEquals(400, p.numeroDeLances());
        assertEquals(400, p.historico().size());
        assertEquals(Lance.de("f6g8"), p.ultimoLance());
        assertEquals(Cor.BRANCAS, p.getVez());
    }

    @Test
    void limite_oQueAPartidaDevolveNaoMuda() {
        Partida p = jogada(ana, davi, List.of("e2e4", "d7d5", "e4d5"));
        List<Lance> antes = p.historico();
        assertThrows(UnsupportedOperationException.class, () -> antes.add(Lance.de("a2a3")));
        assertThrows(UnsupportedOperationException.class, () -> p.capturadas().clear());
        assertTrue(p.jogar("d8d5"));
        assertEquals(3, antes.size(), "a lista devolvida antes não acompanha a partida");
        assertEquals(4, p.historico().size());
        assertEquals(2, p.capturadas().size());
    }

    @Test
    void invalido_lanceRecusadoNaoEntraEmLista() {
        Partida p = new Partida(ana, davi);
        assertFalse(p.jogar("e7e5"), "as pretas não começam");
        assertFalse(p.jogar("d1d2"), "a dama não captura o próprio peão");
        assertTrue(p.historico().isEmpty());
        assertTrue(p.capturadas().isEmpty());
        assertEquals(Cor.BRANCAS, p.getVez());
    }

    @Test
    void invalido_socios() {
        assertThrows(IllegalArgumentException.class, () -> new Partida(null, davi));
        assertThrows(IllegalArgumentException.class, () -> new Partida(ana, null));
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Partida(ana, new Socio("Ana")));
        assertEquals("ninguém joga contra si mesmo: Ana", e.getMessage());
    }
}
