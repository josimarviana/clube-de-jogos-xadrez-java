package aula26;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** O peão que chega à última fileira vira outra peça, e quem joga escolhe qual. */
class PromocaoTest {
    private Partida partida;

    @BeforeEach
    void peaoNaSetima() {
        partida = nova("1r5k/P7/8/8/8/8/8/K7 w - -");
    }

    static Partida nova(String fen) {
        return new Partida(new Socio("Ana"), new Socio("Davi"), Fen.tabuleiro(fen), Fen.vez(fen));
    }

    @Test
    void cadaDestinoTemQuatroLances() {
        List<String> doPeao = partida.lancesValidos().stream().map(Lance::toString)
                .filter(texto -> texto.startsWith("a7")).toList();
        assertEquals(List.of("a7a8=B", "a7a8=C", "a7a8=D", "a7a8=T",
                "a7b8=B", "a7b8=C", "a7b8=D", "a7b8=T"), doPeao);
        assertEquals(List.of(Posicao.de("a8"), Posicao.de("b8")), partida.movimentosValidos("a7"));
    }

    @Test
    void entraAPecaEscolhida() {
        partida.jogar("a7a8=C");
        Peca nova = partida.pecaEm("a8").orElseThrow();
        assertEquals(TipoPeca.CAVALO, nova.getTipo());
        assertEquals(Cor.BRANCAS, nova.getCor());
        assertTrue(partida.pecaEm("a7").isEmpty());
    }

    @Test
    void semDizerAPecaORecado() {
        LanceIlegalException e = assertThrows(LanceIlegalException.class, () -> partida.jogar("a7a8"));
        assertTrue(e.getMessage().contains("a7a8=D"), e.getMessage());
        assertEquals("1r5k/P7/8/8/8/8/8/K7 w - -", partida.paraFen(), "recusado não muda nada");
    }

    @Test
    void soQuemChegaAoFimEscolhe() {
        Partida abertura = new Partida(new Socio("Ana"), new Socio("Davi"));
        assertThrows(LanceIlegalException.class, () -> abertura.jogar("e2e4=D"));
        assertThrows(LanceIlegalException.class, () -> partida.jogar("a1a2=D"));
    }

    @Test
    void ninguemViraReiNemPeao() {
        assertThrows(IllegalArgumentException.class, () -> Lance.de("a7a8=R"));
        assertThrows(IllegalArgumentException.class, () -> Lance.de("a7a8=P"));
        assertThrows(IllegalArgumentException.class, () -> Lance.de("a7a8="));
        assertThrows(IllegalArgumentException.class, () -> Lance.de("a7a8D"));
    }

    @Test
    void capturandoEPromovendo() {
        partida.jogar("a7b8=D");
        assertEquals(1, partida.capturadas().size());
        assertTrue(partida.estaEmXeque(), "a dama nova já ataca o rei em h8");
        assertEquals(9, partida.material(Cor.BRANCAS));
    }

    @Test
    void desfazerDevolveOPeao() {
        String antes = partida.paraFen();
        partida.jogar("a7b8=T");
        partida.desfazer();
        assertEquals(antes, partida.paraFen());
        assertTrue(partida.capturadas().isEmpty());
        partida.refazer();
        assertEquals(TipoPeca.TORRE, partida.pecaEm("b8").orElseThrow().getTipo());
    }

    @Test
    void asPretasPromovemNaPrimeira() {
        Partida outra = nova("7k/8/8/8/8/8/p7/7K b - -");
        outra.jogar("a2a1=D");
        assertEquals("7k/8/8/8/8/8/8/q6K w - -", outra.paraFen());
        assertTrue(outra.estaEmXeque());
    }

    @Test
    void oFenNaoAceitaPeaoNaPonta() {
        assertThrows(IllegalArgumentException.class, () -> nova("P6k/8/8/8/8/8/8/K7 w - -"));
        assertThrows(IllegalArgumentException.class, () -> nova("7k/8/8/8/8/8/8/K6p w - -"));
    }
}
