package aula23;

import contrato.Lance;
import contrato.LanceIlegalException;
import contrato.Motor;
import org.junit.jupiter.api.Test;

import static apoio.Xadrez.*;
import static org.junit.jupiter.api.Assertions.*;

/** Aula 23: regras, xeque e tela separados; regressão, notação e perft de 1 a 3. */
class RegressaoTest {

    @Test
    void normal_perftDaPosicaoInicial() {
        Motor m = inicial();
        assertEquals(20, perft(m, 1));
        assertEquals(400, perft(m, 2));
        assertEquals(8902, perft(m, 3));
        assertEquals(inicial().paraFen(), m.paraFen(), "o perft desfaz tudo o que joga");
    }

    @Test
    void normal_perftDaPosicaoKiwipete() {
        // posição clássica de teste, com roques, en passant e promoções por perto
        Motor m = fen("r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq -");
        assertEquals(48, perft(m, 1));
        assertEquals(2039, perft(m, 2));
    }

    @Test
    void normal_notacaoEmPortugues() {
        Motor m = inicial();
        assertEquals("Cf3", m.notacao(Lance.de("g1f3")));
        assertEquals("e4", m.notacao(Lance.de("e2e4")));
        assertEquals(Lance.de("g1f3"), m.lanceDaNotacao("Cf3"));
        jogar(m, "e2e4", "d7d5");
        assertEquals("exd5", m.notacao(Lance.de("e4d5")));
        assertEquals(Lance.de("e4d5"), m.lanceDaNotacao("exd5"));
    }

    @Test
    void limite_roquePromocaoEnPassantDesambiguacaoEMate() {
        assertEquals("O-O", fen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq -").notacao(Lance.de("e1g1")));
        assertEquals("O-O-O", fen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq -").notacao(Lance.de("e1c1")));
        assertEquals("e8=D+", fen("k7/4P3/8/8/8/8/8/4K3 w - -").notacao(Lance.de("e7e8=D")));
        assertEquals("exd6", fen("4k3/8/8/3pP3/8/8/8/4K3 w - d6").notacao(Lance.de("e5d6")));
        assertEquals("Tad1", fen("4k3/8/8/8/8/8/8/R4RK1 w - -").notacao(Lance.de("a1d1")));
        Motor pastor = inicial();
        jogar(pastor, "e2e4", "e7e5", "f1c4", "b8c6", "d1h5", "g8f6");
        assertEquals("Dxf7#", pastor.notacao(Lance.de("h5f7")));
    }

    @Test
    void invalido_notacaoSemLance() {
        Motor m = inicial();
        assertThrows(LanceIlegalException.class, () -> m.lanceDaNotacao("Cf6"));
        assertThrows(LanceIlegalException.class, () -> m.lanceDaNotacao("O-O"));
    }
}
