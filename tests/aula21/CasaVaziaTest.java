package aula21;

import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 21: a casa vazia e a partida sem lances respondem com Optional, e não com null. */
class CasaVaziaTest {

    private final Partida partida = new Partida(new Socio("Ana"), new Socio("Davi"));

    @Test
    void normal_aCasaComPeca() {
        assertEquals("Torre das brancas em a1", partida.pecaEm("a1").orElseThrow().toString());
    }

    @Test
    void limite_aCasaVazia() {
        assertEquals(Optional.empty(), partida.pecaEm("e4"));
    }

    @Test
    void invalido_aCasaQueNaoExisteContinuaSendoErro() {
        assertThrows(IllegalArgumentException.class, () -> partida.pecaEm("e9"));
    }

    @Test
    void normal_oUltimoLance() {
        assertEquals(Optional.empty(), partida.ultimoLance());
        partida.jogar("e2e4");
        assertEquals(Optional.of(Lance.de("e2e4")), partida.ultimoLance());
    }

    @Test
    void normal_oGulosoAindaCapturaODeMaiorValor() {
        String fen = "4k3/8/8/2q1p3/3P4/8/8/4K3 w - -";
        Partida p = new Partida(new Socio("Ana"), new Socio("Davi"),
                Fen.tabuleiro(fen), Fen.vez(fen));
        assertEquals(Lance.de("d4c5"), new JogadorGuloso().escolherLance(p));
    }

    @Test
    void normal_aPessoaErraACasaVaziaETentaDeNovo() {
        Pessoa ana = new Pessoa(new Socio("Ana"), new Scanner("e4e5 e2e4"));
        assertEquals(Lance.de("e2e4"), ana.escolherLance(partida.copiar()));
    }
}
