package aula05;

import contrato.Posicao;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 5: a Posicao é válida desde o início. */
class PosicaoTest {

    @Test
    void normal_linha4coluna4EhE4() {
        assertEquals("e4", new Posicao(4, 4).toString());
        assertEquals(new Posicao(4, 4), Posicao.de("e4"));
    }

    @Test
    void limite_cantosA8eH1() {
        assertEquals("a8", new Posicao(0, 0).toString());
        assertEquals("h1", new Posicao(7, 7).toString());
    }

    @Test
    void invalido_casaForaLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> new Posicao(8, 0));
        assertThrows(IllegalArgumentException.class, () -> new Posicao(0, -1));
        assertThrows(IllegalArgumentException.class, () -> Posicao.de("i1"));
    }
}
