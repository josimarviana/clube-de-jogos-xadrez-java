package aula08;

import contrato.Cor;
import contrato.TipoPeca;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 8: enum Cor e enum TipoPeca. */
class EnumsTest {

    @Test
    void normal_letrasEmPortugues() {
        assertEquals("R", TipoPeca.REI.getLetra());
        assertEquals("D", TipoPeca.DAMA.getLetra());
        assertEquals("T", TipoPeca.TORRE.getLetra());
        assertEquals("B", TipoPeca.BISPO.getLetra());
        assertEquals("C", TipoPeca.CAVALO.getLetra());
        assertEquals("", TipoPeca.PEAO.getLetra());
    }

    @Test
    void limite_adversaria() {
        assertEquals(Cor.PRETAS, Cor.BRANCAS.adversaria());
        assertEquals(Cor.BRANCAS, Cor.PRETAS.adversaria());
    }

    @Test
    void invalido_valueOfDesconhecido() {
        assertThrows(IllegalArgumentException.class, () -> TipoPeca.valueOf("PRINCESA"));
    }
}
