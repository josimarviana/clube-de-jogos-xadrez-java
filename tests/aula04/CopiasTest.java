package aula04;

import static org.junit.jupiter.api.Assertions.*;

import aula02.xadrez.Tabuleiro;
import org.junit.jupiter.api.Test;

/** Aula 4: copiar de propósito (a Peca e a Copia vêm prontas, em student-engine/aula04). */
class CopiasTest {

    private Peca peca(String nome, int linha, int coluna) {
        Peca p = new Peca();
        p.nome = nome;
        p.linha = linha;
        p.coluna = coluna;
        return p;
    }

    // normal
    @Test
    void duasVariaveisUmaPeca() {
        Peca torre = peca("Torre branca", 7, 0);
        Peca teste = torre;
        teste.mover(4, 0);
        assertSame(torre, teste);
        assertEquals("a4", torre.casa());
    }

    @Test
    void moverACopiaNaoMoveOriginal() {
        Peca torre = peca("Torre branca", 7, 0);
        Peca teste = torre.copia();
        assertNotSame(torre, teste);
        assertEquals("Torre branca em a1", teste.descricao());
        teste.mover(4, 0);
        assertEquals("a1", torre.casa());
        assertEquals("a4", teste.casa());
    }

    @Test
    void mexerNaCopiaDoTabuleiroNaoMexeNoOriginal() {
        char[][] tab = Tabuleiro.posicaoInicial();
        char[][] previa = Copia.doTabuleiro(tab);
        previa[6][4] = '.';
        previa[4][4] = 'P';
        assertEquals('P', tab[6][4]);
        assertEquals('.', tab[4][4]);
    }

    // limite
    @Test
    void oCloneDeUmTabuleiroDivideAsLinhas() {
        char[][] tab = Tabuleiro.posicaoInicial();
        char[][] raso = tab.clone();
        assertNotSame(tab, raso);
        assertSame(tab[6], raso[6]);
        raso[6][4] = '.';
        assertEquals('.', tab[6][4]);
    }

    @Test
    void aCopiaTemLinhasNovasDaPrimeiraAUltima() {
        char[][] tab = Tabuleiro.posicaoInicial();
        char[][] copia = Copia.doTabuleiro(tab);
        assertNotSame(tab[0], copia[0]);
        assertNotSame(tab[7], copia[7]);
        assertArrayEquals(tab, copia);
    }

    @Test
    void aCopiaDeUmaPecaCapturadaContinuaCapturada() {
        Peca cavalo = peca("Cavalo preto", 0, 7);
        cavalo.serCapturada();
        Peca copia = cavalo.copia();
        assertFalse(copia.estaEmJogo());
        assertEquals("h8", copia.casa());
    }

    // inválido
    @Test
    void naoHaTabuleiroParaCopiar() {
        assertThrows(IllegalArgumentException.class, () -> Copia.doTabuleiro(null));
    }

    @Test
    void variavelSemPecaLancaNullPointerException() {
        Peca rainha = null;
        assertThrows(NullPointerException.class, () -> rainha.copia());
    }
}
