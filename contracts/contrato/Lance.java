package contrato;

/**
 * Um lance em coordenadas: origem, destino e, só na promoção, a peça escolhida.
 * O roque é o lance do rei: e1g1 (O-O) ou e1c1 (O-O-O). O en passant é o lance do peão.
 * A notação algébrica ("Cf3") depende da posição, por isso fica no Motor.
 */
public record Lance(Posicao origem, Posicao destino, TipoPeca promocao) {

    public Lance {
        if (origem == null || destino == null || origem.equals(destino)) {
            throw new IllegalArgumentException("lance precisa de origem e destino diferentes");
        }
        if (promocao == TipoPeca.REI || promocao == TipoPeca.PEAO) {
            throw new IllegalArgumentException("promoção só para D, T, B ou C");
        }
    }

    public Lance(Posicao origem, Posicao destino) {
        this(origem, destino, null);
    }

    /** "e2e4", "e2-e4" ou "e7e8=D" (forma de coordenadas, sem depender da posição). */
    public static Lance de(String texto) {
        if (texto == null) {
            throw new IllegalArgumentException("lance vazio");
        }
        String t = texto.trim().replace("-", "");
        if (t.length() != 4 && !(t.length() == 6 && t.charAt(4) == '=')) {
            throw new IllegalArgumentException("lance malformado: " + texto);
        }
        TipoPeca promocao = null;
        if (t.length() == 6) {
            String letra = t.substring(5);
            for (TipoPeca tipo : TipoPeca.values()) {
                if (!tipo.getLetra().isEmpty() && tipo.getLetra().equals(letra)) {
                    promocao = tipo;
                }
            }
            if (promocao == null) {
                throw new IllegalArgumentException("peça de promoção desconhecida: " + letra);
            }
        }
        return new Lance(Posicao.de(t.substring(0, 2)), Posicao.de(t.substring(2, 4)), promocao);
    }

    @Override
    public String toString() {
        return origem + "" + destino + (promocao == null ? "" : "=" + promocao.getLetra());
    }
}
