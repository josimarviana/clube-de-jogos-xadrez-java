package aula23;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 23: cada regra sozinha, e a partida que aceita regra nova sem mudar. */
class RegrasDeEmpateTest {

    private static Partida de(String fen, List<RegraDeEmpate> regras) {
        return new Partida(new Socio("Carla"), new Socio("Davi"),
                Fen.tabuleiro(fen), Fen.vez(fen), regras);
    }

    private static boolean faltaMaterial(String pecas) {
        return new FaltaMaterial().vale(de(pecas + " w - -", List.of()));
    }

    private static void voltas(Partida p, int n) {
        for (int i = 0; i < n; i++) {
            for (String lance : "h1h2 a8a7 h2h1 a7a8".split(" ")) p.jogar(lance);
        }
    }

    @Test
    void normal_soOsReisOuUmaPecaLeve() {
        assertTrue(faltaMaterial("4k3/8/8/8/8/8/8/4K3"));
        assertTrue(faltaMaterial("4k3/8/8/8/8/8/8/4KB2"));
        assertTrue(faltaMaterial("4k1n1/8/8/8/8/8/8/4K3"));
    }

    @Test
    void limite_umaPecaQueAindaDaMate() {
        assertFalse(faltaMaterial("4k3/8/8/8/8/8/4P3/4K3"), "o peão pode ser promovido");
        assertFalse(faltaMaterial("4k3/8/8/8/8/8/8/R3K3"));
        assertFalse(faltaMaterial("4k3/8/8/8/8/8/8/3QK3"));
        assertFalse(faltaMaterial("4k3/8/8/8/8/8/8/2B1KB2"));
        assertFalse(faltaMaterial("2b1k3/8/8/8/8/8/8/4KN2"));
    }

    @Test
    void normal_noTorneioAUltimaCapturaEmpata() {
        Partida p = de("4k3/8/8/8/8/8/4r3/4K3 w - -", Regulamento.TORNEIO);
        p.jogar("e1e2");

        assertEquals(Situacao.EMPATE, p.getSituacao());
        assertEquals(List.of(), p.lancesValidos());
        assertThrows(LanceIlegalException.class, () -> p.jogar("e8e7"));
    }

    @Test
    void normal_noTreinoDoisReisContinuam() {
        Partida p = de("4k3/8/8/8/8/8/4r3/4K3 w - -", Regulamento.TREINO);
        p.jogar("e1e2");
        assertEquals(Situacao.EM_ANDAMENTO, p.getSituacao());
        p.jogar("e8e7");
        assertEquals(2, p.numeroDeLances());
    }

    @Test
    void limite_os150LancesSemProgresso() {
        Partida p = de("k7/8/8/8/8/8/P7/7K w - -", List.of(new SemProgresso()));
        voltas(p, 37);
        p.jogar("h1h2");
        assertEquals(149, p.semProgresso());
        assertEquals(Situacao.EM_ANDAMENTO, p.getSituacao());

        p.jogar("a8a7");

        assertEquals(Situacao.EMPATE, p.getSituacao());
        p.desfazer();
        assertEquals(Situacao.EM_ANDAMENTO, p.getSituacao());
    }

    @Test
    void limite_oPeaoRecomecaAContagem() {
        Partida p = de("k7/8/8/8/8/8/P7/7K w - -", List.of(new SemProgresso()));
        voltas(p, 37);
        p.jogar("a2a3");
        p.jogar("a8a7");
        assertEquals(1, p.semProgresso());
        assertEquals(Situacao.EM_ANDAMENTO, p.getSituacao());
    }

    @Test
    void normal_aQuintaVezVemDoTreinoEDoTorneio() {
        for (List<RegraDeEmpate> regras : List.of(Regulamento.TREINO, Regulamento.TORNEIO)) {
            Partida p = de("k7/8/8/8/8/8/P7/7K w - -", regras);
            voltas(p, 3);
            assertEquals(Situacao.EM_ANDAMENTO, p.getSituacao());
            voltas(p, 1);
            assertEquals(Situacao.EMPATE, p.getSituacao());
        }
    }

    @Test
    void normal_umaRegraNovaNumaLinha() {
        RegraDeEmpate noTerceiroLance = partida -> partida.numeroDeLances() >= 3;
        Partida p = new Partida(new Socio("Carla"), new Socio("Davi"),
                Tabuleiro.posicaoInicial(), Cor.BRANCAS, List.of(noTerceiroLance));
        p.jogar("e2e4");
        p.jogar("e7e5");
        assertFalse(p.acabou());
        p.jogar("g1f3");
        assertTrue(p.acabou());
    }

    @Test
    void limite_oMateValeMaisDoQueARegra() {
        Partida p = de("6k1/5ppp/8/8/8/8/8/R5K1 w - -", List.of(partida -> partida.numeroDeLances() > 0));
        p.jogar("a1a8");
        assertEquals(Situacao.VITORIA_BRANCAS, p.getSituacao());
    }

    @Test
    void limite_aCopiaLevaAsRegras() {
        Partida p = de("4k3/8/8/8/8/8/4r3/4K3 w - -", Regulamento.TORNEIO);
        Partida copia = p.copiar();
        copia.jogar("e1e2");
        assertEquals(Situacao.EMPATE, copia.getSituacao());
    }

    @Test
    void invalido_semRegras() {
        assertThrows(IllegalArgumentException.class,
                () -> de("4k3/8/8/8/8/8/8/4K3 w - -", null));
    }

    @Test
    void limite_quemDeuAListaNaoMudaAsRegrasDepois() {
        List<RegraDeEmpate> regras = new ArrayList<>();
        Partida p = de("4k3/8/8/8/8/8/8/4K3 w - -", regras);
        regras.add(new FaltaMaterial());
        assertFalse(p.acabou());
    }
}
