package aula23;

// Igual à classe da aula 22. O que a aula 23 traz está na Partida, na Sumula, nas Repeticoes, no Telao e nas regras de empate.

/**
 * Um sócio do clube. Ele existe antes da partida e continua depois dela, e o mesmo
 * sócio pode estar em várias partidas ao mesmo tempo: a Partida só o conhece (agregação).
 */
public record Socio(String nome) {
    public Socio {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("o sócio precisa de um nome");
        }
        nome = nome.strip();
    }

    @Override
    public String toString() {
        return nome;
    }
}
