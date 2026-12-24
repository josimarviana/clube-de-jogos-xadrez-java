package aula17;

// Igual à classe da aula 16. As novidades da aula 17 estão nas duas exceções, em Posicao, Tabuleiro, Partida, Pessoa, Mesa e Fichario.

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
