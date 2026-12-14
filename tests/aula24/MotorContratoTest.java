package aula24;

import contrato.Cor;
import contrato.FabricaDeMotor;
import contrato.Lance;
import contrato.LanceIlegalException;
import contrato.Motor;
import contrato.Posicao;
import contrato.Situacao;
import contrato.TipoPeca;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Aula 24: o contrato inteiro. A classe é abstrata e recebe o motor pela FabricaDeMotor,
 * então roda igual no motor do aluno e no motor de referência.
 */
public abstract class MotorContratoTest {

    protected abstract FabricaDeMotor fabrica();

    @Test
    void estadoInicial() {
        Motor m = fabrica().novaPartida();
        assertEquals(8, m.getTamanho());
        assertEquals(Cor.BRANCAS, m.getVez());
        assertFalse(m.estaEmXeque());
        assertEquals(TipoPeca.REI, m.pecaEm(Posicao.de("e1")).orElseThrow().tipo());
        assertEquals(Cor.PRETAS, m.pecaEm(Posicao.de("d8")).orElseThrow().cor());
        assertTrue(m.pecaEm(Posicao.de("e4")).isEmpty());
        assertEquals(Situacao.EM_ANDAMENTO, m.getSituacao());
    }

    @Test
    void copiaIndependente() {
        Motor m = fabrica().novaPartida();
        Motor c = m.copiar();
        c.jogar(Lance.de("e2e4"));
        assertTrue(m.getHistorico().isEmpty());
        assertEquals("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq -", m.paraFen());
    }

    @Test
    void promocaoEscolhida() {
        Motor m = fabrica().daPosicao("3k4/P7/8/8/8/8/8/4K3 w - -");
        assertFalse(m.ehLegal(new Lance(Posicao.de("a7"), Posicao.de("a8"))), "a promoção precisa da peça");
        m.jogar(Lance.de("a7a8=C"));
        assertEquals(TipoPeca.CAVALO, m.pecaEm(Posicao.de("a8")).orElseThrow().tipo());
    }

    @Test
    void enPassantSoNoLanceSeguinte() {
        Motor m = fabrica().daPosicao("4k3/3p4/8/4P3/8/8/8/4K3 b - -");
        m.jogar(Lance.de("d7d5"));
        assertTrue(m.ehLegal(Lance.de("e5d6")));
        m.jogar(Lance.de("e1e2"));
        m.jogar(Lance.de("e8e7"));
        assertFalse(m.ehLegal(Lance.de("e5d6")), "passou a vez: não vale mais");
    }

    @Test
    void partidaTerminadaNaoAceitaLance() {
        Motor m = fabrica().daPosicao("7k/8/8/8/8/8/5PPP/r5K1 w - -");
        assertEquals(Situacao.VITORIA_PRETAS, m.getSituacao());
        assertThrows(LanceIlegalException.class, () -> m.jogar(Lance.de("g1f1")));
    }

    @Test
    void invariantesEmPartidasSorteadas() {
        Random r = new Random(2026);
        for (int partida = 0; partida < 20; partida++) {
            Motor m = fabrica().novaPartida();
            for (int lance = 0; lance < 120 && m.getSituacao() == Situacao.EM_ANDAMENTO; lance++) {
                var legais = m.lancesLegais();
                Lance x = legais.get(r.nextInt(legais.size()));
                String antes = m.paraFen();
                m.jogar(x);
                Motor c = m.copiar();
                c.desfazer();
                assertEquals(antes, c.paraFen(), "desfazer volta ao mesmo FEN");
                assertEquals(1, conta(m, TipoPeca.REI, Cor.BRANCAS));
                assertEquals(1, conta(m, TipoPeca.REI, Cor.PRETAS));
                assertTrue(fileiraSemPeao(m, 0) && fileiraSemPeao(m, 7), "nenhum peão na primeira ou na última fileira");
                assertEquals(x, c.lanceDaNotacao(c.notacao(x)), "notação de ida e volta");
            }
        }
    }

    private static int conta(Motor m, TipoPeca t, Cor cor) {
        int n = 0;
        for (int l = 0; l < 8; l++)
            for (int c = 0; c < 8; c++) {
                var v = m.pecaEm(new Posicao(l, c));
                if (v.isPresent() && v.get().tipo() == t && v.get().cor() == cor) n++;
            }
        return n;
    }

    private static boolean fileiraSemPeao(Motor m, int linha) {
        for (int c = 0; c < 8; c++) {
            var v = m.pecaEm(new Posicao(linha, c));
            if (v.isPresent() && v.get().tipo() == TipoPeca.PEAO) return false;
        }
        return true;
    }
}
