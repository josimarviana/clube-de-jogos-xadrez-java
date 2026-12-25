package aula23;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 23: a contagem das posições sozinha, sem jogar uma partida. */
class RepeticoesTest {

    private static final Tabuleiro REIS = Fen.tabuleiro("4k3/8/8/8/8/8/8/4K3 w - -");

    @Test
    void normal_contaEDesconta() {
        Repeticoes r = new Repeticoes();
        r.contar(REIS, Cor.BRANCAS);
        r.contar(REIS.copiar(), Cor.BRANCAS);
        assertEquals(2, r.vezes(REIS, Cor.BRANCAS), "uma cópia é a mesma posição");
        r.descontar(REIS, Cor.BRANCAS);
        assertEquals(1, r.vezes(REIS, Cor.BRANCAS));
    }

    @Test
    void limite_aVezMudaAPosicaoEOQueNaoApareceuEZero() {
        Repeticoes r = new Repeticoes();
        r.contar(REIS, Cor.BRANCAS);
        assertEquals(0, r.vezes(REIS, Cor.PRETAS));
        r.descontar(REIS, Cor.PRETAS);
        assertEquals(0, r.vezes(REIS, Cor.PRETAS));
    }
}
