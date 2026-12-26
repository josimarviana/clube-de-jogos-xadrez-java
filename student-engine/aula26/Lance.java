package aula26;

/**
 * Um lance em coordenadas: de onde a peça sai, para onde vai e, só na promoção, a peça que o
 * peão vira (null nos outros lances). O roque é o lance do rei; o en passant, o do peão.
 */
public record Lance(Posicao origem, Posicao destino, TipoPeca promocao) implements Comparable<Lance> {

    public Lance {
        if (origem == null || destino == null) {
            throw new IllegalArgumentException("o lance precisa de origem e destino");
        }
        if (origem.equals(destino)) {
            throw new IllegalArgumentException(
                    "a peça não sai do lugar: " + origem + origem);
        }
        if (promocao == TipoPeca.REI || promocao == TipoPeca.PEAO) {
            throw new IllegalArgumentException("o peão vira dama, torre, bispo ou cavalo");
        }
    }

    /** Um lance sem promoção: quase todos. */
    public Lance(Posicao origem, Posicao destino) {
        this(origem, destino, null);
    }

    /** "e2e4", "e2-e4" ou, na promoção, "e7e8=D". */
    public static Lance de(String texto) {
        if (texto == null) {
            throw new IllegalArgumentException("lance vazio");
        }
        String t = texto.replace("-", "");
        boolean promove = t.length() == 6 && t.charAt(4) == '=';
        if (t.length() != 4 && !promove) {
            throw new IllegalArgumentException("lance malformado: " + texto);
        }
        return new Lance(Posicao.de(t.substring(0, 2)), Posicao.de(t.substring(2, 4)),
                promove ? tipo(t.substring(5)) : null);
    }

    private static TipoPeca tipo(String letra) {
        for (TipoPeca tipo : TipoPeca.values()) {
            if (!letra.isEmpty() && tipo.getLetra().equals(letra)) return tipo;
        }
        throw new IllegalArgumentException("peça desconhecida na promoção: " + letra);
    }

    /** A ordem natural dos lances: a do texto, "a2a3" antes de "b1c3" e de "e2e4". */
    @Override
    public int compareTo(Lance outro) {
        return toString().compareTo(outro.toString());
    }

    /** A forma de coordenadas: "e2e4", "e7e8=D". */
    @Override
    public String toString() {
        return "" + origem + destino + (promocao == null ? "" : "=" + promocao.getLetra());
    }
}
