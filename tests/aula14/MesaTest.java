package aula14;

import org.junit.jupiter.api.Test;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 14: a mesa joga com qualquer Jogador, e não confia em nenhum. */
class MesaTest {

    static Pessoa pessoa(String nome, String lances) {
        return new Pessoa(new Socio(nome), new Scanner(lances));
    }

    @Test
    void normal_duasPessoas() {
        Mesa mesa = new Mesa(pessoa("Ana", "e2e4 g1f3"), pessoa("Davi", "e7e5 b8c6"));
        assertEquals(4, mesa.jogar(4));
        assertEquals("1. e4 e5 2. Cf3 Cc6", mesa.partida().notacao());
        assertEquals("Ana", mesa.partida().getBrancas().nome());
    }

    @Test
    void normal_pessoaContraComputadorEDoisComputadores() {
        Mesa mista = new Mesa(pessoa("Davi", "e2e4 d2d4"), new JogadorGuloso());
        assertEquals(4, mista.jogar(4));
        assertEquals("Davi (brancas) x JogadorGuloso (pretas), 4 lances, vez das brancas",
                mista.partida().toString());
        Mesa programas = new Mesa(new JogadorQueSorteia(1), new JogadorQueSorteia(2));
        assertEquals(40, programas.jogar(40), "ninguém digita nada");
    }

    @Test
    void limite_zeroLancesEDuasChamadas() {
        Mesa mesa = new Mesa(new JogadorQueSorteia(1), new JogadorGuloso());
        assertEquals(0, mesa.jogar(0));
        assertEquals("", mesa.partida().notacao());
        assertEquals(3, mesa.jogar(3));
        assertEquals(2, mesa.jogar(2), "continua de onde parou");
        assertEquals(5, mesa.partida().numeroDeLances());
    }

    @Test
    void invalido_oTrapaceiroSoMexeNaCopia() {
        Jogador trapaceiro = copia -> {        // joga por todo mundo antes de escolher
            Lance meu = copia.lancesValidos().getFirst();
            for (int i = 0; i < 6; i++) {
                copia.jogar(copia.lancesValidos().getLast());
            }
            return meu;
        };
        Mesa mesa = new Mesa(trapaceiro, new JogadorGuloso());
        assertEquals(1, mesa.jogar(1));
        assertEquals("[a2a3]", mesa.partida().historico().toString());
        mesa.partida().jogar("a7a6");
        assertEquals(1, mesa.partida().numeroDeLances(), "a partida que a mesa mostra é uma cópia");
    }

    @Test
    void invalido_lanceQueNaoVale() {
        Mesa mesa = new Mesa(copia -> Lance.de("e2e5"), new JogadorGuloso());
        assertThrows(IllegalStateException.class, () -> mesa.jogar(1));
        assertEquals(0, mesa.partida().numeroDeLances());
        assertThrows(IllegalStateException.class, () -> new Mesa(copia -> null, new JogadorGuloso()).jogar(1));
    }

    @Test
    void invalido_mesaSemJogadorOuComNomesIguais() {
        assertThrows(IllegalArgumentException.class, () -> new Mesa(null, new JogadorGuloso()));
        assertThrows(IllegalArgumentException.class, () -> new Mesa(new JogadorGuloso(), null));
        assertThrows(IllegalArgumentException.class, () -> new Mesa(new JogadorGuloso(), new JogadorGuloso()));
    }
}
