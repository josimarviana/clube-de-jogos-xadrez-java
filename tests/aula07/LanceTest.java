package aula07;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 7: o Lance é um record de duas posições (pronto em student-engine/aula07). */
class LanceTest {

    @Test
    void normal_mesmoLanceEscritoDeTresJeitos() {
        Lance a = Lance.de("e2e4");
        Lance b = Lance.de("e2-e4");
        Lance c = new Lance(Posicao.de("e2"), new Posicao(4, 4));
        assertEquals(a, b);
        assertEquals(a, c);
        assertEquals(a.hashCode(), c.hashCode());
        assertEquals("e2e4", b.toString());
        assertEquals(Posicao.de("e2"), a.origem());
        assertEquals(Posicao.de("e4"), a.destino());
    }

    @Test
    void limite_deCantoACanto() {
        Lance ida = Lance.de("a1h8");
        Lance volta = Lance.de("h8a1");
        assertEquals("a1h8", ida.toString());
        assertNotEquals(ida, volta, "a ordem importa: origem e destino trocados são outro lance");
        assertEquals(ida.origem(), volta.destino());
    }

    @Test
    void invalido_lancesMalformados() {
        IllegalArgumentException parado = assertThrows(IllegalArgumentException.class, () -> Lance.de("e2e2"));
        assertEquals("a peça não sai do lugar: e2e2", parado.getMessage());
        assertThrows(IllegalArgumentException.class, () -> new Lance(Posicao.de("e2"), new Posicao(6, 4)),
                "duas posições e2, criadas de jeitos diferentes, também são a mesma casa");
        assertThrows(IllegalArgumentException.class, () -> Lance.de("e9e4"));
        assertThrows(IllegalArgumentException.class, () -> Lance.de("e2e"));
        assertThrows(IllegalArgumentException.class, () -> Lance.de(null));
        assertThrows(IllegalArgumentException.class, () -> new Lance(null, Posicao.de("e4")));
    }
}
