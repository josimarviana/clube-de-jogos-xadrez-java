package aula21;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 21: a pilha de qualquer tipo e o maior de uma lista. */
class PilhaTest {

    @Test
    void normal_oUltimoQueEntraEOPrimeiroQueSai() {
        Pilha<String> p = new Pilha<>();
        p.empilhar("e2e4");
        p.empilhar("e7e5");

        assertEquals(Optional.of("e7e5"), p.desempilhar());
        assertEquals(Optional.of("e2e4"), p.desempilhar());
        assertTrue(p.estaVazia());
    }

    @Test
    void normal_oTopoOlhaSemTirar() {
        Pilha<Integer> p = new Pilha<>();
        p.empilhar(1);
        p.empilhar(2);

        assertEquals(Optional.of(2), p.topo());
        assertEquals(Optional.of(2), p.topo());
        assertEquals(2, p.tamanho());
    }

    @Test
    void normal_aMesmaClasseGuardaLancesETabuleiros() {
        Pilha<Lance> lances = new Pilha<>();
        Pilha<Tabuleiro> tabuleiros = new Pilha<>();
        lances.empilhar(Lance.de("e2e4"));
        tabuleiros.empilhar(Tabuleiro.posicaoInicial());

        Lance lance = lances.topo().orElseThrow();             // sem conversão
        Tabuleiro tabuleiro = tabuleiros.topo().orElseThrow();
        assertEquals("e4", lance.destino().toString());
        assertFalse(tabuleiro.estaVazia("e2"));
    }

    @Test
    void limite_aPilhaVaziaRespondeVazio() {
        Pilha<Lance> p = new Pilha<>();

        assertTrue(p.estaVazia());
        assertEquals(0, p.tamanho());
        assertEquals(Optional.empty(), p.topo());
        assertEquals(Optional.empty(), p.desempilhar());
    }

    @Test
    void limite_esvaziadaElaContinuaServindo() {
        Pilha<String> p = new Pilha<>();
        p.empilhar("e2e4");
        p.esvaziar();
        assertTrue(p.estaVazia());

        p.empilhar("d2d4");
        assertEquals("[d2d4]", p.toString());
    }

    @Test
    void invalido_nullNaoEntra() {
        Pilha<String> p = new Pilha<>();

        assertThrows(IllegalArgumentException.class, () -> p.empilhar(null));
        assertTrue(p.estaVazia());
    }

    @Test
    void normal_oMaiorDeQualquerTipoComparavel() {
        assertEquals(Optional.of(9), Extremos.maior(List.of(3, 9, 5)));
        assertEquals(Optional.of("rei"), Extremos.maior(List.of("dama", "rei", "bispo")));
        assertEquals(Optional.of(Lance.de("g1f3")),
                Extremos.maior(List.of(Lance.de("b1c3"), Lance.de("g1f3"), Lance.de("e2e4"))));
    }

    @Test
    void limite_oMaiorDeNenhumEDeUm() {
        assertEquals(Optional.empty(), Extremos.maior(List.<Integer>of()));
        assertEquals(Optional.of(-4), Extremos.maior(List.of(-4)));
        assertEquals(Optional.of(-1), Extremos.maior(List.of(-3, -1, -2)));
    }
}
