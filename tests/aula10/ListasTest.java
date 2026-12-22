package aula10;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 10: as listas da Partida, conferidas por reflexão. */
class ListasTest {

    @Test
    void osAtributosSaoListasDeclaradasPelaInterface() throws Exception {
        for (String nome : new String[] {"lances", "capturadas"}) {
            Field f = Partida.class.getDeclaredField(nome);
            assertEquals(List.class, f.getType(), nome + " é declarado como List");
        }
    }

    @Test
    void asListasSaoPrivadasEFinais() throws Exception {
        for (String nome : new String[] {"tabuleiro", "lances", "capturadas"}) {
            Field f = Partida.class.getDeclaredField(nome);
            assertTrue(Modifier.isPrivate(f.getModifiers()), nome + " é private");
            assertTrue(Modifier.isFinal(f.getModifiers()), nome + " é final");
        }
    }

    @Test
    void nenhumArrayNemLimite() {
        for (Field f : Partida.class.getDeclaredFields()) {
            assertFalse(f.getType().isArray(), f.getName() + " ainda é um array");
            assertNotEquals("MAX_LANCES", f.getName(), "a lista não precisa de limite");
        }
    }

    @Test
    void osMetodosDevolvemList() throws Exception {
        assertEquals(List.class, Partida.class.getMethod("historico").getReturnType());
        assertEquals(List.class, Partida.class.getMethod("capturadas").getReturnType());
        assertEquals(List.class, Partida.class.getMethod("perdidas", Cor.class).getReturnType());
    }
}
