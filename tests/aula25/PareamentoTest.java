package aula25;

import aluno.Pareamento;
import aluno.Pareamento.Confronto;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 25: o torneio do clube, primeira rodada. */
class PareamentoTest {

    @Test
    void normal_primeiraMetadeContraASegunda() {
        assertEquals(List.of(new Confronto("Ana", "Carla"), new Confronto("Bruno", "Davi")),
                Pareamento.primeiraRodada(List.of("Ana", "Bruno", "Carla", "Davi")));
    }

    @Test
    void limite_numeroImparTemFolga() {
        List<Confronto> r = Pareamento.primeiraRodada(List.of("Ana", "Bruno", "Carla", "Davi", "Elisa"));
        assertEquals(3, r.size());
        assertTrue(r.get(2).ehFolga());
        assertEquals("Elisa", r.get(2).brancas());
    }

    @Test
    void limite_semInscritos() {
        assertTrue(Pareamento.primeiraRodada(List.of()).isEmpty());
    }
}
