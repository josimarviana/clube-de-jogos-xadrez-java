package aula06;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 6: o Tabuleiro só muda pela interface pública (a classe está pronta em student-engine/aula06). */
class TabuleiroTest {

    private Tabuleiro t;
    private Peca reiBranco;
    private Peca torreBranca;
    private Peca reiPreto;
    private Peca cavaloPreto;

    @BeforeEach
    void montar() {
        t = new Tabuleiro();
        reiBranco = new Peca("Rei", "brancas", "e1");
        torreBranca = new Peca("Torre", "brancas", "a1");
        reiPreto = new Peca("Rei", "pretas", "e8");
        cavaloPreto = new Peca("Cavalo", "pretas", "a5");
        t.colocar(reiBranco);
        t.colocar(torreBranca);
        t.colocar(reiPreto);
        t.colocar(cavaloPreto);
    }

    @Test
    void normal_colocarEProcurar() {
        assertSame(reiBranco, t.pecaEm("e1"));
        assertSame(reiPreto, t.pecaEm(new Posicao(0, 4)));
        assertTrue(t.estaVazia("e4"));
        assertNull(t.pecaEm("e4"));
        assertEquals(2, t.contarPecas("brancas"));
        assertEquals(2, t.contarPecas("pretas"));
    }

    @Test
    void normal_moverMantemAPecaEOTabuleiroDeAcordo() {
        assertTrue(t.mover("a1", "a3"));
        assertTrue(t.estaVazia("a1"));
        assertSame(torreBranca, t.pecaEm("a3"));
        assertEquals("a3", torreBranca.getPosicao().casa());
    }

    @Test
    void normal_moverParaACasaDoAdversarioCaptura() {
        assertTrue(t.mover("a1", "a5"));
        assertFalse(cavaloPreto.estaEmJogo());
        assertSame(torreBranca, t.pecaEm("a5"));
        assertEquals(1, t.contarPecas("pretas"));
        assertEquals("Cavalo das pretas em a5 (capturada)", cavaloPreto.descricao());
    }

    @Test
    void normal_oDesenhoMostraAsPecas() {
        String[] linhas = t.desenhar().split("\n");
        assertEquals(9, linhas.length);
        assertEquals("8 . . . . r . . .", linhas[0]);
        assertEquals("5 c . . . . . . .", linhas[3]);
        assertEquals("1 T . . . R . . .", linhas[7]);
        assertEquals("  a b c d e f g h", linhas[8]);
    }

    @Test
    void normal_aPosicaoInicialTemAs32Pecas() {
        Tabuleiro inicio = Tabuleiro.posicaoInicial();
        assertEquals(16, inicio.contarPecas("brancas"));
        assertEquals(16, inicio.contarPecas("pretas"));
        String[] linhas = inicio.desenhar().split("\n");
        assertEquals("8 t c b d r b c t", linhas[0]);
        assertEquals("2 P P P P P P P P", linhas[6]);
        assertEquals("Rei das pretas em e8", inicio.pecaEm("e8").descricao());
    }

    @Test
    void limite_cantosEAMesmaCasa() {
        t.colocar(new Peca("Torre", "brancas", "h1"));
        assertTrue(t.mover("h1", "h8"));
        assertEquals("h8", t.pecaEm("h8").getPosicao().casa());
        assertFalse(t.mover("h8", "h8"));
        assertSame(t.pecaEm("h8"), t.pecaEm(new Posicao(0, 7)));
    }

    @Test
    void invalido_moverQueNaoPodeNaoMudaNada() {
        String antes = t.desenhar();
        assertFalse(t.mover("d4", "d5"));   // origem vazia
        assertFalse(t.mover("a1", "e1"));   // destino com peça da mesma cor
        assertEquals(antes, t.desenhar());
        assertEquals("a1", torreBranca.getPosicao().casa());
    }

    @Test
    void invalido_oReiNaoSomeDoTabuleiro() {
        String antes = t.desenhar();
        assertFalse(t.mover("a5", "e1"));   // o cavalo preto tenta "capturar" o rei branco
        assertTrue(reiBranco.estaEmJogo());
        assertSame(reiBranco, t.pecaEm("e1"));
        assertSame(cavaloPreto, t.pecaEm("a5"));
        assertEquals(antes, t.desenhar());
    }

    @Test
    void invalido_colocarRecusaCasaOcupadaENull() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> t.colocar(new Peca("Dama", "brancas", "e1")));
        assertEquals("a casa e1 já está ocupada", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> t.colocar(null));
        assertSame(reiBranco, t.pecaEm("e1"));
    }
}
