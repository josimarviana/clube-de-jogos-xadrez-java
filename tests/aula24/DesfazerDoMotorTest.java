package aula24;

import aluno.Pilha;
import contrato.Motor;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static apoio.Xadrez.*;
import static org.junit.jupiter.api.Assertions.*;

/** Aula 24: a sua Pilha<T> e o desfazer do motor (a ideia é da aula 21). */
class DesfazerDoMotorTest {

    @Test
    void normal_pilhaDevolveNaOrdemInversa() {
        Pilha<String> p = new Pilha<>();
        p.empilhar("e2e4");
        p.empilhar("e7e5");
        assertEquals(2, p.tamanho());
        assertEquals(Optional.of("e7e5"), p.topo());
        assertEquals(Optional.of("e7e5"), p.desempilhar());
        assertEquals(Optional.of("e2e4"), p.desempilhar());
        assertTrue(p.estaVazia());
    }

    @Test
    void limite_pilhaVazia() {
        Pilha<Integer> p = new Pilha<>();
        assertTrue(p.estaVazia());
        assertEquals(Optional.empty(), p.topo());
        assertEquals(Optional.empty(), p.desempilhar());
    }

    @Test
    void normal_desfazerVoltaAoMesmoFen() {
        Motor m = inicial();
        String inicio = m.paraFen();
        jogar(m, "e2e4", "d7d5");
        String meio = m.paraFen();
        jogar(m, "e4d5");
        m.desfazer();
        assertEquals(meio, m.paraFen());
        m.desfazer();
        m.desfazer();
        assertEquals(inicio, m.paraFen());
    }

    @Test
    void invalido_desfazerSemLances() {
        Motor m = inicial();
        assertThrows(IllegalStateException.class, m::desfazer);
    }

    @Test
    void normal_historicoNaoAceitaAlteracao() {
        Motor m = inicial();
        jogar(m, "e2e4");
        assertThrows(UnsupportedOperationException.class, () -> m.getHistorico().clear());
        assertEquals(1, m.getHistorico().size());
    }
}
