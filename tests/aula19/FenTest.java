package aula19;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 19: a posição como texto, para ler e para escrever. */
class FenTest {

    static final String ABERTURA = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq -";

    @Test
    void normal_aAberturaEmTextoEADaAula8() {
        Tabuleiro t = Fen.tabuleiro(ABERTURA);

        assertEquals(Tabuleiro.posicaoInicial().toString(), t.toString());
        assertEquals(Cor.BRANCAS, Fen.vez(ABERTURA));
    }

    @Test
    void normal_asLetrasSaoAsDoIngles() {
        Tabuleiro t = Fen.tabuleiro("6k1/5ppp/8/8/8/8/8/R5K1 b - -");

        assertEquals("Torre das brancas em a1", t.pecaEm("a1").toString());
        assertEquals("Rei das pretas em g8", t.pecaEm("g8").toString());
        assertEquals(Cor.PRETAS, Fen.vez("6k1/5ppp/8/8/8/8/8/R5K1 b - -"));
    }

    @ParameterizedTest
    @ValueSource(strings = {ABERTURA, "6k1/5ppp/8/8/8/8/8/R5K1 w - -",
            "r3k2r/8/8/8/8/8/8/R3K2R b Kq -", "1n1Rkb1r/p4ppp/4q3/4p1B1/4P3/8/PPP2PPP/2K5 b k -"})
    void normal_lerEEscreverDevolveOMesmoTexto(String fen) {
        assertEquals(fen, Fen.escrever(Fen.tabuleiro(fen), Fen.vez(fen)));
    }

    @Test
    void limite_osContadoresDoFimSaoAceitosEIgnorados() {
        assertEquals(Fen.tabuleiro(ABERTURA).toString(),
                Fen.tabuleiro(ABERTURA + " 0 1").toString());
    }

    @Test
    void limite_soRocaQuemOTextoDeixa() {
        Tabuleiro t = Fen.tabuleiro("r3k2r/8/8/8/8/8/8/R3K2R w Kq -");

        assertEquals(List.of(Posicao.de("h1")), t.torresSemMover(Cor.BRANCAS));
        assertEquals(List.of(Posicao.de("a8")), t.torresSemMover(Cor.PRETAS));
        assertTrue(t.movimentosValidos("e1").contains(Posicao.de("g1")));
        assertFalse(t.movimentosValidos("e1").contains(Posicao.de("c1")));
    }

    @ParameterizedTest(name = "{1}")
    @CsvSource(delimiter = ';', value = {
        "4k3/9/8/8/8/8/8/4K3 w - -;       peça desconhecida no FEN: 9",
        "4k3/ppppppppp/8/8/8/8/8/4K3 w - -; a fileira 7 tem 9 casas: ppppppppp",
        "4k3/7/8/8/8/8/8/4K3 w - -;       a fileira 7 tem 7 casas: 7",
        "4k3/8/8/8/8/8/4K3 w - -;         são 8 fileiras, vieram 7",
        "4k3/8/8/8/8/8/8/T3K3 w - -;      peça desconhecida no FEN: T",
        "4k3/8/8/8/8/8/8/8 w - -;         as brancas têm 0 reis",
        "4k3/8/8/8/8/8/8/4K3 w K -;       roque sem torre das brancas em h1",
        "4k3/8/8/3pP3/8/8/8/4K3 w - d6;   o en passant ainda não está nas classes: d6"})
    void invalido_oTextoErradoDizOnde(String fen, String mensagem) {
        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> Fen.tabuleiro(fen));

        assertEquals(mensagem, e.getMessage());
    }

    @Test
    void invalido_aVezEBrancasOuPretas() {
        assertThrows(IllegalArgumentException.class, () -> Fen.vez("4k3/8/8/8/8/8/8/4K3 x - -"));
        assertThrows(IllegalArgumentException.class, () -> Fen.vez("4k3/8/8/8/8/8/8/4K3"));
        assertThrows(IllegalArgumentException.class, () -> Fen.vez(null));
    }
}
