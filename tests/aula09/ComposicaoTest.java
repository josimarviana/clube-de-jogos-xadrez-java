package aula09;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 9: a composição conferida por reflexão. Ninguém de fora entrega nem recebe o tabuleiro. */
class ComposicaoTest {

    @Test
    void ninguemEntregaOTabuleiroAPartida() {
        for (Constructor<?> c : Partida.class.getConstructors()) {
            for (Class<?> tipo : c.getParameterTypes()) {
                assertNotEquals(Tabuleiro.class, tipo, "o construtor não recebe um Tabuleiro");
            }
        }
    }

    @Test
    void aPartidaNaoDevolveOTabuleiro() {
        for (Method m : Partida.class.getMethods()) {
            assertNotEquals(Tabuleiro.class, m.getReturnType(), m.getName() + " devolve o tabuleiro");
        }
    }

    @Test
    void asPartesSaoPrivadasEFinais() throws Exception {
        for (String nome : new String[] {"tabuleiro", "lances", "brancas", "pretas"}) {
            Field f = Partida.class.getDeclaredField(nome);
            assertTrue(Modifier.isPrivate(f.getModifiers()), nome + " é private");
            assertTrue(Modifier.isFinal(f.getModifiers()), nome + " é final");
        }
    }
}
