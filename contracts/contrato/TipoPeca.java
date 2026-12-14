package contrato;

/** Os seis tipos de peça, com a letra da notação em português (peão não tem letra). */
public enum TipoPeca {
    REI("R"), DAMA("D"), TORRE("T"), BISPO("B"), CAVALO("C"), PEAO("");

    private final String letra;

    TipoPeca(String letra) {
        this.letra = letra;
    }

    public String getLetra() {
        return letra;
    }
}
