package aula16;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 16: o lance que não vale lança uma exceção, diz o motivo e não muda nada. */
class LanceRecusadoTest {

    static Partida nova() {
        return new Partida(new Socio("Carla"), new Socio("Davi"));
    }

    static Partida depoisDe(String... lances) {
        Partida p = nova();
        for (String lance : lances) p.jogar(lance);
        return p;
    }

    /** Tenta o lance e devolve a mensagem da recusa. */
    static String recusa(Partida p, String lance) {
        return assertThrows(IllegalArgumentException.class, () -> p.jogar(lance), lance).getMessage();
    }

    @Test
    void normal_lanceQueValeMudaAVezEASumula() {
        Partida p = depoisDe("e2e4");
        assertEquals(Cor.PRETAS, p.getVez());
        assertEquals("1. e4", p.notacao());
    }

    @Test
    void normal_perguntarNaoLancaNemJoga() {
        Partida p = nova();
        assertTrue(p.ehLegal(Lance.de("e2e4")));
        assertFalse(p.ehLegal(Lance.de("e2e5")));
        assertFalse(p.ehLegal(Lance.de("e7e5")), "a vez é das brancas");
        assertEquals(0, p.numeroDeLances());
    }

    @Test
    void invalido_aMensagemDizOMotivo() {
        Partida p = depoisDe("e2e4", "e7e5");
        assertEquals("lance ilegal f1c5: Bispo de f1 não chega a c5", recusa(p, "f1c5"));
        assertEquals("lance ilegal e4e5: Peão de e4 não captura em e5", recusa(p, "e4e5"));
        assertEquals("lance ilegal d1d2: d2 já tem uma peça das brancas", recusa(p, "d1d2"));
        assertEquals("lance ilegal a1a4: há uma peça entre a1 e a4", recusa(p, "a1a4"));
        assertEquals("lance ilegal e2e3: a casa e2 está vazia", recusa(p, "e2e3"));
        assertEquals("lance ilegal b8c6: a vez é das brancas", recusa(p, "b8c6"));
    }

    @Test
    void invalido_oReiNaoPodeSerCapturado() {
        Partida p = depoisDe("e2e4", "f7f6", "d1h5", "a7a6");
        assertEquals("lance ilegal h5e8: o rei não pode ser capturado", recusa(p, "h5e8"));
    }

    @Test
    void invalido_depoisDaRecusaNadaMudou() {
        Partida p = depoisDe("e2e4", "e7e5", "f1c4", "b8c6", "d1h5", "g8f6");
        String antes = p + p.notacao() + p.desenhar() + p.capturadas() + p.historico();
        for (String lance : List.of("h5h8", "c4f8", "e4e5", "f6h5", "a3a4", "h5e8")) {
            recusa(p, lance);
            assertEquals(antes, p + p.notacao() + p.desenhar() + p.capturadas() + p.historico(), lance);
        }
    }

    @Test
    void limite_depoisDaRecusaAPartidaContinua() {
        Partida p = depoisDe("e2e4", "e7e5");
        recusa(p, "f1c5");
        p.jogar("f1c4");
        assertEquals("1. e4 e5 2. Bc4", p.notacao());
    }

    @Test
    void invalido_textoMalEscritoESemLance() {
        Partida p = nova();
        assertEquals("lance malformado: e2", recusa(p, "e2"));
        assertEquals("casa fora do tabuleiro: (-1, 4)", recusa(p, "e2e9"));
        assertThrows(IllegalArgumentException.class, () -> p.jogar((Lance) null));
        assertThrows(IllegalArgumentException.class, () -> new Tabuleiro().mover("e2e4"), "tabuleiro vazio");
    }
}
