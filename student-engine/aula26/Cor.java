package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

/**
 * As duas cores do xadrez. No lugar das Strings "brancas" e "pretas" da aula 7:
 * só existem estes dois objetos, e um nome errado não compila.
 */
public enum Cor {
    BRANCAS, PRETAS;

    /** A cor de quem joga depois: as brancas passam a vez às pretas, e as pretas às brancas. */
    public Cor adversaria() {
        return this == BRANCAS ? PRETAS : BRANCAS;
    }

    /** "brancas" e "pretas", como na frase "Torre das brancas em a1". O name() continua "BRANCAS". */
    @Override
    public String toString() {
        return name().toLowerCase();
    }

    /** O texto digitado vira a cor: "brancas", "Brancas" ou "BRANCAS". Recusa o resto. */
    public static Cor de(String texto) {
        if (texto != null) {
            for (Cor cor : values()) {
                if (cor.name().equalsIgnoreCase(texto.trim())) {
                    return cor;
                }
            }
        }
        throw new IllegalArgumentException(
                "cor inválida: " + texto + " (use brancas ou pretas)");
    }
}
