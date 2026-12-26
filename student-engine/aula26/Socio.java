package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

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
