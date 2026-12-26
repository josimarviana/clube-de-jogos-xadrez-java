package aula25;

import aula24.Socio;

import java.util.List;
import java.util.Optional;

/** Os confrontos que acontecem ao mesmo tempo, e quem folga quando o número é ímpar. */
public final class Rodada {
    private final int numero;
    private final List<Confronto> confrontos;
    private final Socio folga;                       // null se ninguém folga

    Rodada(int numero, List<Confronto> confrontos, Socio folga) {
        this.numero = numero;
        this.confrontos = List.copyOf(confrontos);
        this.folga = folga;
    }

    public int numero() {
        return numero;
    }

    public List<Confronto> confrontos() {
        return confrontos;
    }

    public Optional<Socio> folga() {
        return Optional.ofNullable(folga);
    }

    public boolean terminou() {
        return confrontos.stream().allMatch(Confronto::terminou);
    }
}
