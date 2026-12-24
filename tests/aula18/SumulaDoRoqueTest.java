package aula18;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 18: o roque na partida, com a vez, a súmula e a partida de Morphy da aula 10. */
class SumulaDoRoqueTest {

    private Partida p;

    @BeforeEach
    void partidaNova() {
        p = new Partida(new Socio("Carla"), new Socio("Davi"));
    }

    private void jogar(String lances) {
        for (String lance : lances.split(" ")) p.jogar(lance);
    }

    @Test
    void normal_aPartidaDeMorphyVaiAteOFim() {
        jogar("e2e4 e7e5 g1f3 d7d6 d2d4 c8g4 d4e5 g4f3 d1f3 d6e5 f1c4 g8f6 f3b3 d8e7 "
                + "b1c3 c7c6 c1g5 b7b5 c3b5 c6b5 c4b5 b8d7 e1c1 a8d8 d1d7 d8d7 h1d1 e7e6 "
                + "b5d7 f6d7 b3b8 d7b8 d1d8");

        assertEquals(33, p.numeroDeLances());
        assertTrue(p.notacao().contains("12. O-O-O Td8 13. Txd7"), p.notacao());
        assertTrue(p.notacao().endsWith("17. Td8"), p.notacao());
    }

    @Test
    void normal_oRoquePequenoDosDoisLados() {
        jogar("e2e4 e7e5 g1f3 g8f6 f1c4 f8c5 e1g1 e8g8");

        assertEquals("1. e4 e5 2. Cf3 Cf6 3. Bc4 Bc5 4. O-O O-O", p.notacao());
        assertEquals(Cor.BRANCAS, p.getVez());
    }

    @Test
    void limite_oRoqueEUmLanceSo() {
        jogar("g1f3 g8f6 g2g3 g7g6 f1g2 f8g7 e1g1");

        assertEquals(7, p.numeroDeLances());
        assertEquals(Lance.de("e1g1"), p.ultimoLance());
        assertEquals(List.of(), p.capturadas());
    }

    @Test
    void limite_aCopiaTambemRoca() {
        jogar("g1f3 g8f6 g2g3 g7g6 f1g2 f8g7");

        assertTrue(p.copiar().ehLegal(Lance.de("e1g1")));
        p.copiar().jogar("e1g1");
        assertEquals("Rei das brancas em e1", p.pecaEm("e1").toString());
    }

    @Test
    void invalido_naAberturaNinguemRoca() {
        assertFalse(p.ehLegal(Lance.de("e1g1")));
        assertFalse(p.ehLegal(Lance.de("e1c1")));
    }
}
