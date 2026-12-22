package aula12;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 12: a sobrescrita conferida por reflexão. O @Override não chega até aqui: ele só vale para o compilador. */
class SobrescritaTest {

    static final List<Class<? extends Peca>> SEIS =
            List.of(Rei.class, Dama.class, Torre.class, Bispo.class, Cavalo.class, Peao.class);

    @Test
    void asSeisSobrescrevemOAlcanca() throws NoSuchMethodException {
        for (Class<? extends Peca> classe : SEIS) {
            assertEquals(Peca.class, classe.getSuperclass(), classe.getSimpleName());
            Method m = classe.getDeclaredMethod("alcanca", Posicao.class);
            assertEquals(boolean.class, m.getReturnType(), classe.getSimpleName());
            assertTrue(Modifier.isPublic(m.getModifiers()), classe.getSimpleName() + ".alcanca é público");
        }
        assertNotNull(Peca.class.getDeclaredMethod("alcanca", Posicao.class), "a Peca declara o alcanca");
    }

    @Test
    void ninguemSobrecarregaNoLugarDeSobrescrever() {
        for (Class<? extends Peca> classe : SEIS) {
            for (Method m : classe.getDeclaredMethods()) {
                if (m.getName().equals("alcanca") || m.getName().equals("capturaEm")) {
                    assertArrayEquals(new Class<?>[] {Posicao.class}, m.getParameterTypes(),
                            classe.getSimpleName() + "." + m.getName() + " recebe uma Posicao");
                }
            }
        }
    }

    @Test
    void soOPeaoSobrescreveOCapturaEmEOTabuleiroNaoTemEscada() {
        for (Class<? extends Peca> classe : SEIS) {
            boolean declara = List.of(classe.getDeclaredMethods()).stream()
                    .anyMatch(m -> m.getName().equals("capturaEm"));
            assertEquals(classe == Peao.class, declara, classe.getSimpleName());
        }
        boolean temAnda = List.of(Tabuleiro.class.getDeclaredMethods()).stream()
                .anyMatch(m -> m.getName().equals("anda"));
        assertFalse(temAnda, "o anda com a escada de instanceof saiu do Tabuleiro");
    }
}
