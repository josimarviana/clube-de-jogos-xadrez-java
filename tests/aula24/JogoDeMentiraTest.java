package aula24;

import java.util.Map;

/** O jogo de mentira também cumpre: senão, um teste feito com ele não valeria nada. */
class JogoDeMentiraTest extends JogoContratoTest {

    @Override
    protected Jogo jogo() {
        return new JogoDeMentira(Map.of("aa", 1, "ab", 2, "ba", 3));
    }
}
