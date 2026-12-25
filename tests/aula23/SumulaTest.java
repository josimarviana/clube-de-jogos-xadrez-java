package aula23;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 23: a súmula sozinha, sem tabuleiro e sem partida. */
class SumulaTest {

    private static Sumula de(Cor primeira) {
        Sumula s = new Sumula(primeira);
        s.anotar(Lance.de("e2e4"), "e4", true);
        s.anotar(Lance.de("g8f6"), "Cf6", false);
        s.anotar(Lance.de("b1c3"), "Cc3", false);
        return s;
    }

    @Test
    void normal_doisLancesPorNumero() {
        assertEquals("1. e4 Cf6 2. Cc3", de(Cor.BRANCAS).toString());
    }

    @Test
    void limite_asPretasComecam() {
        assertEquals("1... e4 2. Cf6 Cc3", de(Cor.PRETAS).toString());
    }

    @Test
    void normal_oNumeroDoLanceQueVem() {
        assertEquals(1, new Sumula(Cor.BRANCAS).numeroDoLance());
        assertEquals(1, new Sumula(Cor.PRETAS).numeroDoLance());
        assertEquals(2, de(Cor.BRANCAS).numeroDoLance());
        assertEquals(3, de(Cor.PRETAS).numeroDoLance());
    }

    @Test
    void normal_semProgressoContaDesdeOUltimoPeaoOuCaptura() {
        assertEquals(0, new Sumula(Cor.BRANCAS).semProgresso());
        assertEquals(2, de(Cor.BRANCAS).semProgresso());
    }

    @Test
    void limite_apagarVoltaAContagemDeAntes() {
        Sumula s = de(Cor.BRANCAS);
        s.anotar(Lance.de("d7d5"), "d5", true);
        assertEquals(0, s.semProgresso());

        assertEquals(Lance.de("d7d5"), s.apagarUltima());

        assertEquals(2, s.semProgresso());
        assertEquals(Optional.of(Lance.de("b1c3")), s.ultimo());
        assertEquals(3, s.tamanho());
    }

    @Test
    void invalido_aListaDeLancesNaoAceitaMudancas() {
        List<Lance> lances = de(Cor.BRANCAS).lances();
        assertThrows(UnsupportedOperationException.class, lances::removeLast);
    }
}
