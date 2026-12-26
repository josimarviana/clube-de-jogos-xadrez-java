package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

/**
 * Os seis tipos de peça. Cada constante guarda a letra da notação em português
 * (o peão não tem letra), o nome e o valor em material (o rei não se troca, vale 0).
 */
public enum TipoPeca {
    REI("R", "Rei", 0),
    DAMA("D", "Dama", 9),
    TORRE("T", "Torre", 5),
    BISPO("B", "Bispo", 3),
    CAVALO("C", "Cavalo", 3),
    PEAO("", "Peão", 1);

    private final String letra;
    private final String nome;
    private final int valor;

    // O construtor de um enum é sempre privado: só as seis constantes acima existem.
    TipoPeca(String letra, String nome, int valor) {
        this.letra = letra;
        this.nome = nome;
        this.valor = valor;
    }

    public String getLetra() {
        return letra;
    }

    public String getNome() {
        return nome;
    }

    public int getValor() {
        return valor;
    }

    /** A letra do tabuleiro: maiúscula para as brancas, minúscula para as pretas; o peão é P. */
    public char simbolo(Cor cor) {
        char l = this == PEAO ? 'P' : letra.charAt(0);
        return cor == Cor.BRANCAS ? l : Character.toLowerCase(l);
    }

    /** Como a peça anda, em uma frase. O switch sobre o enum cobre os seis casos, sem default. */
    public String comoAnda() {
        return switch (this) {
            case REI -> "uma casa em qualquer direção";
            case DAMA -> "quantas casas quiser, em linha reta ou na diagonal";
            case TORRE -> "quantas casas quiser, em linha reta";
            case BISPO -> "quantas casas quiser, na diagonal";
            case CAVALO -> "em L, pulando as outras peças";
            case PEAO -> "uma casa para a frente, ou duas na primeira vez";
        };
    }

    /** "D" vira DAMA. Recusa a letra vazia (o peão) e as letras desconhecidas. */
    public static TipoPeca daLetra(String letra) {
        for (TipoPeca tipo : values()) {
            if (!tipo.letra.isEmpty() && tipo.letra.equals(letra)) {
                return tipo;
            }
        }
        throw new IllegalArgumentException("peça desconhecida: " + letra);
    }
}
