package aula26;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static aula26.PromocaoTest.nova;
import static org.junit.jupiter.api.Assertions.*;

/** A única captura em que a peça que sai não está no destino. */
class EnPassantTest {
    /** Peão branco em e5; as pretas vão andar duas casas com o da coluna d. */
    private static final String ANTES = "4k3/3p4/8/4P3/8/8/8/4K3 b - -";

    private static Partida depoisDeD5() {
        Partida partida = nova(ANTES);
        partida.jogar("d7d5");
        return partida;
    }

    @Test
    void oAvancoDuploDeixaACasaDePassagem() {
        assertEquals("4k3/8/8/3pP3/8/8/8/4K3 w - d6", depoisDeD5().paraFen());
        Partida umaCasa = nova(ANTES);
        umaCasa.jogar("d7d6");
        assertEquals("4k3/8/3p4/4P3/8/8/8/4K3 w - -", umaCasa.paraFen());
    }

    @Test
    void saiOPeaoDoLado() {
        Partida partida = depoisDeD5();
        partida.jogar("e5d6");
        assertEquals("4k3/8/3P4/8/8/8/8/4K3 b - -", partida.paraFen());
        assertEquals(1, partida.capturadas().size());
        assertFalse(partida.capturadas().getFirst().estaEmJogo());
    }

    @Test
    void valeUmLanceSo() {
        Partida partida = depoisDeD5();
        partida.jogar("e1e2");
        partida.jogar("e8e7");
        assertFalse(partida.ehLegal(Lance.de("e5d6")));
    }

    @Test
    void soOPeaoTomaDePassagem() {
        Partida partida = nova("4k3/3p4/8/2P1B3/8/8/8/4K3 b - -");
        partida.jogar("d7d5");
        partida.jogar("e5d6");                       // o bispo só passa por d6
        assertTrue(partida.capturadas().isEmpty());
        assertTrue(partida.pecaEm("d5").isPresent());
    }

    @Test
    void osDoisPeoesSaemEATorreDaXeque() {
        Partida partida = nova("4k3/8/8/K2pP2r/8/8/8/8 w - d6");
        assertFalse(partida.ehLegal(Lance.de("e5d6")), "o rei em a5 ficaria na mira da torre em h5");
        assertTrue(partida.ehLegal(Lance.de("e5e6")));
    }

    @Test
    void tomarDePassagemPodeSalvarORei() {
        Partida partida = nova("7k/8/8/3pP3/4K3/8/8/8 w - d6");
        assertTrue(partida.estaEmXeque(), "o peão que pulou deu xeque");
        assertTrue(partida.ehLegal(Lance.de("e5d6")), "tirar esse peão tira o xeque");
    }

    @Test
    void desfazerDevolveOPeaoEAChance() {
        Partida partida = depoisDeD5();
        String antes = partida.paraFen();
        partida.jogar("e5d6");
        partida.desfazer();
        assertEquals(antes, partida.paraFen());
        assertTrue(partida.ehLegal(Lance.de("e5d6")));
        assertTrue(partida.capturadas().isEmpty());
    }

    @Test
    void oGulosoEnxergaACaptura() {
        Partida partida = depoisDeD5();
        assertEquals(1, partida.valorDaCaptura(Lance.de("e5d6")));
        assertEquals(Lance.de("e5d6"), new JogadorGuloso().escolherLance(partida.copiar()));
    }

    @Test
    void aCopiaLevaAPassagem() {
        Tabuleiro tabuleiro = Fen.tabuleiro("4k3/8/8/3pP3/8/8/8/4K3 w - d6");
        assertEquals(Optional.of(Posicao.de("d6")), tabuleiro.copiar().passagem());
    }

    @Test
    void oFenConfereACasa() {
        for (String casa : new String[] {"d3", "e6", "d5", "z9"}) {
            assertThrows(IllegalArgumentException.class,
                    () -> nova("4k3/8/8/3pP3/8/8/8/4K3 w - " + casa), casa);
        }
        assertThrows(IllegalArgumentException.class,
                () -> nova("4k3/8/8/3PP3/8/8/8/4K3 w - d6"), "o peão pulado é do adversário");
    }
}
