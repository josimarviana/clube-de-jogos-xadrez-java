package aula13;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Aula 13: a classe abstrata e o método modelo, conferidos por reflexão. O que o compilador já
 * recusa (new Peca, uma subclasse sem alcanca) não chega a compilar; aqui se confere o desenho.
 */
class AbstrataTest {

    static final List<Class<? extends Peca>> SEIS =
            List.of(Rei.class, Dama.class, Torre.class, Bispo.class, Cavalo.class, Peao.class);

    static boolean declara(Class<?> classe, String metodo) {
        return List.of(classe.getDeclaredMethods()).stream().anyMatch(m -> m.getName().equals(metodo));
    }

    @Test
    void normal_aPecaEhAbstrataEOAlcancaTambem() throws NoSuchMethodException {
        assertTrue(Modifier.isAbstract(Peca.class.getModifiers()), "public abstract class Peca");
        Method alcanca = Peca.class.getDeclaredMethod("alcanca", Posicao.class);
        assertTrue(Modifier.isAbstract(alcanca.getModifiers()), "o alcanca da Peca não tem corpo");
        for (Constructor<?> c : Peca.class.getDeclaredConstructors()) {
            assertTrue(Modifier.isProtected(c.getModifiers()), "o construtor da Peca é só para as subclasses");
        }
    }

    @Test
    void normal_asSeisSaoConcretasEEscrevemOAlcanca() throws NoSuchMethodException {
        for (Class<? extends Peca> classe : SEIS) {
            assertEquals(Peca.class, classe.getSuperclass(), classe.getSimpleName());
            assertFalse(Modifier.isAbstract(classe.getModifiers()), classe.getSimpleName() + " é concreta");
            Method m = classe.getDeclaredMethod("alcanca", Posicao.class);
            assertFalse(Modifier.isAbstract(m.getModifiers()), classe.getSimpleName() + ".alcanca tem corpo");
        }
    }

    @Test
    void limite_osMetodosModeloSaoFinalEOsGanchosNao() throws NoSuchMethodException {
        Method casas = Peca.class.getDeclaredMethod("casasAlcancadas");
        Method notacao = Peca.class.getDeclaredMethod("notacao", Posicao.class, boolean.class);
        assertTrue(Modifier.isFinal(casas.getModifiers()), "casasAlcancadas é final");
        assertTrue(Modifier.isFinal(notacao.getModifiers()), "notacao é final");
        Method capturaEm = Peca.class.getDeclaredMethod("capturaEm", Posicao.class);
        Method prefixo = Peca.class.getDeclaredMethod("prefixo", boolean.class);
        assertFalse(Modifier.isFinal(capturaEm.getModifiers()), "o capturaEm é gancho: pode ser sobrescrito");
        assertFalse(Modifier.isFinal(prefixo.getModifiers()), "o prefixo é gancho: pode ser sobrescrito");
        assertTrue(Modifier.isProtected(prefixo.getModifiers()), "o prefixo é para as subclasses, não para quem usa a peça");
    }

    @Test
    void invalido_soOPeaoMexeNosGanchosEOTabuleiroNaoTemFabrica() {
        for (Class<? extends Peca> classe : SEIS) {
            assertEquals(classe == Peao.class, declara(classe, "prefixo"), classe.getSimpleName() + ".prefixo");
            assertEquals(classe == Peao.class, declara(classe, "capturaEm"), classe.getSimpleName() + ".capturaEm");
        }
        assertFalse(declara(Tabuleiro.class, "nova"), "a fábrica foi para a Peca");
    }
}
