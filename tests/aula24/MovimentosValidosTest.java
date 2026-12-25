package aula24;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static apoio.Xadrez.*;
import static org.junit.jupiter.api.Assertions.*;

/** O motor pelo contrato: os lances legais de cada peça pelo motor do aluno, com bloqueios e capturas (veio da aula 12 no ciclo 49: usa o FEN). */
class MovimentosValidosTest {

    @Test
    void normal_aberturaTem20Lances() {
        assertEquals(20, inicial().lancesLegais().size());
        assertEquals(Set.of("e3", "e4"), destinos(inicial(), "e2"));
        assertEquals(Set.of("f3", "h3"), destinos(inicial(), "g1"));
    }

    @Test
    void limite_pecasBloqueadas() {
        assertTrue(destinos(inicial(), "a1").isEmpty(), "a torre de a1 começa presa");
        assertTrue(destinos(inicial(), "c1").isEmpty(), "o bispo de c1 começa preso");
        // peão bloqueado por uma peça na frente não anda
        assertTrue(destinos(fen("k7/8/8/8/4p3/4P3/8/K7 w - -"), "e3").isEmpty());
    }

    @Test
    void invalido_naoCapturaAPropriaCor() {
        // a torre em d4 para antes do próprio peão em d6 e captura o peão preto em g4
        assertEquals(Set.of("a4", "b4", "c4", "e4", "f4", "g4", "d5", "d3", "d2", "d1"),
                destinos(fen("k7/8/3P4/8/3R2p1/8/8/7K w - -"), "d4"));
    }
}
