package aula08;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 8: a Cor como enum. */
class CorTest {

    @Test
    void normal_duasCoresQueSeAlternam() {
        assertArrayEquals(new Cor[] {Cor.BRANCAS, Cor.PRETAS}, Cor.values());
        assertEquals(Cor.PRETAS, Cor.BRANCAS.adversaria());
        assertEquals(Cor.BRANCAS, Cor.PRETAS.adversaria());
        assertEquals("brancas", Cor.BRANCAS.toString());
        assertEquals("BRANCAS", Cor.BRANCAS.name());
        assertSame(Cor.BRANCAS, Cor.valueOf("BRANCAS"), "só existe um objeto BRANCAS");
    }

    @Test
    void limite_textoComMaiusculasEEspacos() {
        assertSame(Cor.BRANCAS, Cor.de("brancas"));
        assertSame(Cor.BRANCAS, Cor.de("Brancas"), "o Brancas do Fábio");
        assertSame(Cor.PRETAS, Cor.de(" PRETAS "));
        assertSame(Cor.BRANCAS, Cor.BRANCAS.adversaria().adversaria(), "duas trocas de vez voltam ao começo");
    }

    @Test
    void invalido_corQueNaoExiste() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Cor.de("roxas"));
        assertEquals("cor inválida: roxas (use brancas ou pretas)", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> Cor.de(null));
        assertThrows(IllegalArgumentException.class, () -> Cor.de(""));
        assertThrows(IllegalArgumentException.class, () -> Cor.valueOf("brancas"), "o valueOf usa o nome exato da constante");
    }
}
