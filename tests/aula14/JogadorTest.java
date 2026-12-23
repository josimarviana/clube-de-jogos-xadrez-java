package aula14;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 14: o contrato Jogador e quem o assina. */
class JogadorTest {

    static Partida partida(String... lances) {
        Partida p = new Partida(new Socio("Ana"), new Socio("Davi"));
        for (String lance : lances) {
            assertTrue(p.jogar(lance), lance);
        }
        return p;
    }

    @Test
    void normal_oJogadorEhUmaInterfaceETresClassesAssinam() throws NoSuchMethodException {
        assertTrue(Jogador.class.isInterface(), "public interface Jogador");
        Method escolher = Jogador.class.getMethod("escolherLance", Partida.class);
        assertTrue(Modifier.isAbstract(escolher.getModifiers()), "o escolherLance não tem corpo");
        assertTrue(Jogador.class.getMethod("getNome").isDefault(), "o getNome é default");
        for (Class<?> c : List.of(Pessoa.class, JogadorQueSorteia.class, JogadorGuloso.class)) {
            assertTrue(Jogador.class.isAssignableFrom(c), c.getSimpleName() + " implements Jogador");
            assertEquals(Object.class, c.getSuperclass(), c.getSimpleName() + " não herda de ninguém");
        }
    }

    @Test
    void normal_oSorteioEhValidoESeRepeteComAMesmaSemente() {
        Partida p = partida("e2e4", "e7e5");
        for (long semente = 0; semente < 50; semente++) {
            Lance lance = new JogadorQueSorteia(semente).escolherLance(p.copiar());
            assertTrue(p.lancesValidos().contains(lance), semente + ": " + lance);
            assertEquals(lance, new JogadorQueSorteia(semente).escolherLance(p.copiar()));
        }
    }

    @Test
    void normal_oGulosoTomaAPecaMaisValiosa() {
        // depois de 1. e4 d5 2. exd5 Dxd5 3. Cc3 Bh3, as brancas tomam a dama (9) ou o bispo (3)
        Partida p = partida("e2e4", "d7d5", "e4d5", "d8d5", "b1c3", "c8h3");
        assertEquals(Lance.de("c3d5"), new JogadorGuloso().escolherLance(p.copiar()));
    }

    @Test
    void limite_semCapturaOGulosoFicaComOPrimeiroDaOrdemNatural() {
        assertEquals(Lance.de("a2a3"), new JogadorGuloso().escolherLance(partida()));
    }

    @Test
    void limite_oNomePadraoEOsNomesEscritos() {
        assertEquals("JogadorGuloso", new JogadorGuloso().getNome(), "o default: o nome da classe");
        assertEquals("Sorteio 7", new JogadorQueSorteia(7).getNome());
        assertEquals("Davi", new Pessoa(new Socio("Davi"), new Scanner("")).getNome());
    }

    @Test
    void invalido_aPessoaRepeteAteUmLanceValidoOuAteAcabarAEntrada() {
        Pessoa davi = new Pessoa(new Socio("Davi"), new Scanner("e2e5 xadrez e2e4 d2d4"));
        assertEquals(Lance.de("e2e4"), davi.escolherLance(partida()), "pula o e2e5 e o texto solto");
        assertEquals(Lance.de("d2d4"), davi.escolherLance(partida()));
        assertThrows(IllegalStateException.class, () -> davi.escolherLance(partida()), "acabou a entrada");
        assertThrows(IllegalArgumentException.class, () -> new Pessoa(null, new Scanner("")));
    }
}
