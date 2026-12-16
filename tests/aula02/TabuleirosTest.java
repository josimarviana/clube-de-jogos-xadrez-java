package aula02;

import static org.junit.jupiter.api.Assertions.*;

import aula02.xadrez.Tabuleiro;
import org.junit.jupiter.api.Test;

class TabuleirosTest {

    // normal
    @Test
    void oXadrezComecaPelaFileira8() {
        String[] linhas = Tabuleiro.desenhar(Tabuleiro.posicaoInicial()).split("\n");
        assertEquals("8  t c b d r b c t", linhas[0]);
        assertEquals("1  T C B D R B C T", linhas[7]);
        assertEquals("   a b c d e f g h", linhas[8]);
    }

    @Test
    void asDamasComecamPeloLadoDasPretas() {
        String[] linhas = aula02.damas.Tabuleiro.desenhar(aula02.damas.Tabuleiro.posicaoInicial()).split("\n");
        assertEquals(".p.p.p.p", linhas[0]);
        assertEquals("b.b.b.b.", linhas[7]);
    }

    @Test
    void osDoisTabuleirosConvivem() {
        assertEquals("aula02.xadrez", Tabuleiro.class.getPackageName());
        assertEquals("aula02.damas", aula02.damas.Tabuleiro.class.getPackageName());
        assertEquals(Tabuleiro.class.getSimpleName(), aula02.damas.Tabuleiro.class.getSimpleName());
    }

    // limite
    @Test
    void aPrimeiraEAUltimaLinha() {
        assertEquals(8, Tabuleiro.fileira(0));
        assertEquals(1, Tabuleiro.fileira(7));
    }

    // inválido
    @Test
    void linhaAbaixoDoTabuleiro() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Tabuleiro.fileira(8));
        assertEquals("linha fora do tabuleiro: 8", e.getMessage());
    }

    @Test
    void linhaAcimaDoTabuleiro() {
        assertThrows(IllegalArgumentException.class, () -> Tabuleiro.fileira(-1));
    }
}
