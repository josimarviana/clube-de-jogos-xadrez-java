package aluno;

import java.util.List;

/** Aula 25: a primeira rodada do torneio do clube. */
public final class Pareamento {

    /** Um confronto. Quando pretas é null, quem está em brancas folga nesta rodada. */
    public record Confronto(String brancas, String pretas) {
        public boolean ehFolga() {
            return pretas == null;
        }
    }

    private Pareamento() {
    }

    /**
     * A primeira metade da lista enfrenta a segunda, na ordem: com A, B, C, D sai A x C e B x D.
     * Com número ímpar, o último da lista folga (e o confronto dele vem no fim).
     */
    public static List<Confronto> primeiraRodada(List<String> inscritos) {
        // aula 25: escreva aqui
        return List.of();
    }
}
