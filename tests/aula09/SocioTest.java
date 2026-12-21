package aula09;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 9: o sócio do clube, que a partida só conhece. */
class SocioTest {

    @Test
    void normal_nomeEIgualdade() {
        Socio ana = new Socio("Ana");
        assertEquals("Ana", ana.nome());
        assertEquals("Ana", ana.toString());
        assertEquals(ana, new Socio("Ana"), "um record compara pelo conteúdo");
    }

    @Test
    void limite_nomeComEspacos() {
        assertEquals("Davi", new Socio("  Davi ").nome());
    }

    @Test
    void invalido_semNome() {
        assertThrows(IllegalArgumentException.class, () -> new Socio(null));
        assertThrows(IllegalArgumentException.class, () -> new Socio(""));
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new Socio("   "));
        assertEquals("o sócio precisa de um nome", e.getMessage());
    }
}
