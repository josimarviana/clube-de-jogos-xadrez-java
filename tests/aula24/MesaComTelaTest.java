package aula24;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 24: a Mesa recebe os jogadores, a partida e a tela, e não sabe quem são. */
class MesaComTelaTest {

    private static final Jogador PRIMEIRO = partida -> partida.lancesValidos().getFirst();

    private static Partida nova() {
        return new Partida(new Socio("Davi"), new Socio("Computador"));
    }

    private static Partida de(String fen) {
        return new Partida(new Socio("Davi"), new Socio("Computador"),
                Fen.tabuleiro(fen), Fen.vez(fen), Regulamento.TORNEIO);
    }

    private static String noCelular(Partida p) {
        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        new TelaDoCelular(new PrintStream(saida)).mostrar(p);
        return saida.toString().strip();
    }

    @Test
    void normal_aTelaVeOComecoECadaLance() {
        List<Integer> vistos = new ArrayList<>();
        Mesa mesa = new Mesa(PRIMEIRO, PRIMEIRO, nova(), p -> vistos.add(p.numeroDeLances()));
        mesa.jogar(3);
        assertEquals(List.of(0, 1, 2, 3), vistos);
    }

    @Test
    void limite_aTelaRecebeUmaCopia() {
        Mesa mesa = new Mesa(PRIMEIRO, PRIMEIRO, nova(), p -> p.jogar(p.lancesValidos().getLast()));
        mesa.jogar(2);
        assertEquals("1. a3 a5", mesa.partida().notacao());
    }

    @Test
    void normal_continuaAPartidaDadaComAsRegrasDela() {
        Partida p = de("4k3/8/8/8/8/8/4r3/4K3 w - -");
        Mesa mesa = new Mesa(partida -> Lance.de("e1e2"), PRIMEIRO, p, agora -> { });
        assertEquals(1, mesa.jogar(10), "a captura deixa só os reis: empate de torneio");
        assertEquals(0, p.numeroDeLances(), "quem deu a partida continua com a sua");
    }

    @Test
    void normal_semTelaContinuaComoAntes() {
        Mesa mesa = new Mesa(new JogadorGuloso(), new JogadorQuePensa(1));
        assertEquals(2, mesa.jogar(2));
        assertEquals("1. a3 a5", mesa.partida().notacao());
    }

    @Test
    void normal_oTextoDoCelular() {
        Partida p = nova();
        assertEquals("começo | +0 | vez das brancas", noCelular(p));
        for (String lance : "e2e4 d7d5 e4d5".split(" ")) p.jogar(lance);
        assertEquals("2. exd5 | +1 | vez das pretas", noCelular(p));
        p.jogar("d8d5");
        assertEquals("2... Dxd5 | +0 | vez das brancas", noCelular(p));
    }

    @Test
    void limite_oCelularMostraOFim() {
        Partida mate = de("6k1/5ppp/8/8/8/8/8/R5K1 w - -");
        mate.jogar("a1a8");
        assertEquals("1. Ta8 | +2 | xeque-mate", noCelular(mate));
        Partida empate = de("4k3/8/8/8/8/8/4r3/4K3 w - -");
        empate.jogar("e1e2");
        assertEquals("1. Rxe2 | +0 | empate", noCelular(empate));
    }

    @Test
    void invalido_faltaAlguem() {
        assertThrows(IllegalArgumentException.class, () -> new Mesa(null, PRIMEIRO));
        assertThrows(IllegalArgumentException.class, () -> new Mesa(PRIMEIRO, PRIMEIRO, null, p -> { }));
        assertThrows(IllegalArgumentException.class, () -> new Mesa(PRIMEIRO, PRIMEIRO, nova(), null));
        assertThrows(IllegalArgumentException.class, () -> new TelaDoCelular(null));
    }
}
