package aula08;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 8: a Peca e o Tabuleiro com a Cor e o TipoPeca, as constantes e a classe utilitária. */
class TabuleiroTest {

    @Test
    void normal_posicaoInicialEMaterial() {
        Tabuleiro t = Tabuleiro.posicaoInicial();
        assertEquals(16, t.contarPecas(Cor.BRANCAS));
        assertEquals(16, t.contarPecas(Cor.PRETAS));
        assertEquals(39, t.material(Cor.BRANCAS));
        assertEquals(39, t.material(Cor.PRETAS));
        assertEquals("Dama das brancas em d1", t.pecaEm("d1").toString());
        assertTrue(t.toString().startsWith("8 t c b d r b c t\n"), t.toString());
        assertTrue(t.toString().endsWith("1 T C B D R B C T\n  a b c d e f g h"), t.toString());
        assertTrue(t.mover("e2e4"));
        assertTrue(t.mover("d7d5"));
        assertTrue(t.mover("e4d5"), "o peão branco captura o preto");
        assertEquals(38, t.material(Cor.PRETAS));
        assertEquals(15, t.contarPecas(Cor.PRETAS));
    }

    @Test
    void limite_oFinalDaElisa() {
        Tabuleiro t = new Tabuleiro();
        t.colocar(new Peca(TipoPeca.REI, Cor.BRANCAS, "e1"));
        t.colocar(new Peca(TipoPeca.DAMA, Cor.de("Brancas"), "d1"));
        t.colocar(new Peca(TipoPeca.REI, Cor.PRETAS, "e8"));
        assertEquals(2, t.contarPecas(Cor.BRANCAS), "a dama do Fábio conta entre as brancas");
        assertEquals('D', t.pecaEm("d1").simbolo());
        assertFalse(t.mover("d1e8"), "o rei não é capturado");
        assertEquals(1, t.contarPecas(Cor.PRETAS));
        assertEquals(9, t.material(Cor.BRANCAS));
        assertEquals(0, t.material(Cor.PRETAS), "só o rei, que vale 0");
        assertEquals("h1", new Posicao(Tabuleiro.TAMANHO - 1, Tabuleiro.TAMANHO - 1).toString());
    }

    @Test
    void invalido_pecaSemTipoOuSemCor() {
        assertEquals("a peça precisa de um tipo", assertThrows(IllegalArgumentException.class,
                () -> new Peca(null, Cor.BRANCAS, "e1")).getMessage());
        assertEquals("a peça precisa de uma cor", assertThrows(IllegalArgumentException.class,
                () -> new Peca(TipoPeca.REI, null, "e1")).getMessage());
        assertThrows(IllegalArgumentException.class, () -> new Posicao(Tabuleiro.TAMANHO, 0));
        assertThrows(IllegalArgumentException.class, () -> Posicao.de("i1"));
        Tabuleiro t = Tabuleiro.posicaoInicial();
        assertFalse(t.mover("f1e2"), "peça da mesma cor no destino");
        assertEquals(39, t.material(Cor.BRANCAS));
    }

    @Test
    void normal_constantesEClasseUtilitaria() throws Exception {
        Field tamanho = Tabuleiro.class.getField("TAMANHO");
        int m = tamanho.getModifiers();
        assertTrue(Modifier.isPublic(m) && Modifier.isStatic(m) && Modifier.isFinal(m), "public static final");
        assertEquals(8, tamanho.getInt(null));

        assertTrue(Modifier.isFinal(Notacao.class.getModifiers()), "ninguém estende a Notacao");
        for (Constructor<?> c : Notacao.class.getDeclaredConstructors()) {
            assertTrue(Modifier.isPrivate(c.getModifiers()), "ninguém cria uma Notacao");
        }
        for (Method metodo : Notacao.class.getDeclaredMethods()) {
            assertTrue(Modifier.isStatic(metodo.getModifiers()), metodo.getName() + " é static");
        }
        assertEquals("e4", Notacao.casa(4, 4));
        assertEquals(0, Notacao.linha('8'));
        assertEquals(7, Notacao.coluna('h'));
        assertTrue(Cor.class.isEnum() && TipoPeca.class.isEnum());
    }
}
