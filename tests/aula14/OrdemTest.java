package aula14;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static aula14.JogadorTest.partida;
import static org.junit.jupiter.api.Assertions.*;

/** Aula 14: a ordem natural do Lance (Comparable) e a ordem por captura (Comparator). */
class OrdemTest {

    static List<Lance> lances(String... textos) {
        List<Lance> lista = new ArrayList<>();
        for (String texto : textos) {
            lista.add(Lance.de(texto));
        }
        return lista;
    }

    @Test
    void normal_aOrdemNaturalEhADoTexto() {
        List<Lance> lista = lances("g1f3", "e2e4", "a2a4", "e2e3", "a2a3");
        Collections.sort(lista);
        assertEquals("[a2a3, a2a4, e2e3, e2e4, g1f3]", lista.toString());
    }

    @Test
    void normal_osVinteLancesDaAberturaEmOrdem() {
        List<Lance> validos = partida().lancesValidos();
        assertEquals(20, validos.size());
        assertEquals("a2a3", validos.getFirst().toString());
        assertEquals("h2h4", validos.getLast().toString());
        assertEquals(20, partida("e2e4").lancesValidos().size(), "agora, só os das pretas");
        assertEquals("a7a5", partida("e2e4").lancesValidos().getFirst().toString());
    }

    @Test
    void normal_porCapturaPoeAMaisValiosaPrimeiro() {
        Partida p = partida("e2e4", "d7d5", "e4d5", "d8d5", "b1c3", "c8h3");
        List<Lance> lista = lances("a2a3", "g2h3", "c3d5");
        lista.sort(new PorCaptura(p));
        assertEquals("[c3d5, g2h3, a2a3]", lista.toString(), "dama (9), bispo (3), sem captura (0)");
    }

    @Test
    void limite_oCompareToConcordaComOEquals() {
        assertEquals(0, Lance.de("e2e4").compareTo(Lance.de("e2-e4")), "iguais: zero");
        assertTrue(Lance.de("a2a3").compareTo(Lance.de("b1c3")) < 0);
        assertTrue(Lance.de("b1c3").compareTo(Lance.de("a2a3")) > 0);
    }

    @Test
    void limite_noEmpateValeASegundaOrdem() {
        List<Lance> lista = lances("h2h4", "a2a3", "g2h3");
        Partida p = partida("e2e4", "d7d5", "e4d5", "d8d5", "b1c3", "c8h3");
        lista.sort(new PorCaptura(p).thenComparing(Comparator.reverseOrder()));
        assertEquals("[g2h3, h2h4, a2a3]", lista.toString());
    }
}
