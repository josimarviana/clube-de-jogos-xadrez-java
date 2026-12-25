package aula24;

import contrato.Lance;
import contrato.LanceIlegalException;
import contrato.Motor;
import org.junit.jupiter.api.Test;

import static apoio.Xadrez.*;
import static org.junit.jupiter.api.Assertions.*;

/** O motor pelo contrato: o motor também recusa com exceção (a ideia é da aula 16; a LanceIlegalException, da 17). */
class ExcecoesDoMotorTest {

    @Test
    void normal_lanceLegalMudaAVez() {
        Motor m = inicial();
        m.jogar(Lance.de("e2e4"));
        assertEquals(contrato.Cor.PRETAS, m.getVez());
        assertEquals(1, m.getHistorico().size());
    }

    @Test
    void invalido_lanceIlegalLancaExcecaoENadaMuda() {
        Motor m = inicial();
        String antes = m.paraFen();
        LanceIlegalException e = assertThrows(LanceIlegalException.class, () -> m.jogar(Lance.de("e2e5")));
        assertEquals(Lance.de("e2e5"), e.getLance());
        assertEquals(antes, m.paraFen());
        assertTrue(m.getHistorico().isEmpty());
    }

    @Test
    void invalido_pecaDoAdversario() {
        Motor m = inicial();
        assertThrows(LanceIlegalException.class, () -> m.jogar(Lance.de("e7e5")));
        assertFalse(m.ehLegal(Lance.de("e7e5")));
    }
}
