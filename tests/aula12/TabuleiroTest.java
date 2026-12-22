package aula12;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 12: o Tabuleiro pergunta a qualquer peça, confere o caminho e lista os movimentos válidos. */
class TabuleiroTest {

    static List<String> destinos(Tabuleiro t, String casa) {
        return t.movimentosValidos(casa).stream().map(Posicao::toString).toList();
    }

    @Test
    void normal_aberturaTem20Lances() {
        Tabuleiro t = Tabuleiro.posicaoInicial();
        int total = 0;
        for (int l = 0; l < Tabuleiro.TAMANHO; l++) {
            for (int c = 0; c < Tabuleiro.TAMANHO; c++) {
                Peca peca = t.pecaEm(new Posicao(l, c));
                if (peca != null && peca.ehDaCor(Cor.BRANCAS)) {
                    total += t.movimentosValidos(peca.getPosicao()).size();
                }
            }
        }
        assertEquals(20, total);
        assertEquals(List.of("e4", "e3"), destinos(t, "e2"));
        assertEquals(List.of("f3", "h3"), destinos(t, "g1"));
    }

    @Test
    void normal_aFabricaCriaAsSeisClasses() {
        Tabuleiro t = Tabuleiro.posicaoInicial();
        assertInstanceOf(Rei.class, t.pecaEm("e1"));
        assertInstanceOf(Dama.class, t.pecaEm("d8"));
        assertInstanceOf(Torre.class, t.pecaEm("h1"));
        assertInstanceOf(Bispo.class, t.pecaEm("c8"));
        assertInstanceOf(Cavalo.class, t.pecaEm("g1"));
        assertInstanceOf(Peao.class, t.pecaEm("a7"));
    }

    @Test
    void limite_pecasBloqueadas() {
        Tabuleiro t = Tabuleiro.posicaoInicial();
        assertTrue(destinos(t, "a1").isEmpty(), "a torre de a1 começa presa");
        assertTrue(destinos(t, "c1").isEmpty(), "o bispo de c1 começa preso");
        assertTrue(destinos(t, "d1").isEmpty(), "a dama também");
        assertTrue(destinos(t, "e4").isEmpty(), "casa vazia não tem movimentos");
        assertFalse(t.mover("a1a3"), "a torre não pula o peão de a2");
        assertTrue(t.mover("a2a4"));
        assertTrue(t.mover("a1a3"), "com a coluna livre, a torre sobe");
    }

    @Test
    void limite_oPeaoBloqueadoNaoAnda() {
        Tabuleiro t = new Tabuleiro();
        t.colocar(new Peao(Cor.BRANCAS, "e3"));
        t.colocar(new Peao(Cor.PRETAS, "e4"));
        assertTrue(destinos(t, "e3").isEmpty(), "a peça da frente tranca o peão");
        Tabuleiro saida = new Tabuleiro();
        saida.colocar(new Peao(Cor.BRANCAS, "e2"));
        saida.colocar(new Cavalo(Cor.PRETAS, "e3"));
        assertFalse(saida.mover("e2e4"), "o peão não pula a peça da frente");
    }

    @Test
    void invalido_oPeaoDaCarla() {
        Tabuleiro t = Tabuleiro.posicaoInicial();
        assertFalse(t.mover("e2e5"), "três casas");
        assertFalse(t.mover("e2d3"), "na diagonal, sem nada para capturar");
        assertTrue(t.mover("e2e4"));
        assertTrue(t.mover("d7d5"));
        assertTrue(t.mover("e4d5"), "na diagonal, capturando");
        assertFalse(t.pecaEm("d5").ehDaCor(Cor.PRETAS));
    }

    @Test
    void invalido_naoCapturaAPropriaCorNemPulaPecas() {
        Tabuleiro t = new Tabuleiro();
        t.colocar(new Rei(Cor.BRANCAS, "h1"));
        t.colocar(new Rei(Cor.PRETAS, "a8"));
        t.colocar(new Torre(Cor.BRANCAS, "d4"));
        t.colocar(new Peao(Cor.BRANCAS, "d6"));
        t.colocar(new Peao(Cor.PRETAS, "g4"));
        assertEquals(List.of("d5", "a4", "b4", "c4", "e4", "f4", "g4", "d3", "d2", "d1"), destinos(t, "d4"));
        assertFalse(t.mover("d4h4"), "a torre não pula o peão de g4");
    }
}
