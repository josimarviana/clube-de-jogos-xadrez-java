package aula24;

import contrato.Lance;
import contrato.Motor;
import org.junit.jupiter.api.Test;

import static apoio.Xadrez.*;
import static org.junit.jupiter.api.Assertions.*;

/** O roque pelo contrato: precisa do seu MotorDoAluno e do FEN, e por isso chega na aula 24. */
class RoqueDoMotorTest {

    @Test
    void normal_osDoisRoques() {
        Motor m = fen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq -");
        assertTrue(m.ehLegal(Lance.de("e1g1")), "O-O");
        assertTrue(m.ehLegal(Lance.de("e1c1")), "O-O-O");
        m.jogar(Lance.de("e1g1"));
        assertEquals("r3k2r/8/8/8/8/8/8/R4RK1 b kq -", m.paraFen(), "a torre pula o rei");
    }

    @Test
    void limite_depoisDeOReiMexerNaoHaRoque() {
        Motor m = fen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq -");
        jogar(m, "e1f1", "e8f8", "f1e1", "f8e8");
        assertFalse(m.ehLegal(Lance.de("e1g1")));
        assertFalse(m.ehLegal(Lance.de("e1c1")));
        assertEquals("r3k2r/8/8/8/8/8/8/R3K2R w - -", m.paraFen());
    }

    @Test
    void invalido_roquePassandoPorCasaAtacada() {
        // o bispo preto em f3 ataca d1: O-O-O é ilegal; O-O vale, mesmo com h1 atacada
        Motor m = fen("r3k2r/8/8/8/8/5b2/8/R3K2R w KQkq -");
        assertTrue(m.ehLegal(Lance.de("e1g1")));
        assertFalse(m.ehLegal(Lance.de("e1c1")));
    }

    @Test
    void invalido_roqueEmXeque() {
        Motor m = fen("r3k2r/8/8/8/8/8/4r3/R3K2R w KQkq -");
        assertTrue(m.estaEmXeque());
        assertFalse(m.ehLegal(Lance.de("e1g1")));
        assertFalse(m.ehLegal(Lance.de("e1c1")));
    }
}
