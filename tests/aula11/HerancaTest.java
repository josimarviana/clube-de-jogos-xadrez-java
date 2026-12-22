package aula11;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 11: a herança conferida por reflexão. */
class HerancaTest {

    static List<String> atributos(Class<?> classe) {
        List<String> nomes = new ArrayList<>();
        for (Field f : classe.getDeclaredFields()) {
            if (!f.isSynthetic()) nomes.add(f.getName());
        }
        return nomes;
    }

    @Test
    void asTresSaoPecas() {
        assertEquals(Peca.class, Torre.class.getSuperclass());
        assertEquals(Peca.class, Bispo.class.getSuperclass());
        assertEquals(Peca.class, Cavalo.class.getSuperclass());
        assertEquals(Object.class, Peca.class.getSuperclass(), "a Peca estende Object sem dizer");
    }

    @Test
    void asSubclassesNaoCopiamOsAtributosDaPeca() {
        assertEquals(List.of("moveu"), atributos(Torre.class), "a torre só acrescenta o moveu");
        assertEquals(List.of(), atributos(Bispo.class));
        assertEquals(List.of(), atributos(Cavalo.class));
        for (Field f : Peca.class.getDeclaredFields()) {
            assertTrue(Modifier.isPrivate(f.getModifiers()), f.getName() + " continua private na Peca");
        }
        assertTrue(Modifier.isPrivate(fieldDe(Torre.class, "moveu").getModifiers()), "moveu é private");
    }

    @Test
    void protectedSoNasContasESobrescritaComSuper() throws Exception {
        for (String nome : new String[] {"linhasAte", "colunasAte"}) {
            Method m = Peca.class.getDeclaredMethod(nome, Posicao.class);
            assertTrue(Modifier.isProtected(m.getModifiers()), nome + " é protected");
        }
        for (Class<?> c : new Class<?>[] {Torre.class, Bispo.class, Cavalo.class}) {
            Method m = c.getDeclaredMethod("alcanca", Posicao.class);
            assertTrue(Modifier.isPublic(m.getModifiers()), c.getSimpleName() + ".alcanca é public");
        }
        assertEquals(Torre.class, Torre.class.getDeclaredMethod("irPara", Posicao.class).getDeclaringClass(),
                "a Torre sobrescreve o irPara");
        assertThrows(NoSuchMethodException.class, () -> Peca.class.getDeclaredMethod("alcanca", Posicao.class),
                "a Peca ainda não sabe andar: cada subclasse sabe o seu jeito");
    }

    private static Field fieldDe(Class<?> c, String nome) {
        try {
            return c.getDeclaredField(nome);
        } catch (NoSuchFieldException e) {
            throw new AssertionError(c.getSimpleName() + " não tem o atributo " + nome);
        }
    }
}
