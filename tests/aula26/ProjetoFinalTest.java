package aula26;

import contrato.Motor;
import org.junit.jupiter.api.Test;

import static apoio.Xadrez.*;
import static org.junit.jupiter.api.Assertions.*;

/** Aula 26: projeto final. Regressão das outras aulas (rode mvn test) e o perft 4. */
class ProjetoFinalTest {

    @Test
    void perft4DaPosicaoInicial() {
        assertEquals(197_281, perft(inicial(), 4));
    }

    @Test
    void perftDeTresPosicoesClassicas() {
        Motor p3 = fen("8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - -");
        assertEquals(2812, perft(p3, 3));
        Motor p4 = fen("r3k2r/Pppp1ppp/1b3nbN/nP6/BBP1P3/q4N2/Pp1P2PP/R2Q1RK1 w kq -");
        assertEquals(9467, perft(p4, 3));
        Motor p5 = fen("rnbq1k1r/pp1Pbppp/2p5/8/2B5/8/PPP1NnPP/RNBQK2R w KQ -");
        assertEquals(1486, perft(p5, 2));
    }
}
