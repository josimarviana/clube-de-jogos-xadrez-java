package aula26;

import org.junit.jupiter.api.Test;

import java.util.List;

import static aula26.PromocaoTest.nova;
import static org.junit.jupiter.api.Assertions.*;

/** A notação das planilhas de torneio: escrever e ler. */
class AlgebricaTest {

    private static String escrever(String fen, String lance) {
        return Algebrica.escrever(nova(fen), Lance.de(lance));
    }

    @Test
    void semDuvidaNadaAMais() {
        assertEquals("Cf3", Algebrica.escrever(new Partida(new Socio("Ana"), new Socio("Davi")),
                Lance.de("g1f3")));
    }

    @Test
    void aColunaDesfazADuvida() {
        assertEquals("Cbd2", escrever("4k3/8/8/8/8/5N2/8/1N2K3 w - -", "b1d2"));
        assertEquals("Cfd2", escrever("4k3/8/8/8/8/5N2/8/1N2K3 w - -", "f3d2"));
    }

    @Test
    void naMesmaColunaVaiAFileira() {
        assertEquals("T1a3", escrever("7k/8/8/R7/8/8/8/R3K3 w - -", "a1a3"));
    }

    @Test
    void comTresDamasVaiACasaInteira() {
        assertEquals("Dh4e1", escrever("1k6/8/8/8/4Q2Q/8/8/K6Q w - -", "h4e1"));
    }

    @Test
    void aPecaCravadaNaoCausaDuvida() {
        assertEquals("Cd2", escrever("4r2k/8/8/8/8/1N6/4N3/4K3 w - -", "b3d2"));
        assertEquals("Cd4", escrever("4r2k/8/8/8/8/1N6/4N3/4K3 w - -", "b3d4"));
    }

    @Test
    void peoesCapturasEPromocao() {
        assertEquals("exd6", escrever("4k3/8/8/3pP3/8/8/8/4K3 w - d6", "e5d6"));
        assertEquals("axb8=C", escrever("1r5k/P7/8/8/8/8/8/K7 w - -", "a7b8=C"));
        assertEquals("a8=T", escrever("8/P6k/8/8/8/8/8/K7 w - -", "a7a8=T"));
    }

    @Test
    void xequeEMate() {
        assertEquals("a8=D+", escrever("7k/P7/8/8/8/8/8/K7 w - -", "a7a8=D"));
        assertEquals("Ta8#", escrever("6k1/5ppp/8/8/8/8/8/R5K1 w - -", "a1a8"));
        assertEquals("O-O+", escrever("5k2/8/8/8/8/8/8/4K2R w K -", "e1g1"));
        assertEquals("O-O-O", escrever("7k/8/8/8/8/8/8/R3K3 w Q -", "e1c1"));
    }

    @Test
    void lerEOContrarioDeEscrever() {
        Partida partida = nova("r3k2r/Pppp1ppp/1b3nbN/nP6/BBP1P3/q4N2/Pp1P2PP/R2Q1RK1 b kq -");
        for (Lance lance : partida.lancesValidos()) {
            assertEquals(lance, Algebrica.ler(partida, Algebrica.escrever(partida, lance)));
        }
    }

    @Test
    void quemDigitaPodeEsquecerOsEnfeites() {
        Partida partida = nova("1r5k/P7/8/8/8/8/8/K7 w - -");
        assertEquals(Lance.de("a7b8=D"), Algebrica.ler(partida, " ab8=D! "));
        assertEquals(Lance.de("e1g1"),
                Algebrica.ler(nova("5k2/8/8/8/8/8/8/4K2R w K -"), "0-0"));
    }

    @Test
    void comDuvidaNaoAdivinha() {
        Partida partida = nova("4k3/8/8/8/8/5N2/8/1N2K3 w - -");
        assertThrows(IllegalArgumentException.class, () -> Algebrica.ler(partida, "Cd2"));
        assertThrows(IllegalArgumentException.class, () -> Algebrica.ler(partida, null));
        assertThrows(LanceIlegalException.class,
                () -> Algebrica.escrever(partida, Lance.de("b1b5")));
    }

    @Test
    void aPartidaInteira() {
        Partida partida = new Partida(new Socio("Carla"), new Socio("Davi"));
        for (String lance : "e2e4 e7e5 f1c4 b8c6 d1h5 g8f6 h5f7".split(" ")) partida.jogar(lance);
        assertEquals(List.of("e4", "e5", "Bc4", "Cc6", "Dh5", "Cf6", "Dxf7#"),
                Algebrica.lances(partida));
        assertEquals(7, partida.numeroDeLances(), "a partida não mudou");
    }
}
