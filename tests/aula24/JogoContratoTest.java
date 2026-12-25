package aula24;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Aula 24: o que todo Jogo promete. A classe é abstrata e não sabe qual jogo está testando:
 * cada subclasse entrega o seu, e todos têm de passar nos mesmos testes.
 */
abstract class JogoContratoTest {

    /** Um jogo novo, em andamento, com pelo menos dois lances pela frente. */
    protected abstract Jogo jogo();

    @Test
    void normal_jogarPassaAVez() {
        Jogo jogo = jogo();
        Cor antes = jogo.getVez();
        jogo.jogar(jogo.lancesValidos().getFirst());
        assertEquals(antes.adversaria(), jogo.getVez());
    }

    @Test
    void normal_umLanceUmDesfazer() {
        Jogo jogo = jogo();
        Cor vez = jogo.getVez();
        List<Lance> lances = jogo.lancesValidos();

        jogo.jogar(lances.getFirst());

        assertEquals(Optional.of(lances.getFirst()), jogo.desfazer(), "devolve o lance que voltou");
        assertEquals(vez, jogo.getVez());
        assertEquals(lances, jogo.lancesValidos());
        assertEquals(Optional.empty(), jogo.desfazer(), "era um lance só");
    }

    @Test
    void normal_todoLanceValidoEhAceito() {
        Jogo jogo = jogo();
        for (Lance lance : jogo.lancesValidos()) {
            jogo.jogar(lance);
            assertEquals(Optional.of(lance), jogo.desfazer());
        }
    }

    @Test
    void limite_semLancesDesfazerRespondeVazio() {
        assertEquals(Optional.empty(), jogo().desfazer());
    }
}
