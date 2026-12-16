package aula01;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Random;
import org.junit.jupiter.api.Test;

class TabuleiroTextoTest {

    // normal
    @Test
    void posicaoInicialDesenhada() {
        String esperado = """
                8  t c b d r b c t
                7  p p p p p p p p
                6  . . . . . . . .
                5  . . . . . . . .
                4  . . . . . . . .
                3  . . . . . . . .
                2  P P P P P P P P
                1  T C B D R B C T
                   a b c d e f g h
                """;
        assertEquals(esperado, TabuleiroTexto.desenhar(TabuleiroTexto.posicaoInicial()));
    }

    @Test
    void cadaDamaComecaNaSuaCor() {
        char[][] tab = TabuleiroTexto.posicaoInicial();
        assertEquals('D', tab[7][3]);                  // dama branca em d1
        assertEquals('d', tab[0][3]);                  // dama preta em d8
        assertEquals("d1", TabuleiroTexto.casa(7, 3));
    }

    @Test
    void mesmaSementeMesmoSorteio() {
        String primeiro = TabuleiroTexto.quemJogaDeBrancas("Carla", "Bruno", new Random(2026));
        String segundo = TabuleiroTexto.quemJogaDeBrancas("Carla", "Bruno", new Random(2026));
        assertEquals(primeiro, segundo);
    }

    // limite
    @Test
    void cantosA8eH1() {
        char[][] tab = TabuleiroTexto.posicaoInicial();
        assertEquals("a8", TabuleiroTexto.casa(0, 0));
        assertEquals("h1", TabuleiroTexto.casa(7, 7));
        assertEquals('t', tab[0][0]);                  // torre preta em a8
        assertEquals('T', tab[7][7]);                  // torre branca em h1
    }

    @Test
    void oSorteioDaAsDuasRespostas() {
        Random sorteio = new Random(2026);
        boolean saiuA = false, saiuB = false;
        for (int partida = 0; partida < 50; partida++) {
            String s = TabuleiroTexto.quemJogaDeBrancas("Carla", "Bruno", sorteio);
            if (s.equals("Carla")) saiuA = true;
            if (s.equals("Bruno")) saiuB = true;
        }
        assertTrue(saiuA && saiuB, "um sorteio que só dá um nome não é sorteio");
    }

    // inválido
    @Test
    void casaForaDoTabuleiroNaoTemNome() {
        assertEquals("", TabuleiroTexto.casa(8, 0));
        assertEquals("", TabuleiroTexto.casa(0, -1));
        assertEquals("", TabuleiroTexto.casa(-1, 8));
    }
}
