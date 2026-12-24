package aula15;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 15: a peça tem um movimento, e a dama não é uma torre. */
class ComposicaoTest {

    static final List<Class<?>> PECAS = List.of(
            Rei.class, Dama.class, Torre.class, Bispo.class, Cavalo.class, Peao.class);

    @Test
    void normal_aDamaNaoEntraNaListaDasTorres() {
        Tabuleiro t = Tabuleiro.posicaoInicial();
        assertEquals("[a1, h1]", t.torresSemMover(Cor.BRANCAS).toString());
        assertEquals("[a8, h8]", t.torresSemMover(Cor.PRETAS).toString());
    }

    @Test
    void normal_aPecaTemUmMovimento() {
        List<Field> movimentos = java.util.Arrays.stream(Peca.class.getDeclaredFields())
                .filter(f -> f.getType() == Movimento.class).toList();
        assertEquals(1, movimentos.size(), "a Peca tem um atributo Movimento");
        int m = movimentos.getFirst().getModifiers();
        assertTrue(Modifier.isPrivate(m) && Modifier.isFinal(m), "private final");
    }

    @Test
    void normal_asSeisHerdamDiretoDaPeca() {
        for (Class<?> c : PECAS) {
            assertEquals(Peca.class, c.getSuperclass(), c.getSimpleName() + " extends Peca");
        }
    }

    @Test
    void limite_soOPeaoEscreveOSeuAlcanca() {
        for (Class<?> c : PECAS) {
            boolean escreve = java.util.Arrays.stream(c.getDeclaredMethods())
                    .anyMatch(m -> m.getName().equals("alcanca"));
            assertEquals(c == Peao.class, escreve, c.getSimpleName());
        }
    }

    @Test
    void limite_aTorreQueVoltouNaoEstaMaisNaLista() {
        Tabuleiro t = Tabuleiro.posicaoInicial();
        for (String lance : List.of("a2a4", "a1a3", "a3a1")) {
            assertTrue(t.mover(lance), lance);
        }
        assertEquals("[h1]", t.torresSemMover(Cor.BRANCAS).toString(), "a torre de a1 já se mexeu");
    }

    @Test
    void invalido_tabuleiroSemTorres() {
        Tabuleiro t = new Tabuleiro();
        t.colocar(new Dama(Cor.BRANCAS, "d1"));
        t.colocar(new Rei(Cor.BRANCAS, "e1"));
        t.colocar(new Torre(Cor.PRETAS, "a8"));
        assertEquals(List.of(), t.torresSemMover(Cor.BRANCAS));
    }
}
