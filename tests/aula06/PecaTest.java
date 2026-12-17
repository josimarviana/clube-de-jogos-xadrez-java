package aula06;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 6: a Peca com a porta trancada (a classe está pronta em student-engine/aula06). */
class PecaTest {

    @Test
    void normal_osGettersMostramSemDeixarMudar() {
        Peca cavalo = new Peca("Cavalo", "pretas", "g8");
        assertEquals("Cavalo", cavalo.getNome());
        assertEquals("pretas", cavalo.getCor());
        assertEquals("g8", cavalo.getPosicao().casa());
        assertTrue(cavalo.estaEmJogo());
        assertEquals("Cavalo das pretas em g8", cavalo.descricao());
    }

    @Test
    void normal_oSimboloDizACor() {
        assertEquals('R', new Peca("Rei", "brancas", "e1").simbolo());
        assertEquals('r', new Peca("Rei", "pretas", "e8").simbolo());
        assertEquals('p', new Peca("Peão", "pretas", "a7").simbolo());
    }

    @Test
    void limite_cantosDoTabuleiro() {
        assertEquals("a8", new Peca("Torre", "pretas", "a8").getPosicao().casa());
        assertEquals("h1", new Peca("Torre", "brancas", new Posicao(7, 7)).getPosicao().casa());
    }

    @Test
    void invalido_aPecaNasceValidaComoNaAula5() {
        assertThrows(IllegalArgumentException.class, () -> new Peca("Rei", null, "e1"));
        assertThrows(IllegalArgumentException.class, () -> new Peca("Rei", "azuis", "e1"));
        assertThrows(IllegalArgumentException.class, () -> new Peca(" ", "brancas", "e1"));
        assertThrows(IllegalArgumentException.class, () -> new Peca("Rei", "brancas", (Posicao) null));
        assertThrows(IllegalArgumentException.class, () -> new Peca("Rei", "brancas", "e9"));
    }
}
