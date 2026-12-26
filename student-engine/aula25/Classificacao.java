package aula25;

import aula24.Socio;

import java.util.Comparator;
import java.util.List;

/**
 * Quem está na frente. Muda quando muda o regulamento: os pontos e o desempate só estão
 * aqui. Não guarda nada: a cada pergunta, conta de novo os confrontos terminados.
 */
final class Classificacao {
    private static final double VITORIA = 1.0;
    private static final double EMPATE = 0.5;

    /** Mais pontos; no empate, mais vitórias; depois, a ordem alfabética. */
    private static final Comparator<Linha> ORDEM =
            Comparator.comparingDouble(Linha::pontos)
                    .thenComparingInt(Linha::vitorias).reversed()
                    .thenComparing(linha -> linha.socio().nome());

    private Classificacao() {
    }

    static List<Linha> de(List<Socio> inscritos, List<Rodada> rodadas) {
        List<Confronto> terminados = rodadas.stream()
                .flatMap(rodada -> rodada.confrontos().stream())
                .filter(Confronto::terminou)
                .toList();
        return inscritos.stream()
                .map(socio -> linha(socio, terminados))
                .sorted(ORDEM)
                .toList();
    }

    private static Linha linha(Socio socio, List<Confronto> terminados) {
        double pontos = 0;
        int vitorias = 0;
        int jogos = 0;
        for (Confronto confronto : terminados) {
            if (!confronto.tem(socio)) continue;
            jogos++;
            if (confronto.vencedor().isEmpty()) {
                pontos += EMPATE;
            } else if (confronto.vencedor().get().equals(socio)) {
                pontos += VITORIA;
                vitorias++;
            }
        }
        return new Linha(socio, pontos, vitorias, jogos);
    }
}
