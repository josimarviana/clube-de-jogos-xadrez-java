package aula08;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 8: o TipoPeca, um enum com atributos e comportamento. */
class TipoPecaTest {

    @Test
    void normal_letraNomeValorESimbolo() {
        assertEquals(6, TipoPeca.values().length);
        assertEquals("D", TipoPeca.DAMA.getLetra());
        assertEquals("Cavalo", TipoPeca.CAVALO.getNome());
        assertEquals(5, TipoPeca.TORRE.getValor());
        assertEquals('D', TipoPeca.DAMA.simbolo(Cor.BRANCAS));
        assertEquals('d', TipoPeca.DAMA.simbolo(Cor.PRETAS));
        assertEquals("em L, pulando as outras peças", TipoPeca.CAVALO.comoAnda());
        assertSame(TipoPeca.CAVALO, TipoPeca.daLetra("C"));
    }

    @Test
    void limite_peaoSemLetraEReiSemValor() {
        assertEquals("", TipoPeca.PEAO.getLetra());
        assertEquals('P', TipoPeca.PEAO.simbolo(Cor.BRANCAS));
        assertEquals('p', TipoPeca.PEAO.simbolo(Cor.PRETAS));
        assertEquals(0, TipoPeca.REI.getValor());
        for (TipoPeca tipo : TipoPeca.values()) {
            assertFalse(tipo.comoAnda().isEmpty(), tipo + " sabe como anda");
        }
    }

    @Test
    void invalido_letraDesconhecida() {
        assertEquals("peça desconhecida: X",
                assertThrows(IllegalArgumentException.class, () -> TipoPeca.daLetra("X")).getMessage());
        assertThrows(IllegalArgumentException.class, () -> TipoPeca.daLetra(""), "o peão não tem letra");
        assertThrows(IllegalArgumentException.class, () -> TipoPeca.daLetra("d"), "a letra da notação é maiúscula");
        assertThrows(IllegalArgumentException.class, () -> TipoPeca.valueOf("PRINCESA"));
    }
}
