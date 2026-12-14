package aula07;

import contrato.Lance;
import contrato.Posicao;
import contrato.TipoPeca;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 7: record Posicao e record Lance. */
class RecordsTest {

    @Test
    void normal_equalsEHashCode() {
        Lance a = Lance.de("e2e4");
        Lance b = new Lance(Posicao.de("e2"), Posicao.de("e4"));
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals("e2e4", Lance.de("e2-e4").toString());
    }

    @Test
    void limite_promocao() {
        Lance x = Lance.de("a7a8=D");
        assertEquals(TipoPeca.DAMA, x.promocao());
        assertEquals("a7a8=D", x.toString());
        assertNotEquals(Lance.de("a7a8=D"), Lance.de("a7a8=C"));
    }

    @Test
    void invalido_lancesMalformados() {
        assertThrows(IllegalArgumentException.class, () -> Lance.de("e9e4"));
        assertThrows(IllegalArgumentException.class, () -> Lance.de("e2e2"));
        assertThrows(IllegalArgumentException.class, () -> Lance.de("e7e8=R"));
    }
}
