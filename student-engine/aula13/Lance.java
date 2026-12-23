package aula13;

// Igual ao record da aula 12. A novidade da aula 13 está na Peca, agora abstrata, no Peao e na Partida.

/**
 * Um lance em coordenadas: de onde a peça sai e para onde vai. Dois lances
 * com a mesma origem e o mesmo destino são iguais. A promoção (e7e8=D) entra
 * no Lance do contrato e no desafio desta aula, com o enum TipoPeca.
 */
public record Lance(Posicao origem, Posicao destino) {

    public Lance {
        if (origem == null || destino == null) {
            throw new IllegalArgumentException("o lance precisa de origem e destino");
        }
        if (origem.equals(destino)) {
            throw new IllegalArgumentException(
                    "a peça não sai do lugar: " + origem + origem);
        }
    }

    /** "e2e4" ou "e2-e4". */
    public static Lance de(String texto) {
        if (texto == null) {
            throw new IllegalArgumentException("lance vazio");
        }
        String t = texto.replace("-", "");
        if (t.length() != 4) {
            throw new IllegalArgumentException("lance malformado: " + texto);
        }
        return new Lance(Posicao.de(t.substring(0, 2)), Posicao.de(t.substring(2, 4)));
    }

    /** A forma de coordenadas: "e2e4". */
    @Override
    public String toString() {
        return "" + origem + destino;
    }
}
