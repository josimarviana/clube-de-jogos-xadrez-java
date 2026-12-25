package aula24;

import contrato.Motor;
import org.junit.jupiter.api.Test;

import static apoio.Xadrez.*;
import static org.junit.jupiter.api.Assertions.*;

/** O motor pelo contrato: FEN, com as letras em inglês e só os quatro primeiros campos. */
class FenDoMotorTest {

    static final String INICIAL = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq -";

    @Test
    void normal_posicaoInicial() {
        assertEquals(INICIAL, inicial().paraFen());
        assertEquals(INICIAL, fen(INICIAL).paraFen());
        assertEquals(INICIAL, fen(INICIAL + " 0 1").paraFen(), "os contadores do fim são aceitos e ignorados");
    }

    @Test
    void limite_camposComTraco() {
        Motor m = fen("4k3/8/8/8/8/8/8/4K3 b - -");
        assertEquals("4k3/8/8/8/8/8/8/4K3 b - -", m.paraFen());
        assertEquals(contrato.Cor.PRETAS, m.getVez());
    }

    @Test
    void normal_enPassantDepoisDoAvancoDuplo() {
        Motor m = inicial();
        jogar(m, "e2e4");
        assertEquals("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3", m.paraFen());
    }

    @Test
    void invalido_fileiraCom9Colunas() {
        assertThrows(IllegalArgumentException.class, () -> fen("rnbqkbnr/ppppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq -"));
        assertThrows(IllegalArgumentException.class, () -> fen("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP w KQkq -"));
        assertThrows(IllegalArgumentException.class, () -> fen("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR x KQkq -"));
        assertThrows(IllegalArgumentException.class, () -> fen("8/8/8/8/8/8/8/8 w - -"), "sem reis");
    }
}
