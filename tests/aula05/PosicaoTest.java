package aula05;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 5: a Posicao é válida desde o início (a classe está pronta em student-engine/aula05). */
class PosicaoTest {

    @Test
    void normal_linha4coluna4EhE4() {
        assertEquals("e4", new Posicao(4, 4).casa());
        Posicao e4 = Posicao.de("e4");
        assertEquals(4, e4.linha);
        assertEquals(4, e4.coluna);
    }

    @Test
    void limite_cantosA8eH1() {
        assertEquals("a8", new Posicao(0, 0).casa());
        assertEquals("h1", new Posicao(7, 7).casa());
        assertEquals("h1", Posicao.de("h1").casa());
    }

    @Test
    void invalido_casaForaLancaExcecao() {
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class, () -> new Posicao(9, 3));
        assertEquals("casa fora do tabuleiro: (9, 3)", erro.getMessage());
        assertThrows(IllegalArgumentException.class, () -> new Posicao(0, -1));
        assertThrows(IllegalArgumentException.class, () -> Posicao.de("i1"));
        assertThrows(IllegalArgumentException.class, () -> Posicao.de("e9"));
        assertThrows(IllegalArgumentException.class, () -> Posicao.de("e44"));
        assertThrows(IllegalArgumentException.class, () -> Posicao.de(null));
    }
}
