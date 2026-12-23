package aula13;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 13: o método modelo notacao, com o gancho prefixo que só o peão muda, e a súmula da Partida. */
class NotacaoTest {

    static String anota(Peca peca, String destino, boolean captura) {
        return peca.notacao(Posicao.de(destino), captura);
    }

    static Partida jogada(String... lances) {
        Partida p = new Partida(new Socio("Carla"), new Socio("Elisa"));
        for (String lance : lances) {
            assertTrue(p.jogar(lance), lance);
        }
        return p;
    }

    @Test
    void normal_cadaPecaSeAnota() {
        assertEquals("Re2", anota(new Rei(Cor.BRANCAS, "e1"), "e2", false));
        assertEquals("Dh5", anota(new Dama(Cor.BRANCAS, "d1"), "h5", false));
        assertEquals("Ta4", anota(new Torre(Cor.BRANCAS, "a1"), "a4", false));
        assertEquals("Bxf7", anota(new Bispo(Cor.BRANCAS, "c4"), "f7", true));
        assertEquals("Cf3", anota(new Cavalo(Cor.BRANCAS, "g1"), "f3", false));
        assertEquals("e4", anota(new Peao(Cor.BRANCAS, "e2"), "e4", false));
    }

    @Test
    void limite_oPeaoCapturaComAColunaDeOndeSai() {
        assertEquals("exd5", anota(new Peao(Cor.BRANCAS, "e4"), "d5", true));
        assertEquals("dxe4", anota(new Peao(Cor.PRETAS, "d5"), "e4", true));
        assertEquals("Cxe5", anota(new Cavalo(Cor.BRANCAS, "f3"), "e5", true), "as outras capturam com a letra");
    }

    @Test
    void normal_aSumulaDaAbertura() {
        Partida p = jogada("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "g8f6");
        assertEquals("1. e4 e5 2. Cf3 Cc6 3. Bc4 Cf6", p.notacao());
    }

    @Test
    void normal_asCapturasNaSumula() {
        Partida p = jogada("e2e4", "d7d5", "e4d5", "d8d5", "b1c3", "d5a5");
        assertEquals("1. e4 d5 2. exd5 Dxd5 3. Cc3 Da5", p.notacao());
        assertEquals(6, p.historico().size(), "o histórico em coordenadas continua lá");
        assertEquals("d5a5", p.ultimoLance().toString());
    }

    @Test
    void limite_sumulaVaziaEDeUmLance() {
        Partida p = jogada();
        assertEquals("", p.notacao());
        p.jogar("e2e4");
        assertEquals("1. e4", p.notacao());
    }

    @Test
    void invalido_lanceRecusadoNaoEntraNaSumula() {
        Partida p = jogada();
        assertFalse(p.jogar("e2e5"), "três casas");
        assertFalse(p.jogar("e7e5"), "não é a vez das pretas");
        assertFalse(p.jogar("d1h5"), "o peão de e2 fecha a diagonal");
        assertEquals("", p.notacao());
        assertTrue(p.jogar("e2e4"));
        assertFalse(p.jogar("d8h4"), "o peão de e7 fecha a diagonal");
        assertEquals("1. e4", p.notacao());
    }
}
