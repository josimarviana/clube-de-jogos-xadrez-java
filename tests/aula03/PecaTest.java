package aula03;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Os seis testes da aula 3 (a Peca vem pronta, em student-engine/aula03). */
class PecaTest {

    private Peca peca(String nome, int linha, int coluna) {
        Peca p = new Peca();
        p.nome = nome;
        p.linha = linha;
        p.coluna = coluna;
        return p;
    }

    @Test
    void torreAndaDentroDoTabuleiro() {
        Peca torre = peca("torre", 4, 3);
        assertTrue(torre.mover(4, 0));
        assertEquals("a4", torre.casa());
    }

    @Test
    void capturaLevaATorreParaACasaDoAlvo() {
        Peca torre = peca("torre", 4, 3);
        Peca cavalo = peca("cavalo", 4, 6);
        assertTrue(torre.capturar(cavalo));
        assertFalse(cavalo.estaEmJogo());
        assertEquals("g4", torre.casa());
    }

    @Test
    void cantosDoTabuleiroValem() {
        Peca torre = peca("torre", 7, 0);
        assertEquals("a1", torre.casa());
        assertTrue(torre.mover(0, 7));
        assertEquals("h8", torre.casa());
    }

    @Test
    void naoSaiDoTabuleiro() {
        Peca torre = peca("torre", 4, 3);
        assertFalse(torre.mover(9, 3));
        assertFalse(torre.mover(4, -1));
        assertEquals("d4", torre.casa());
    }

    @Test
    void pecaCapturadaNaoSeMove() {
        Peca torre = peca("torre", 4, 3);
        torre.serCapturada();
        assertFalse(torre.mover(2, 5));
    }

    @Test
    void naoCapturaQuemJaFoiCapturado() {
        Peca torre = peca("torre", 4, 3);
        Peca bispo = peca("bispo", 2, 5);
        bispo.serCapturada();
        assertFalse(torre.capturar(bispo));
        assertEquals("d4", torre.casa());
    }
}
