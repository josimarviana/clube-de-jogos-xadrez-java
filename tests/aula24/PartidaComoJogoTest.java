package aula24;

/** A Partida cumpre as promessas do Jogo. */
class PartidaComoJogoTest extends JogoContratoTest {

    @Override
    protected Jogo jogo() {
        return new Partida(new Socio("Carla"), new Socio("Davi"));
    }
}
