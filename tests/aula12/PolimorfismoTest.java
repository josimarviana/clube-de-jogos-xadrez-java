package aula12;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 12: uma variável Peca, seis comportamentos. Cada peça responde ao alcanca do seu jeito. */
class PolimorfismoTest {

    /** As casas em texto, na ordem do casasAlcancadas (da fileira 8 para a 1). */
    static List<String> nomes(List<Posicao> casas) {
        return casas.stream().map(Posicao::toString).toList();
    }

    @Test
    void normal_cadaPecaNoCentro() {
        // a variável é Peca; quem responde é a classe do objeto
        Peca[] pecas = {
            new Torre(Cor.BRANCAS, "d4"), new Bispo(Cor.BRANCAS, "d4"), new Cavalo(Cor.BRANCAS, "d4"),
            new Rei(Cor.BRANCAS, "d4"), new Dama(Cor.BRANCAS, "d4"), new Peao(Cor.BRANCAS, "d4")
        };
        int[] esperado = {14, 13, 8, 8, 27, 1};
        for (int i = 0; i < pecas.length; i++) {
            assertEquals(esperado[i], pecas[i].casasAlcancadas().size(), pecas[i].toString());
        }
    }

    @Test
    void normal_oPeaoAndaParaAFrenteDoSeuLado() {
        assertEquals(List.of("e4", "e3"), nomes(new Peao(Cor.BRANCAS, "e2").casasAlcancadas()));
        assertEquals(List.of("e6", "e5"), nomes(new Peao(Cor.PRETAS, "e7").casasAlcancadas()));
        assertEquals(List.of("e4"), nomes(new Peao(Cor.BRANCAS, "e3").casasAlcancadas()), "fora da saída, uma casa");
    }

    @Test
    void limite_cantos() {
        assertEquals(List.of("b3", "c2"), nomes(new Cavalo(Cor.BRANCAS, "a1").casasAlcancadas()));
        assertEquals(List.of("a2", "b2", "b1"), nomes(new Rei(Cor.BRANCAS, "a1").casasAlcancadas()));
        assertEquals(21, new Dama(Cor.PRETAS, "h8").casasAlcancadas().size(), "dama no canto");
        assertTrue(new Peao(Cor.BRANCAS, "e8").casasAlcancadas().isEmpty(), "peão branco na última fileira");
    }

    @Test
    void limite_oPeaoCapturaNaDiagonal() {
        Peao peao = new Peao(Cor.BRANCAS, "e4");
        assertTrue(peao.capturaEm(Posicao.de("d5")));
        assertTrue(peao.capturaEm(Posicao.de("f5")));
        assertFalse(peao.capturaEm(Posicao.de("e5")), "não captura à frente");
        assertFalse(peao.capturaEm(Posicao.de("d3")), "nem para trás");
        Cavalo cavalo = new Cavalo(Cor.BRANCAS, "e4");
        assertTrue(cavalo.capturaEm(Posicao.de("f6")), "o cavalo captura onde anda (o capturaEm herdado)");
    }

    @Test
    void invalido_aPecaGenericaNaoAnda() {
        Peca generica = new Peca(TipoPeca.TORRE, Cor.BRANCAS, "d4");
        assertTrue(generica.casasAlcancadas().isEmpty(), "a Peca sem subclasse não sabe andar");
        assertFalse(generica.capturaEm(Posicao.de("d8")));
    }

    @Test
    void invalido_oPeaoNaoAndaParaTrasNemDeLado() {
        Peao peao = new Peao(Cor.PRETAS, "d5");
        assertFalse(peao.alcanca(Posicao.de("d6")), "o peão preto não sobe");
        assertFalse(peao.alcanca(Posicao.de("c5")), "nem anda de lado");
        assertFalse(peao.alcanca(Posicao.de("d3")), "duas casas, só da saída");
        assertTrue(peao.alcanca(Posicao.de("d4")));
    }
}
