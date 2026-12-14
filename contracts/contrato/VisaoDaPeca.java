package contrato;

/** O que a tela e a IA podem saber de uma peça, sem conhecer as classes do aluno. */
public record VisaoDaPeca(TipoPeca tipo, Cor cor) {

    /** Letra da notação: maiúscula para as brancas, minúscula para as pretas; peão é "P"/"p". */
    public String letra() {
        String l = tipo == TipoPeca.PEAO ? "P" : tipo.getLetra();
        return cor == Cor.BRANCAS ? l : l.toLowerCase();
    }
}
