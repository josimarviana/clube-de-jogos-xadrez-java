package aula09;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 9: a Partida, que cria o próprio tabuleiro e conhece os dois sócios. */
class PartidaTest {

    private final Socio ana = new Socio("Ana");
    private final Socio davi = new Socio("Davi");
    private final Socio elisa = new Socio("Elisa");

    @Test
    void normal_partidaNova() {
        Partida p = new Partida(ana, davi);
        assertSame(ana, p.getBrancas());
        assertSame(davi, p.getPretas());
        assertEquals(Cor.BRANCAS, p.getVez());
        assertSame(ana, p.daVez());
        assertEquals(0, p.numeroDeLances());
        assertEquals("", p.notacao());
        assertEquals("Ana (brancas) x Davi (pretas), 0 lances, vez das brancas", p.toString());
        assertEquals("Peão das brancas em e2", p.pecaEm("e2").toString());
    }

    @Test
    void normal_aVezAlternaEOHistoricoGuardaOsLances() {
        Partida p = new Partida(ana, davi);
        assertTrue(p.jogar("e2e4"));
        assertSame(davi, p.daVez());
        assertTrue(p.jogar("e7e5"));
        assertTrue(p.jogar("g1f3"));
        assertEquals(Cor.PRETAS, p.getVez());
        assertEquals(3, p.numeroDeLances());
        assertEquals("1. e2e4 e7e5 2. g1f3", p.notacao());
        assertEquals(Lance.de("e7e5"), p.historico()[1]);
        assertEquals("Ana (brancas) x Davi (pretas), 3 lances, vez das pretas", p.toString());
    }

    @Test
    void limite_oMesmoSocioEmDuasPartidas() {
        Partida contraDavi = new Partida(ana, davi);
        Partida contraElisa = new Partida(ana, elisa);
        assertSame(contraDavi.getBrancas(), contraElisa.getBrancas(), "a Ana é a mesma nas duas");
        assertTrue(contraDavi.jogar("e2e4"));
        assertTrue(contraElisa.jogar("e2e4"), "o lance de uma partida não aparece na outra");
        assertTrue(contraDavi.jogar("e7e5"));
        assertNull(contraElisa.pecaEm("e5"), "cada partida tem o seu tabuleiro");
        assertEquals(2, contraDavi.numeroDeLances());
        assertEquals(1, contraElisa.numeroDeLances());
    }

    @Test
    void limite_oHistoricoEhUmaCopia() {
        Partida p = new Partida(ana, davi);
        p.jogar("e2e4");
        Lance[] copia = p.historico();
        copia[0] = Lance.de("a2a3");
        assertEquals(Lance.de("e2e4"), p.historico()[0]);
        assertEquals(1, p.historico().length);
    }

    @Test
    void limite_oHistoricoCheio() {
        Partida p = new Partida(ana, davi);
        String[] ida = {"g1f3", "g8f6", "f3g1", "f6g8"};
        for (int i = 0; i < Partida.MAX_LANCES; i++) {
            assertTrue(p.jogar(ida[i % 4]), "lance " + (i + 1));
        }
        assertEquals(Partida.MAX_LANCES, p.numeroDeLances());
        assertFalse(p.jogar("g1f3"), "o histórico está cheio");
        assertEquals(Cor.BRANCAS, p.getVez());
    }

    @Test
    void invalido_foraDaVezOuCasaVazia() {
        Partida p = new Partida(ana, davi);
        assertFalse(p.jogar("e7e5"), "as pretas não começam");
        assertFalse(p.jogar("e4e5"), "não há peça em e4");
        assertEquals(Cor.BRANCAS, p.getVez());
        assertEquals(0, p.numeroDeLances());
    }

    @Test
    void invalido_lanceRecusadoPeloTabuleiroNaoEntraNoHistorico() {
        Partida p = new Partida(ana, davi);
        assertFalse(p.jogar("d1d2"), "a dama não captura o próprio peão");
        assertEquals(Cor.BRANCAS, p.getVez());
        assertEquals("", p.notacao());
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
