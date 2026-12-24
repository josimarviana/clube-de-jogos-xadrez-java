package aula16;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 16: quem trata a exceção, quem a repassa e o finally. */
class MesaTest {

    /** Joga sempre o mesmo lance, valha ou não. */
    record Teimoso(String lance) implements Jogador {
        @Override
        public Lance escolherLance(Partida copia) {
            return lance == null ? null : Lance.de(lance);
        }
    }

    static Pessoa pessoa(String digita) {
        return new Pessoa(new Socio("Carla"), new Scanner(digita));
    }

    @Test
    void normal_aPessoaOuveOMotivoETentaDeNovo() {
        PrintStream tela = System.out;
        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        Lance lance;
        try {
            System.setOut(new PrintStream(saida, true, StandardCharsets.UTF_8));
            lance = pessoa("e2 f1c4 e2e4 d2d4").escolherLance(LanceRecusadoTest.nova());
        } finally {
            System.setOut(tela);
        }
        assertEquals(Lance.de("e2e4"), lance);
        assertEquals("Carla, lance malformado: e2\n"
                + "Carla, lance ilegal f1c4: há uma peça entre f1 e c4\n",
                saida.toString(StandardCharsets.UTF_8).replace("\r\n", "\n"));
    }

    @Test
    void normal_aPlacaApagaNoFim() {
        Mesa mesa = new Mesa(new JogadorGuloso(), new JogadorQueSorteia(7));
        assertFalse(mesa.estaEmAndamento());
        assertEquals(4, mesa.jogar(4));
        assertFalse(mesa.estaEmAndamento());
    }

    @Test
    void normal_aPlacaFicaAcesaDuranteAPartida() {
        Mesa[] mesa = new Mesa[1];
        boolean[] acesa = new boolean[1];
        Jogador curioso = copia -> {
            acesa[0] = mesa[0].estaEmAndamento();
            return copia.lancesValidos().getFirst();
        };
        mesa[0] = new Mesa(curioso, new JogadorQueSorteia(7));
        mesa[0].jogar(1);
        assertTrue(acesa[0]);
    }

    @Test
    void invalido_aMesaDizQuemErrouEPorQue() {
        Mesa mesa = new Mesa(new Teimoso("e2e5"), new JogadorGuloso());
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> mesa.jogar(10));
        assertEquals("Teimoso não jogou um lance válido", e.getMessage());
        assertInstanceOf(IllegalArgumentException.class, e.getCause());
        assertEquals("lance ilegal e2e5: Peão de e2 não chega a e5", e.getCause().getMessage());
        assertThrows(IllegalStateException.class,
                () -> new Mesa(new Teimoso(null), new JogadorGuloso()).jogar(1), "sem lance");
    }

    @Test
    void invalido_aPlacaApagaMesmoComErro() {
        Mesa mesa = new Mesa(new Teimoso("e2e4"), new JogadorGuloso());
        assertThrows(IllegalStateException.class, () -> mesa.jogar(10), "o segundo e2e4 não vale");
        assertEquals(2, mesa.partida().numeroDeLances());
        assertFalse(mesa.estaEmAndamento());
    }

    @Test
    void limite_aEntradaAcabou() {
        assertThrows(IllegalStateException.class,
                () -> pessoa("e2e5").escolherLance(LanceRecusadoTest.nova()));
    }
}
