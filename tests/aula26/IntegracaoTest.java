package aula26;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.nio.file.Path;
import java.util.List;

import static aula26.PromocaoTest.nova;
import static org.junit.jupiter.api.Assertions.*;

/** As partes juntas: aqui moram os defeitos que nenhuma delas tem sozinha. */
class IntegracaoTest {

    /** Quantas sequências de lances existem até a profundidade: a conta é conhecida. */
    private static long perft(Partida partida, int profundidade) {
        List<Lance> lances = partida.lancesValidos();
        if (profundidade == 1) return lances.size();
        long total = 0;
        for (Lance lance : lances) {
            partida.jogar(lance);
            total += perft(partida, profundidade - 1);
            partida.desfazer();
        }
        return total;
    }

    @ParameterizedTest
    @CsvSource(delimiter = ';', value = {
        "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq -; 3; 8902",
        "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq -; 2; 2039",
        "8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - -; 3; 2812",
        "r3k2r/Pppp1ppp/1b3nbN/nP6/BBP1P3/q4N2/Pp1P2PP/R2Q1RK1 w kq -; 3; 9467",
        "rnbq1k1r/pp1Pbppp/2p5/8/2B5/8/PPP1NnPP/RNBQK2R w KQ -; 2; 1486"})
    void aContaDosLancesBate(String fen, int profundidade, long esperado) {
        assertEquals(esperado, perft(nova(fen), profundidade));
    }

    @Test
    void oAvancoDuploNaoEscondeARepeticao() {
        Partida partida = new Partida(new Socio("Carla"), new Socio("Davi"));
        partida.jogar("e2e4");
        partida.jogar("e7e5");
        for (int volta = 0; volta < 2; volta++) {
            for (String lance : "g1f3 g8f6 f3g1 f6g8".split(" ")) partida.jogar(lance);
        }
        assertEquals(3, partida.repeticoes(), "ninguém podia tomar em e6: a posição é a mesma");
        assertTrue(partida.podePedirEmpate());
    }

    @Test
    void quandoAlguemPodeTomarAPosicaoEOutra() {
        Partida partida = nova("4k1n1/3p4/8/4P3/8/8/8/4K1N1 b - -");
        partida.jogar("d7d5");
        for (String lance : "g1f3 g8f6 f3g1 f6g8".split(" ")) partida.jogar(lance);
        assertEquals(1, partida.repeticoes(), "na primeira vez dava para tomar em d6");
    }

    @Test
    void oFicharioGuardaAPromocao(@TempDir Path pasta) throws Exception {
        String fen = "1r5k/P7/8/8/8/8/8/K7 w - -";
        Partida partida = nova(fen);
        partida.jogar("a7b8=C");
        partida.jogar("h8g7");
        String arquivo = pasta.resolve("partida.txt").toString();
        Fichario.gravar(partida, arquivo);
        Partida outra = nova(fen);
        Fichario.reproduzir(outra, Fichario.ler(arquivo));
        assertEquals(partida.paraFen(), outra.paraFen());
    }

    @Test
    void quemPensaPromove() {
        Lance lance = new JogadorQuePensa(1).escolherLance(nova("8/P6k/8/8/8/8/8/K7 w - -"));
        assertEquals(Lance.de("a7a8=D"), lance);
    }

    @Test
    void aCopiaRefazOsLancesRaros() {
        Partida partida = nova("4k3/3p4/8/4P3/8/8/8/4K3 b - -");
        for (String lance : "d7d5 e5d6 e8f7 d6d7 f7g7 d7d8=D".split(" ")) partida.jogar(lance);
        assertEquals(partida.paraFen(), partida.copiar().paraFen());
        assertEquals(partida.capturadas().size(), partida.copiar().capturadas().size());
    }
}
