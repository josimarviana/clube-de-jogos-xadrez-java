package aula05;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 5: a Peca nasce válida (a classe está pronta em student-engine/aula05). */
class PecaTest {

    @Test
    void normal_oConstrutorGuardaTudo() {
        Peca cavalo = new Peca("Cavalo", "pretas", 0, 6);
        assertEquals("Cavalo", cavalo.nome);
        assertEquals("pretas", cavalo.cor);
        assertEquals("g8", cavalo.casa());
        assertTrue(cavalo.estaEmJogo());
        assertEquals("Cavalo das pretas em g8", cavalo.descricao());
    }

    @Test
    void normal_osTresConstrutoresDaoAMesmaPeca() {
        Peca a = new Peca("Torre", "brancas", 7, 0);
        Peca b = new Peca("Torre", "brancas", new Posicao(7, 0));
        Peca c = new Peca("Torre", "brancas", "a1");
        assertEquals(a.descricao(), b.descricao());
        assertEquals(a.descricao(), c.descricao());
    }

    @Test
    void normal_oConstrutorDeCopiaFazOutraPeca() {
        Peca rei = new Peca("Rei", "brancas", "e1");
        Peca teste = new Peca(rei);
        assertNotSame(rei, teste);
        teste.mover(6, 4);
        assertEquals("e1", rei.casa());
        assertEquals("e2", teste.casa());
    }

    @Test
    void limite_cantosEPecaCapturadaCopiada() {
        assertEquals("a8", new Peca("Torre", "pretas", "a8").casa());
        assertEquals("h1", new Peca("Torre", "brancas", 7, 7).casa());
        Peca capturada = new Peca("Bispo", "pretas", "h8");
        capturada.serCapturada();
        Peca copia = new Peca(capturada);
        assertFalse(copia.estaEmJogo());
        assertEquals("Bispo das pretas em h8 (capturada)", copia.descricao());
    }

    @Test
    void invalido_pecaSemCorOuForaDoTabuleiro() {
        IllegalArgumentException semCor = assertThrows(IllegalArgumentException.class,
                () -> new Peca("Cavalo", null, 4, 3));
        assertEquals("cor inválida: null (use brancas ou pretas)", semCor.getMessage());
        IllegalArgumentException fora = assertThrows(IllegalArgumentException.class,
                () -> new Peca("Cavalo", "brancas", 9, 3));
        assertEquals("casa fora do tabuleiro: (9, 3)", fora.getMessage());
        assertThrows(IllegalArgumentException.class, () -> new Peca("Cavalo", "azuis", 4, 3));
        assertThrows(IllegalArgumentException.class, () -> new Peca("", "brancas", 4, 3));
        assertThrows(IllegalArgumentException.class, () -> new Peca(null, "brancas", 4, 3));
        assertThrows(IllegalArgumentException.class, () -> new Peca("Cavalo", "brancas", "i1"));
    }

    @Test
    void invalido_semPosicaoOuSemPecaParaCopiar() {
        assertThrows(NullPointerException.class, () -> new Peca("Rei", "pretas", (Posicao) null));
        assertThrows(NullPointerException.class, () -> new Peca((Peca) null));
    }
}
