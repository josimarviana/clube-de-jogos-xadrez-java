package aula24;

import aluno.JogadorMinimax;
import contrato.Lance;
import contrato.Motor;
import org.junit.jupiter.api.Test;

import static apoio.Xadrez.*;
import static org.junit.jupiter.api.Assertions.*;

/** Aula 24: o minimax. */
class MinimaxTest {

    @Test
    void normal_achaOMateEm1() {
        // mate do corredor: a torre vai a a8
        Motor m = fen("6k1/5ppp/8/8/8/8/8/R5K1 w - -");
        assertEquals(Lance.de("a1a8"), new JogadorMinimax(2).escolherLance(m.copiar()));
    }

    @Test
    void limite_profundidade1TomaADama() {
        Motor m = fen("4k3/8/8/3q4/8/8/8/3RK3 w - -");
        assertEquals(Lance.de("d1d5"), new JogadorMinimax(1).escolherLance(m.copiar()));
    }

    @Test
    void invalido_naoMexeNoMotorRecebido() {
        Motor m = inicial();
        Motor copia = m.copiar();
        new JogadorMinimax(2).escolherLance(copia);
        assertEquals(m.paraFen(), copia.paraFen());
        assertTrue(copia.getHistorico().isEmpty());
    }
}
