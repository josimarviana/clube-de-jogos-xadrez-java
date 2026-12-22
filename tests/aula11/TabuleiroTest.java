package aula11;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 11: o Tabuleiro cria as subclasses e pergunta a cada uma se ela anda assim. */
class TabuleiroTest {

    @Test
    void normal_aPosicaoInicialTemAsSubclasses() {
        Tabuleiro t = Tabuleiro.posicaoInicial();
        assertInstanceOf(Torre.class, t.pecaEm("a1"));
        assertInstanceOf(Cavalo.class, t.pecaEm("b1"));
        assertInstanceOf(Bispo.class, t.pecaEm("c1"));
        assertInstanceOf(Bispo.class, t.pecaEm("f8"));
        assertInstanceOf(Torre.class, t.pecaEm("h8"));
        // o rei, a dama e o peão ainda são só Peca
        assertEquals(Peca.class, t.pecaEm("e1").getClass());
        assertEquals(Peca.class, t.pecaEm("d8").getClass());
        assertEquals(Peca.class, t.pecaEm("e2").getClass());
        assertEquals(16, t.contarPecas(Cor.BRANCAS));
    }

    @Test
    void invalido_oCavaloNaoAtravessaOTabuleiro() {
        Tabuleiro t = Tabuleiro.posicaoInicial();
        Peca cavalo = t.pecaEm("b1");
        assertFalse(t.mover("b1h8"), "o lance da Carla");
        assertSame(cavalo, t.pecaEm("b1"));
        assertInstanceOf(Torre.class, t.pecaEm("h8"));
        assertTrue(t.pecaEm("h8").estaEmJogo());
        assertEquals(16, t.contarPecas(Cor.PRETAS), "nada foi capturado");
    }

    @Test
    void normal_cadaPecaAndaDoSeuJeito() {
        Tabuleiro t = Tabuleiro.posicaoInicial();
        assertTrue(t.mover("b1c3"), "cavalo em L");
        assertTrue(t.mover("e2e4"), "o peão ainda não tem classe");
        assertTrue(t.mover("f1c4"), "bispo na diagonal");
        assertFalse(t.mover("c4c6"), "bispo em linha reta");
        assertFalse(t.mover("c3c5"), "cavalo em linha reta");
        assertFalse(t.mover("h1h2"), "torre em linha reta, mas a casa é do próprio peão");
    }

    @Test
    void limite_aTorreLembraQueSeMexeu() {
        Tabuleiro t = new Tabuleiro();
        Torre a1 = new Torre(Cor.BRANCAS, "a1");
        Torre h1 = new Torre(Cor.BRANCAS, "h1");
        t.colocar(a1);
        t.colocar(h1);
        assertFalse(a1.jaSeMoveu());
        assertTrue(t.mover("a1a5"));
        assertSame(a1, t.pecaEm("a5"));
        assertEquals(Posicao.de("a5"), a1.getPosicao(), "a torre sabe onde está");
        assertTrue(t.estaVazia("a1"));
        assertTrue(a1.jaSeMoveu());
        assertFalse(h1.jaSeMoveu());
        assertFalse(t.mover("h1g2"), "torre na diagonal");
        assertFalse(h1.jaSeMoveu(), "o lance recusado não conta");
    }

    @Test
    void normal_aListaDePecasGuardaAsSubclasses() {
        Partida p = new Partida(new Socio("Elisa"), new Socio("Carla"));
        for (String lance : List.of("e2e4", "d7d5", "e4d5", "g8f6", "b1c3", "f6d5", "c3d5", "d8d5")) {
            assertTrue(p.jogar(lance), lance);
        }
        List<Peca> capturadas = p.capturadas();
        assertEquals(4, capturadas.size());
        assertInstanceOf(Cavalo.class, capturadas.get(2), "o cavalo preto, capturado em d5");
        assertInstanceOf(Cavalo.class, capturadas.get(3), "o cavalo branco, capturado em d5");
        assertEquals(List.of(TipoPeca.CAVALO, TipoPeca.PEAO), p.perdidas(Cor.BRANCAS));
    }
}
