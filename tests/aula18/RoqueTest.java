package aula18;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 18: o roque, regra por regra. Escreva os seus antes de ler estes. */
class RoqueTest {

    private Tabuleiro t;

    /** Só reis e torres, nas casas iniciais. Cada teste ganha o seu tabuleiro. */
    @BeforeEach
    void reisETorres() {
        t = new Tabuleiro();
        t.colocar(new Rei(Cor.BRANCAS, "e1"));
        t.colocar(new Torre(Cor.BRANCAS, "a1"));
        t.colocar(new Torre(Cor.BRANCAS, "h1"));
        t.colocar(new Rei(Cor.PRETAS, "e8"));
        t.colocar(new Torre(Cor.PRETAS, "a8"));
        t.colocar(new Torre(Cor.PRETAS, "h8"));
    }

    @ParameterizedTest(name = "{0}: a torre vai de {1} a {2}")
    @CsvSource({"e1g1, h1, f1", "e1c1, a1, d1", "e8g8, h8, f8", "e8c8, a8, d8"})
    void normal_oReiEATorreAndamJuntos(String lance, String canto, String aoLado) {
        Peca rei = t.pecaEm(lance.substring(0, 2));
        Peca torre = t.pecaEm(canto);

        t.mover(lance);

        assertSame(rei, t.pecaEm(lance.substring(2)));
        assertSame(torre, t.pecaEm(aoLado));
        assertTrue(t.estaVazia(canto), "a torre saiu do canto");
        assertEquals(6, t.contarPecas(Cor.BRANCAS) + t.contarPecas(Cor.PRETAS));
    }

    @Test
    void normal_osDoisRoquesAparecemNosMovimentosValidos() {
        assertTrue(t.movimentosValidos("e1").contains(Posicao.de("g1")));
        assertTrue(t.movimentosValidos("e1").contains(Posicao.de("c1")));
    }

    @Test
    void limite_oReiQueFoiEVoltouNaoRoca() {
        t.mover("e1e2");
        t.mover("e2e1");

        assertThrows(LanceIlegalException.class, () -> t.mover("e1g1"));
        assertThrows(LanceIlegalException.class, () -> t.mover("e1c1"));
    }

    @Test
    void limite_aTorreQueFoiEVoltouNaoRocaMasAOutraSim() {
        t.mover("h1h5");
        t.mover("h5h1");

        assertThrows(LanceIlegalException.class, () -> t.mover("e1g1"));
        assertDoesNotThrow(() -> t.mover("e1c1"));
    }

    @ParameterizedTest(name = "cavalo em {0}")
    @CsvSource({"b1, e1c1", "c1, e1c1", "d1, e1c1", "f1, e1g1", "g1, e1g1"})
    void limite_qualquerPecaNoCaminhoImpede(String casa, String lance) {
        t.colocar(new Cavalo(Cor.BRANCAS, casa));

        assertThrows(LanceIlegalException.class, () -> t.mover(lance));
    }

    @Test
    void limite_aTorreCapturadaNaoRoca() {
        t.mover("h8h1");                     // a torre preta ocupa o canto

        assertThrows(LanceIlegalException.class, () -> t.mover("e1g1"));
    }

    @ParameterizedTest(name = "rei em {0}")
    @ValueSource(strings = {"d1", "e4", "e8"})
    void invalido_soSaiDaCasaInicial(String casa) {
        Tabuleiro outro = new Tabuleiro();
        String fileira = casa.substring(1);
        outro.colocar(new Rei(Cor.BRANCAS, casa));
        outro.colocar(new Torre(Cor.BRANCAS, "h" + fileira));
        String destino = (char) (casa.charAt(0) + 2) + fileira;

        assertThrows(LanceIlegalException.class, () -> outro.mover(casa + destino));
    }

    @Test
    void invalido_oRoqueRecusadoNaoMudaNada() {
        t.colocar(new Cavalo(Cor.BRANCAS, "b1"));
        String antes = t.toString();

        LanceIlegalException e =
                assertThrows(LanceIlegalException.class, () -> t.mover("e1c1"));

        assertEquals("lance ilegal e1c1: há uma peça entre e1 e a1", e.getMessage());
        assertEquals(antes, t.toString());
    }

    @Disabled("aula 20: falta saber quais casas estão atacadas")
    @Test
    void invalido_oReiEmXequeNaoRoca() {
        t.mover("e8d8");
        t.mover("a8a7");
        t.mover("a7e7");                     // xeque pela coluna e

        assertThrows(LanceIlegalException.class, () -> t.mover("e1g1"));
    }
}
