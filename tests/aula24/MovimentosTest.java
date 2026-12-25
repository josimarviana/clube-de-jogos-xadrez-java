package aula24;

import contrato.Motor;
import org.junit.jupiter.api.Test;

import static apoio.Xadrez.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * O motor pelo contrato: os lances de cada peça num tabuleiro quase vazio (os dois reis ficam onde não atrapalham).
 * Veio da aula 11 (ciclo 44) e da aula 12 (ciclo 49): passa pelo motor do aluno (lancesLegais) e pelo FEN.
 */
class MovimentosTest {

    @Test
    void normal_cadaPecaNoCentro() {
        assertEquals(14, destinos(fen("7k/8/8/8/3R4/8/8/K7 w - -"), "d4").size(), "torre em d4");
        assertEquals(13, destinos(fen("k7/8/8/8/3B4/8/7K/8 w - -"), "d4").size(), "bispo em d4");
        assertEquals(8, destinos(fen("7k/8/8/8/3N4/8/8/K7 w - -"), "d4").size(), "cavalo em d4");
    }

    @Test
    void limite_cantos() {
        Motor m = fen("k7/8/8/8/8/8/8/N6K w - -");
        assertEquals(java.util.Set.of("b3", "c2"), destinos(m, "a1"), "cavalo em a1");
        assertEquals(java.util.Set.of("b1", "b2", "a2"), destinos(fen("7k/8/8/8/8/8/8/K7 w - -"), "a1"), "rei em a1");
    }

    @Test
    void invalido_nenhumLanceSaiDoTabuleiro() {
        // o cavalo em h8 só tem duas casas: as outras seis estariam fora do tabuleiro
        assertEquals(java.util.Set.of("f7", "g6"), destinos(fen("7N/8/8/8/8/8/8/k6K w - -"), "h8"));
    }
}
