package aula06;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 6: a porta está trancada? Confere os modificadores dos atributos das três classes. */
class PortaTest {

    private static void confereTudoPrivado(Class<?> classe) {
        for (Field f : classe.getDeclaredFields()) {
            if (f.isSynthetic()) continue;
            assertTrue(Modifier.isPrivate(f.getModifiers()),
                    classe.getSimpleName() + "." + f.getName() + " está aberto: use private");
        }
    }

    private static boolean ehFinal(Class<?> classe, String atributo) throws NoSuchFieldException {
        return Modifier.isFinal(classe.getDeclaredField(atributo).getModifiers());
    }

    @Test
    void normal_nenhumAtributoFicaAberto() {
        confereTudoPrivado(Posicao.class);
        confereTudoPrivado(Peca.class);
        confereTudoPrivado(Tabuleiro.class);
    }

    @Test
    void normal_oQueNaoMudaEhFinal() throws NoSuchFieldException {
        assertTrue(ehFinal(Posicao.class, "linha"));
        assertTrue(ehFinal(Posicao.class, "coluna"));
        assertTrue(ehFinal(Peca.class, "nome"));
        assertTrue(ehFinal(Peca.class, "cor"));
        assertTrue(ehFinal(Tabuleiro.class, "casas"));
    }

    @Test
    void limite_aPecaMudaDeCasaMasNaoPorFora() throws NoSuchMethodException {
        assertFalse(ehFinalSemErro(Peca.class, "posicao"));
        assertFalse(ehFinalSemErro(Peca.class, "capturada"));
        int irPara = Peca.class.getDeclaredMethod("irPara", Posicao.class).getModifiers();
        int capturar = Peca.class.getDeclaredMethod("serCapturada").getModifiers();
        assertFalse(Modifier.isPublic(irPara) || Modifier.isPrivate(irPara), "irPara é só do pacote");
        assertFalse(Modifier.isPublic(capturar) || Modifier.isPrivate(capturar), "serCapturada é só do pacote");
    }

    @Test
    void invalido_naoHaSetters() {
        for (Class<?> classe : new Class<?>[] {Posicao.class, Peca.class, Tabuleiro.class}) {
            for (var m : classe.getDeclaredMethods()) {
                assertFalse(m.getName().startsWith("set"),
                        classe.getSimpleName() + "." + m.getName() + ": a aula não tem setters");
            }
        }
    }

    private static boolean ehFinalSemErro(Class<?> classe, String atributo) {
        try {
            return ehFinal(classe, atributo);
        } catch (NoSuchFieldException e) {
            throw new AssertionError("falta o atributo " + atributo);
        }
    }
}
