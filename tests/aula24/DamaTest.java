package aula24;

import org.junit.jupiter.api.Test;

import static apoio.Xadrez.*;
import static org.junit.jupiter.api.Assertions.*;

/** O motor pelo contrato: a dama pelo motor do aluno, com o FEN. As classes dela são da aula 15. */
class DamaTest {

    @Test
    void normal_damaNoCentroTem27Casas() {
        assertEquals(27, destinos(fen("8/7k/8/8/3Q4/8/8/7K w - -"), "d4").size());
    }

    @Test
    void limite_damaNoCantoTem21Casas() {
        assertEquals(21, destinos(fen("8/7K/8/5k2/8/8/8/Q7 w - -"), "a1").size());
    }

    @Test
    void invalido_bloqueios() {
        // peças brancas em d6 e f4 bloqueiam; a dama toma o peão preto em b2 e para ali
        assertEquals(java.util.Set.of("a4", "b4", "c4", "e4", "d5", "d3", "d2", "d1",
                        "c5", "b6", "a7", "e5", "f6", "g7", "h8", "c3", "b2", "e3", "f2", "g1"),
                destinos(fen("8/8/3P3k/8/3Q1N2/8/1p6/7K w - -"), "d4"));
    }
}
