package aula07;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 7: o que é record, o que é classe, e quem é igual a quem. */
class IgualdadeTest {

    @Test
    void normal_oPeaoChegouAE4() {
        Tabuleiro t = Tabuleiro.posicaoInicial();
        assertTrue(t.mover(Lance.de("e2e4")));
        Peca peao = t.pecaEm("e4");
        assertEquals(Posicao.de("e4"), peao.getPosicao(), "a pergunta do Davi");
        assertEquals("Peão das brancas em e4", peao.toString());
        assertTrue(t.mover("e7-e5"));
        assertTrue(t.toString().contains("4 . . . . P . . ."), t.toString());
        assertTrue(t.toString().contains("5 . . . . p . . ."), t.toString());
    }

    @Test
    void limite_pecasDiferentesNaoSaoIguais() {
        Peca a = new Peca("Peão", "brancas", "e2");
        Peca b = new Peca("Peão", "brancas", "e2");
        assertNotEquals(a, b, "duas peças são duas peças, mesmo com tudo igual");
        assertEquals(a, a);
        Tabuleiro t = new Tabuleiro();
        t.colocar(a);
        t.mover("e2e4");
        assertSame(a, t.pecaEm("e4"), "o peão que andou é o mesmo objeto");
        assertEquals("Peão das brancas em e4", a.toString());
    }

    @Test
    void invalido_lanceRecusadoNaoMudaNada() {
        Tabuleiro t = Tabuleiro.posicaoInicial();
        String antes = t.toString();
        assertFalse(t.mover(Lance.de("e3e4")), "casa de origem vazia");
        assertFalse(t.mover(Lance.de("a1a2")), "destino com peça da mesma cor");
        assertEquals(antes, t.toString());
        assertThrows(IllegalArgumentException.class, () -> t.mover("e2e2"));
    }

    @Test
    void normal_recordsEClasses() {
        assertTrue(Posicao.class.isRecord(), "a Posicao é um record");
        assertTrue(Lance.class.isRecord(), "o Lance é um record");
        assertFalse(Peca.class.isRecord(), "a Peca muda de casa: continua classe");
        assertFalse(Tabuleiro.class.isRecord(), "o Tabuleiro muda a cada lance: continua classe");
    }
}
