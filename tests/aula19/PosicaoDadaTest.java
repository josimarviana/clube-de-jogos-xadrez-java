package aula19;

import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 19: a partida que começa de uma posição dada, a cópia dela e a mesa que para no mate. */
class PosicaoDadaTest {

    private final Socio carla = new Socio("Carla");
    private final Socio davi = new Socio("Davi");

    private Partida de(String fen) {
        return new Partida(carla, davi, Fen.tabuleiro(fen), Fen.vez(fen));
    }

    @Test
    void normal_aPartidaComecaDaPosicaoEDaVez() {
        Partida p = de("6k1/5ppp/8/8/8/8/8/R5K1 w - -");

        p.jogar("a1a8");

        assertTrue(p.estaEmXequeMate());
        assertEquals("1. Ta8", p.notacao());
        assertEquals("R5k1/5ppp/8/8/8/8/8/6K1 b - -", p.paraFen());
    }

    @Test
    void normal_semPosicaoComecaDaAbertura() {
        assertEquals(FenTest.ABERTURA, new Partida(carla, davi).paraFen());
    }

    @Test
    void limite_seAsPretasComecamASumulaMostra() {
        Partida p = de("4k3/8/8/8/8/8/8/R3K3 b - -");

        p.jogar("e8e7");
        p.jogar("a1a7");
        p.jogar("e7e6");

        assertEquals("1... Re7 2. Ta7 Re6", p.notacao());
    }

    @Test
    void limite_quemMontouAPosicaoNaoMexeNaPartida() {
        Tabuleiro montado = Fen.tabuleiro("4k3/8/8/8/8/8/8/R3K3 w - -");
        Partida p = new Partida(carla, davi, montado, Cor.BRANCAS);

        montado.mover("a1a8");

        assertEquals("Torre das brancas em a1", p.pecaEm("a1").toString());
    }

    @Test
    void limite_aCopiaParteDaMesmaPosicao() {
        Partida p = de("4k3/8/8/8/8/8/8/R3K3 w - -");
        p.jogar("a1a7");

        Partida copia = p.copiar();
        assertEquals(p.paraFen(), copia.paraFen());
        assertEquals(p.notacao(), copia.notacao());

        copia.jogar("e8f8");
        assertEquals(Cor.PRETAS, p.getVez());
    }

    @Test
    void limite_oTabuleiroCopiadoLembraQuemJaAndou() {
        Tabuleiro t = Fen.tabuleiro("4k3/8/8/8/8/8/8/R3K2R w KQ -");
        t.mover("h1h5");
        t.mover("h5h1");

        Tabuleiro copia = t.copiar();

        assertFalse(copia.movimentosValidos("e1").contains(Posicao.de("g1")));
        assertTrue(copia.movimentosValidos("e1").contains(Posicao.de("c1")));
    }

    @Test
    void normal_aMesaParaNoMate() {
        Mesa mesa = new Mesa(new Roteiro("Carla", "e2e4", "f1c4", "d1h5", "h5f7", "a2a3"),
                new Roteiro("Davi", "e7e5", "b8c6", "g8f6", "a7a6"));

        assertEquals(7, mesa.jogar(100));
        assertTrue(mesa.partida().estaEmXequeMate());
        assertEquals(List.of(), mesa.partida().lancesValidos());
    }

    @Test
    void invalido_faltaAPosicaoOuAVez() {
        assertThrows(IllegalArgumentException.class,
                () -> new Partida(carla, davi, null, Cor.BRANCAS));
        assertThrows(IllegalArgumentException.class,
                () -> new Partida(carla, davi, Tabuleiro.posicaoInicial(), null));
    }

    /** Um dublê: joga os lances de uma lista, sem pensar. */
    private static class Roteiro implements Jogador {
        private final String nome;
        private final Iterator<String> lances;

        Roteiro(String nome, String... lances) {
            this.nome = nome;
            this.lances = List.of(lances).iterator();
        }

        @Override
        public String getNome() {
            return nome;
        }

        @Override
        public Lance escolherLance(Partida copia) {
            return Lance.de(lances.next());
        }
    }
}
