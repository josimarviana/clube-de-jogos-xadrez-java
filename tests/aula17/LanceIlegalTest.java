package aula17;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 17: o lance que as regras não deixam tem a própria exceção; o texto errado, não. */
class LanceIlegalTest {

    static Partida nova() {
        return new Partida(new Socio("Carla"), new Socio("Davi"));
    }

    static Partida depoisDe(String... lances) {
        Partida p = nova();
        for (String lance : lances) p.jogar(lance);
        return p;
    }

    @Test
    void normal_aExcecaoGuardaOLanceEOMotivo() {
        LanceIlegalException e = assertThrows(LanceIlegalException.class, () -> nova().jogar("f1c4"));
        assertEquals(Lance.de("f1c4"), e.getLance());
        assertEquals("lance ilegal f1c4: há uma peça entre f1 e c4", e.getMessage());
    }

    @Test
    void invalido_todaRecusaDaRegraTemOMesmoTipo() {
        Partida p = depoisDe("e2e4", "e7e5");
        for (String lance : List.of("e2e3", "b8c6", "f1c5", "e4e5", "d1d2", "a1a4")) {
            LanceIlegalException e = assertThrows(LanceIlegalException.class, () -> p.jogar(lance), lance);
            assertEquals(Lance.de(lance), e.getLance());
        }
        assertEquals("1. e4 e5", p.notacao(), "nenhuma recusa mudou a partida");
    }

    @Test
    void invalido_oTabuleiroSozinhoTambem() {
        assertThrows(LanceIlegalException.class, () -> new Tabuleiro().mover("e2e4"));
        assertThrows(LanceIlegalException.class, () -> Tabuleiro.posicaoInicial().mover("e2e5"));
    }

    @Test
    void invalido_textoErradoNaoELanceIlegal() {
        for (String texto : List.of("e2", "e2e9", "e2e2", "xadrez")) {
            RuntimeException e = assertThrows(RuntimeException.class, () -> nova().jogar(texto), texto);
            assertInstanceOf(IllegalArgumentException.class, e, texto);
            assertFalse(e instanceof LanceIlegalException, texto);
        }
    }

    @Test
    void invalido_aMensagemFalaALinguaDeQuemDigitou() {
        assertEquals("casa fora do tabuleiro: e9",
                assertThrows(IllegalArgumentException.class, () -> Lance.de("e2e9")).getMessage());
    }
}
