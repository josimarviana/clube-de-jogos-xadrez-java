package aula16;

import contrato.Lance;
import contrato.LanceIlegalException;
import contrato.Motor;
import org.junit.jupiter.api.Test;

import static apoio.Xadrez.*;
import static org.junit.jupiter.api.Assertions.*;

/** Aula 16: exceções no motor. */
class ExcecoesTest {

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
