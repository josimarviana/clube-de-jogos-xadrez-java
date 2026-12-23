package aula13;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 13: sem new Peca, quem monta uma posição pede a peça à fábrica Peca.nova. */
class FabricaTest {

    /** "Td4" vira uma torre branca em d4; "re8", um rei preto em e8. O peão não tem letra aqui. */
    static Peca daFicha(String ficha) {
        Cor cor = Character.isUpperCase(ficha.charAt(0)) ? Cor.BRANCAS : Cor.PRETAS;
        TipoPeca tipo = TipoPeca.daLetra(ficha.substring(0, 1).toUpperCase());
        return Peca.nova(tipo, cor, ficha.substring(1));
    }

    @Test
    void normal_aFabricaCriaASeisClasses() {
        List<Class<?>> esperadas =
                List.of(Rei.class, Dama.class, Torre.class, Bispo.class, Cavalo.class, Peao.class);
        TipoPeca[] tipos = TipoPeca.values();
        for (int i = 0; i < tipos.length; i++) {
            Peca peca = Peca.nova(tipos[i], Cor.BRANCAS, "d4");
            assertEquals(esperadas.get(i), peca.getClass(), tipos[i].toString());
            assertEquals(tipos[i], peca.getTipo());
        }
    }

    @Test
    void normal_oFinalDaElisaAnda() {
        Tabuleiro t = new Tabuleiro();
        for (String ficha : List.of("Re1", "Td4", "re8")) {
            t.colocar(daFicha(ficha));
        }
        Peca torre = t.pecaEm("d4");
        assertInstanceOf(Torre.class, torre);
        assertEquals("Torre das brancas em d4", torre.toString());
        assertEquals(14, torre.casasAlcancadas().size());
        assertTrue(t.mover("d4d8"), "a torre da Elisa sobe a coluna");
        assertTrue(t.mover("e1f2"), "o rei também anda");
    }

    @Test
    void limite_aFabricaNoCantoEComAsPretas() {
        Peca peao = Peca.nova(TipoPeca.PEAO, Cor.PRETAS, "a7");
        assertEquals(List.of("a6", "a5"),
                peao.casasAlcancadas().stream().map(Posicao::toString).toList(), "o peão preto desce");
        Peca torre = Peca.nova(TipoPeca.TORRE, Cor.PRETAS, new Posicao(0, 0));
        assertEquals("Torre das pretas em a8", torre.toString());
        assertEquals('t', torre.simbolo());
        assertEquals(14, torre.casasAlcancadas().size());
    }

    @Test
    void limite_aPosicaoInicialSaiDaFabrica() {
        Tabuleiro t = Tabuleiro.posicaoInicial();
        assertInstanceOf(Dama.class, t.pecaEm("d1"));
        assertInstanceOf(Cavalo.class, t.pecaEm("g8"));
        assertInstanceOf(Peao.class, t.pecaEm("h2"));
        assertEquals(16, t.contarPecas(Cor.BRANCAS));
    }

    @Test
    void invalido_semTipoSemCorOuForaDoTabuleiro() {
        IllegalArgumentException semTipo = assertThrows(IllegalArgumentException.class,
                () -> Peca.nova(null, Cor.BRANCAS, "d4"));
        assertEquals("a peça precisa de um tipo", semTipo.getMessage());
        IllegalArgumentException semCor = assertThrows(IllegalArgumentException.class,
                () -> Peca.nova(TipoPeca.TORRE, null, "d4"));
        assertEquals("a peça precisa de uma cor", semCor.getMessage());
        assertThrows(IllegalArgumentException.class, () -> Peca.nova(TipoPeca.TORRE, Cor.BRANCAS, "i9"));
        assertThrows(IllegalArgumentException.class, () -> daFicha("Xd4"), "não existe a peça X");
    }
}
