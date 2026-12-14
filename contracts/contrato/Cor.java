package contrato;

/** Cor das peças. As brancas começam. */
public enum Cor {
    BRANCAS, PRETAS;

    public Cor adversaria() {
        return this == BRANCAS ? PRETAS : BRANCAS;
    }
}
