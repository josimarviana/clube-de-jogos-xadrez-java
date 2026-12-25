package aula24;

import aluno.JogadorQueSorteia;
import contrato.Lance;
import contrato.Motor;
import org.junit.jupiter.api.Test;

import static apoio.Xadrez.*;
import static org.junit.jupiter.api.Assertions.*;

/** O motor pelo contrato: o computador que sorteia, da aula 14, agora com o Motor do contrato (as posições vêm pelo FEN). */
class JogadorQueSorteiaTest {

    @Test
    void normal_oLanceSorteadoEhLegal() {
        Motor m = inicial();
        Lance x = new JogadorQueSorteia(2026).escolherLance(m.copiar());
        assertTrue(m.ehLegal(x));
        assertEquals(x, new JogadorQueSorteia(2026).escolherLance(m.copiar()), "mesma semente, mesmo lance");
    }

    @Test
    void limite_soUmLancePossivel() {
        // o rei branco em a1 só tem um lance: tomar a dama em b2 (a2 e b1 estão atacadas)
        Motor m = fen("r6k/8/8/8/8/8/1q6/K7 w - -");
        assertEquals(1, m.lancesLegais().size(), "só um lance");
        assertEquals(m.lancesLegais().get(0), new JogadorQueSorteia(7).escolherLance(m.copiar()));
    }

    @Test
    void invalido_semLances() {
        // mate do corredor: as brancas não têm lance
        Motor m = fen("7k/8/8/8/8/8/5PPP/r5K1 w - -");
        assertTrue(m.lancesLegais().isEmpty());
        assertThrows(IllegalStateException.class, () -> new JogadorQueSorteia(1).escolherLance(m.copiar()));
    }
}
