package aula11;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 11: Torre, Bispo e Cavalo são peças, e cada uma sabe como anda num tabuleiro vazio. */
class PecasTest {

    /** As casas que a peça alcança, num tabuleiro vazio. */
    static Set<String> alcance(Peca peca) {
        Set<String> casas = new HashSet<>();
        for (int l = 0; l < Tabuleiro.TAMANHO; l++) {
            for (int c = 0; c < Tabuleiro.TAMANHO; c++) {
                Posicao destino = new Posicao(l, c);
                boolean alcanca = switch (peca) {
                    case Torre torre -> torre.alcanca(destino);
                    case Bispo bispo -> bispo.alcanca(destino);
                    case Cavalo cavalo -> cavalo.alcanca(destino);
                    default -> throw new IllegalArgumentException("peça sem classe: " + peca);
                };
                if (alcanca) casas.add(destino.toString());
            }
        }
        return casas;
    }

    @Test
    void normal_cadaPecaNoCentro() {
        assertEquals(14, alcance(new Torre(Cor.BRANCAS, "d4")).size(), "torre em d4");
        assertEquals(13, alcance(new Bispo(Cor.BRANCAS, "d4")).size(), "bispo em d4");
        assertEquals(8, alcance(new Cavalo(Cor.BRANCAS, "d4")).size(), "cavalo em d4");
    }

    @Test
    void normal_asSubclassesSabemOQueAPecaSabe() {
        Cavalo cavalo = new Cavalo(Cor.BRANCAS, "b1");
        assertEquals(TipoPeca.CAVALO, cavalo.getTipo());
        assertEquals(Cor.BRANCAS, cavalo.getCor());
        assertEquals(Posicao.de("b1"), cavalo.getPosicao());
        assertEquals('C', cavalo.simbolo());
        assertEquals('t', new Torre(Cor.PRETAS, "h8").simbolo());
        assertTrue(cavalo.estaEmJogo());
        assertEquals("Cavalo das brancas em b1", cavalo.toString());
        assertEquals("Bispo das pretas em c8", new Bispo(Cor.PRETAS, "c8").toString());
    }

    @Test
    void limite_cantos() {
        assertEquals(Set.of("b3", "c2"), alcance(new Cavalo(Cor.BRANCAS, "a1")), "cavalo em a1");
        Set<String> torre = alcance(new Torre(Cor.PRETAS, "h8"));
        assertEquals(14, torre.size(), "torre em h8");
        assertTrue(torre.contains("a8") && torre.contains("h1"), "a torre vai até a ponta");
        assertEquals(7, alcance(new Bispo(Cor.BRANCAS, "a1")).size(), "bispo em a1: só a grande diagonal");
    }

    @Test
    void limite_aPropriaCasaNaoConta() {
        Posicao d4 = Posicao.de("d4");
        assertFalse(new Torre(Cor.BRANCAS, d4).alcanca(d4));
        assertFalse(new Bispo(Cor.BRANCAS, d4).alcanca(d4));
        assertFalse(new Cavalo(Cor.BRANCAS, d4).alcanca(d4));
    }

    @Test
    void invalido_cadaPecaRecusaOQueNaoFaz() {
        assertFalse(new Torre(Cor.BRANCAS, "d4").alcanca(Posicao.de("e5")), "torre na diagonal");
        assertFalse(new Bispo(Cor.BRANCAS, "d4").alcanca(Posicao.de("d6")), "bispo em linha reta");
        assertFalse(new Bispo(Cor.BRANCAS, "d4").alcanca(Posicao.de("e6")), "bispo em L");
        assertFalse(new Cavalo(Cor.BRANCAS, "d4").alcanca(Posicao.de("d7")), "cavalo três casas em linha reta");
        assertFalse(new Cavalo(Cor.BRANCAS, "d4").alcanca(Posicao.de("f6")), "cavalo na diagonal");
        assertFalse(new Cavalo(Cor.BRANCAS, "b1").alcanca(Posicao.de("h8")), "o lance da Carla");
    }

    @Test
    void invalido_aSubclasseNaoEscapaDaInvarianteDaPeca() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Torre(null, "a1"));
        assertEquals("a peça precisa de uma cor", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> new Cavalo(Cor.BRANCAS, "i9"));
        assertThrows(IllegalArgumentException.class, () -> new Bispo(Cor.PRETAS, (Posicao) null));
    }
}
