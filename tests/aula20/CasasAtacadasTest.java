package aula20;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 20: o conjunto das casas que uma cor ataca. */
class CasasAtacadasTest {

    private static Set<Posicao> casas(String... nomes) {
        Set<Posicao> casas = new HashSet<>();
        for (String nome : nomes) casas.add(Posicao.de(nome));
        return casas;
    }

    @Test
    void normal_oCavaloNoCanto() {
        Tabuleiro t = new Tabuleiro();
        t.colocar(new Cavalo(Cor.BRANCAS, "a1"));

        assertEquals(casas("b3", "c2"), t.casasAtacadas(Cor.BRANCAS));
        assertEquals(Set.of(), t.casasAtacadas(Cor.PRETAS));
    }

    @Test
    void normal_aCasaAtacadaPorDuasPecasEntraUmaVez() {
        Tabuleiro t = new Tabuleiro();
        t.colocar(new Cavalo(Cor.BRANCAS, "a1"));      // b3 e c2
        t.colocar(new Cavalo(Cor.BRANCAS, "a5"));      // b3, b7, c4 e c6

        assertEquals(casas("b3", "c2", "b7", "c4", "c6"), t.casasAtacadas(Cor.BRANCAS));
    }

    @Test
    void limite_naAberturaCadaCorAtacaVinteEDuasCasas() {
        Tabuleiro t = Tabuleiro.posicaoInicial();

        assertEquals(22, t.casasAtacadas(Cor.BRANCAS).size());
        assertEquals(22, t.casasAtacadas(Cor.PRETAS).size());
    }

    @Test
    void limite_oPeaoAtacaNaDiagonalENaoNaFrente() {
        Tabuleiro t = new Tabuleiro();
        t.colocar(new Peao(Cor.PRETAS, "e7"));

        assertEquals(casas("d6", "f6"), t.casasAtacadas(Cor.PRETAS));
    }

    @Test
    void limite_oCaminhoAcabaNaPrimeiraPecaEElaFicaProtegida() {
        Tabuleiro t = new Tabuleiro();
        t.colocar(new Torre(Cor.BRANCAS, "a1"));
        t.colocar(new Peao(Cor.BRANCAS, "a3"));

        Set<Posicao> atacadas = t.casasAtacadas(Cor.BRANCAS);

        assertTrue(atacadas.contains(Posicao.de("a2")));
        assertTrue(atacadas.contains(Posicao.de("a3")), "a torre protege o peão");
        assertFalse(atacadas.contains(Posicao.de("a4")), "o peão está na frente");
    }

    @Test
    void limite_mexerNoConjuntoNaoMexeNoTabuleiro() {
        Tabuleiro t = Fen.tabuleiro("4r1k1/8/8/8/8/8/8/4K3 w - -");

        t.casasAtacadas(Cor.PRETAS).clear();

        assertTrue(t.estaEmXeque(Cor.BRANCAS));
    }
}
