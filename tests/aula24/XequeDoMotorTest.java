package aula24;

import contrato.Lance;
import contrato.Motor;
import contrato.Situacao;
import org.junit.jupiter.api.Test;

import static apoio.Xadrez.*;
import static org.junit.jupiter.api.Assertions.*;

/** Motor do aluno: casas atacadas, xeque, mate, afogamento e empate combinado. */
class XequeDoMotorTest {

    @Test
    void normal_xeque() {
        Motor m = fen("4k3/8/8/8/8/8/8/R3K3 b - -");
        assertFalse(m.estaEmXeque());
        Motor x = fen("4k3/8/8/8/8/8/8/4KR2 b - -");
        assertFalse(x.estaEmXeque());
        Motor y = fen("4k3/8/8/8/8/8/8/4R1K1 b - -");
        assertTrue(y.estaEmXeque(), "a torre em e1 ataca o rei em e8");
    }

    @Test
    void limite_mateDoPastor() {
        Motor m = inicial();
        jogar(m, "e2e4", "e7e5", "f1c4", "b8c6", "d1h5", "g8f6", "h5f7");
        assertTrue(m.estaEmXeque());
        assertTrue(m.lancesLegais().isEmpty());
        assertEquals(Situacao.VITORIA_BRANCAS, m.getSituacao());
    }

    @Test
    void limite_afogamentoEhEmpate() {
        Motor m = fen("7k/5Q2/6K1/8/8/8/8/8 b - -");
        assertFalse(m.estaEmXeque());
        assertTrue(m.lancesLegais().isEmpty());
        assertEquals(Situacao.EMPATE, m.getSituacao());
    }

    @Test
    void invalido_lanceQueDeixaOReiEmXeque() {
        // o cavalo de e2 está cravado pela torre em e8
        Motor m = fen("4r2k/8/8/8/8/8/4N3/4K3 w - -");
        assertFalse(m.ehLegal(Lance.de("e2c3")));
        assertTrue(destinos(m, "e2").isEmpty());
    }

    @Test
    void normal_empateCombinado() {
        Motor m = inicial();
        m.combinarEmpate();
        assertEquals(Situacao.EMPATE, m.getSituacao());
        assertThrows(IllegalStateException.class, m::combinarEmpate);
    }
}
