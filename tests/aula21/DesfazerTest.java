package aula21;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 21: desfazer e refazer lances na partida. */
class DesfazerTest {

    private static final Socio ANA = new Socio("Ana");
    private static final Socio DAVI = new Socio("Davi");

    private static Partida nova(String... lances) {
        Partida p = new Partida(ANA, DAVI);
        jogar(p, lances);
        return p;
    }

    private static Partida de(String fen) {
        return new Partida(ANA, DAVI, Fen.tabuleiro(fen), Fen.vez(fen));
    }

    private static void jogar(Partida p, String... lances) {
        for (String lance : lances) p.jogar(lance);
    }

    @Test
    void normal_desfazerDevolveOLanceEAPosicaoDeAntes() {
        Partida p = nova();
        String inicio = p.paraFen();
        p.jogar("e2e4");

        assertEquals(Optional.of(Lance.de("e2e4")), p.desfazer());
        assertEquals(inicio, p.paraFen());
        assertEquals(Cor.BRANCAS, p.getVez());
        assertEquals(0, p.numeroDeLances());
        assertEquals("", p.notacao());
    }

    @Test
    void normal_voltaAteOComecoERefazTudo() {
        String[] lances = {"e2e4", "d7d5", "e4d5", "d8d5", "b1c3", "d5e5"};
        Partida p = nova();
        List<String> fens = new ArrayList<>(List.of(p.paraFen()));
        for (String lance : lances) {
            p.jogar(lance);
            fens.add(p.paraFen());
        }
        String sumula = p.notacao();

        for (int i = lances.length - 1; i >= 0; i--) {
            assertEquals(Optional.of(Lance.de(lances[i])), p.desfazer());
            assertEquals(fens.get(i), p.paraFen());
        }
        for (int i = 0; i < lances.length; i++) {
            assertEquals(Optional.of(Lance.de(lances[i])), p.refazer());
            assertEquals(fens.get(i + 1), p.paraFen());
        }
        assertEquals(sumula, p.notacao());
        assertEquals(2, p.capturadas().size());
    }

    @Test
    void normal_aPecaCapturadaVolta() {
        Partida p = nova("e2e4", "d7d5", "e4d5");
        assertEquals(38, p.material(Cor.PRETAS));

        p.desfazer();
        assertEquals(39, p.material(Cor.PRETAS));
        assertTrue(p.capturadas().isEmpty());
        assertEquals("Peão das pretas em d5", p.pecaEm("d5").orElseThrow().toString());

        p.desfazer();
        assertTrue(p.pecaEm("d5").isEmpty());
        assertTrue(p.capturadas().isEmpty());
    }

    @Test
    void normal_desfazerUmLanceSemCapturaNaoMexeNasCapturadas() {
        Partida p = nova("e2e4", "d7d5", "e4d5", "g8f6");
        p.desfazer();
        assertEquals(1, p.capturadas().size());
    }

    @Test
    void normal_oRoqueVoltaInteiroEContinuaPermitido() {
        Partida p = de("r3k2r/8/8/8/8/8/8/R3K2R w KQkq -");
        String antes = p.paraFen();
        p.jogar("e1g1");
        p.desfazer();

        assertEquals(antes, p.paraFen(), "rei, torre e os direitos ao roque");
        assertTrue(p.ehLegal(Lance.de("e1g1")));
    }

    @Test
    void limite_semLancesNaoHaOQueDesfazerNemRefazer() {
        Partida p = nova();
        String inicio = p.paraFen();

        assertEquals(Optional.empty(), p.desfazer());
        assertEquals(Optional.empty(), p.refazer());
        assertEquals(inicio, p.paraFen());
        assertEquals(Cor.BRANCAS, p.getVez());
    }

    @Test
    void normal_umLanceNovoApagaOsDesfeitos() {
        Partida p = nova("e2e4", "e7e5");
        p.desfazer();
        p.jogar("c7c5");

        assertEquals(Optional.empty(), p.refazer());
        assertEquals("1. e4 c5", p.notacao());
    }

    @Test
    void invalido_oLanceRecusadoNaoApagaOsDesfeitos() {
        Partida p = nova("e2e4", "e7e5");
        p.desfazer();
        assertThrows(LanceIlegalException.class, () -> p.jogar("e7e2"));

        assertEquals(Optional.of(Lance.de("e7e5")), p.refazer());
    }

    @Test
    void invalido_oLanceRecusadoNaoEntraNaPilha() {
        Partida p = nova("e2e4");
        assertThrows(LanceIlegalException.class, () -> p.jogar("e7e2"));

        assertEquals(Optional.of(Lance.de("e2e4")), p.desfazer());
        assertEquals(Optional.empty(), p.desfazer());
    }

    @Test
    void normal_desfazerDepoisDeRefazer() {
        Partida p = nova("e2e4");
        String depois = p.paraFen();
        p.jogar("e7e5");
        for (int i = 0; i < 3; i++) {
            assertEquals(Optional.of(Lance.de("e7e5")), p.desfazer());
            assertEquals(depois, p.paraFen());
            assertEquals(Optional.of(Lance.de("e7e5")), p.refazer());
        }
        assertEquals("1. e4 e5", p.notacao());
    }

    @Test
    void normal_aPosicaoDesfeitaNaoConta() {
        Partida p = de("6k1/6p1/8/7Q/8/8/rr6/6K1 w - -");
        jogar(p, "h5e8", "g8h7", "e8h5", "h7g8");
        assertEquals(2, p.repeticoes());

        for (int i = 0; i < 5; i++) {
            p.desfazer();
            p.refazer();
        }
        assertEquals(2, p.repeticoes(), "ir e voltar não é repetir a posição");
        assertFalse(p.podePedirEmpate());
    }

    @Test
    void normal_oMateDesfeitoDevolveAPartida() {
        Partida p = nova("f2f3", "e7e5", "g2g4", "d8h4");
        assertTrue(p.acabou());

        p.desfazer();
        assertEquals(Situacao.EM_ANDAMENTO, p.getSituacao());
        assertEquals(Cor.PRETAS, p.getVez());
        assertTrue(p.ehLegal(Lance.de("d8h4")));
    }

    @Test
    void normal_oEmpatePedidoTambemVolta() {
        Partida p = de("6k1/6p1/8/7Q/8/8/rr6/6K1 w - -");
        for (int i = 0; i < 2; i++) jogar(p, "h5e8", "g8h7", "e8h5", "h7g8");
        p.pedirEmpate();
        p.desfazer();

        assertEquals(Situacao.EM_ANDAMENTO, p.getSituacao());
    }

    @Test
    void normal_aCopiaTemOSeuDesfazer() {
        Partida p = nova("e2e4", "e7e5", "g1f3");
        p.desfazer();
        Partida copia = p.copiar();
        String agora = p.paraFen();

        assertEquals(Optional.empty(), copia.refazer(), "os desfeitos ficam com a original");
        assertEquals(Optional.of(Lance.de("e7e5")), copia.desfazer());
        assertEquals(agora, p.paraFen());
        assertEquals(Optional.of(Lance.de("g1f3")), p.refazer());
    }
}
