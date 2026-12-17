package aula07;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 7: a Posicao é um record (a classe está pronta em student-engine/aula07). */
class PosicaoTest {

    @Test
    void normal_e4EhIgualAE4() {
        Posicao a = Posicao.de("e4");
        Posicao b = new Posicao(4, 4);
        assertNotSame(a, b, "são dois objetos");
        assertEquals(a, b, "com a mesma linha e a mesma coluna");
        assertEquals(a.hashCode(), b.hashCode(), "iguais pelo equals, o mesmo hashCode");
        assertEquals("e4", a.toString());
        assertEquals(4, a.linha());
        assertEquals(4, a.coluna());
    }

    @Test
    void normal_achaNoConjunto() {
        Set<Posicao> visitadas = new HashSet<>();
        visitadas.add(Posicao.de("e4"));
        visitadas.add(new Posicao(4, 4));
        assertEquals(1, visitadas.size(), "e4 entra uma vez só");
        assertTrue(visitadas.contains(Posicao.de("e4")));
        assertFalse(visitadas.contains(Posicao.de("d4")));
    }

    @Test
    void limite_cantosEAs64Casas() {
        assertEquals("a8", new Posicao(0, 0).toString());
        assertEquals("h1", new Posicao(7, 7).toString());
        assertEquals(Posicao.de("h1"), new Posicao(7, 7));
        Set<Posicao> todas = new HashSet<>();
        for (int l = 0; l < 8; l++) {
            for (int c = 0; c < 8; c++) {
                todas.add(new Posicao(l, c));
                todas.add(Posicao.de(new Posicao(l, c).toString()));
            }
        }
        assertEquals(64, todas.size(), "64 casas diferentes, cada uma contada uma vez");
    }

    @Test
    void invalido_diferentesENulos() {
        Posicao e4 = Posicao.de("e4");
        assertNotEquals(e4, Posicao.de("e5"));
        assertNotEquals(e4, Posicao.de("d4"));
        assertFalse(e4.equals(null), "nada é igual a null");
        assertFalse(e4.equals("e4"), "uma String não é uma Posicao");
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class, () -> new Posicao(9, 3));
        assertEquals("casa fora do tabuleiro: (9, 3)", erro.getMessage());
        assertThrows(IllegalArgumentException.class, () -> Posicao.de("i1"));
        assertThrows(IllegalArgumentException.class, () -> Posicao.de(null));
    }
}
