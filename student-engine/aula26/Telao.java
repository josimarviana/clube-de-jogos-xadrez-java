package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * O que a Carla quer ver no telão. Muda quando ela pede. Só consulta a partida, e por isso
 * nenhuma mudança aqui estraga um lance, um empate ou a súmula.
 */
public class Telao {
    private final Partida partida;

    public Telao(Partida partida) {
        if (partida == null) {
            throw new IllegalArgumentException("o telão precisa de uma partida");
        }
        this.partida = partida;
    }

    /** O placar de material: "brancas 39 x 30 pretas (+9)". O sinal é da conta das brancas. */
    public String placar() {
        int b = partida.material(Cor.BRANCAS);
        int p = partida.material(Cor.PRETAS);
        return "brancas %d x %d pretas (%+d)".formatted(b, p, b - p);
    }

    /** As peças que a cor perdeu, da mais valiosa à menos. A lista da partida não muda. */
    public List<Peca> capturadasPorValor(Cor cor) {
        return partida.capturadas().stream()
                .filter(peca -> peca.ehDaCor(cor))
                .sorted(Peca.POR_VALOR)
                .toList();
    }

    /** Quantas peças de cada tipo a cor perdeu, na ordem do enum. Só os tipos que saíram. */
    public Map<TipoPeca, Long> contarPerdidas(Cor cor) {
        return partida.capturadas().stream()
                .filter(peca -> peca.ehDaCor(cor))
                .collect(Collectors.groupingBy(Peca::getTipo,
                        () -> new EnumMap<>(TipoPeca.class), Collectors.counting()));
    }

    /** Os tipos das peças que a cor perdeu, da mais forte à mais fraca (a ordem do enum). */
    public List<TipoPeca> perdidas(Cor cor) {
        return partida.capturadas().stream()
                .filter(peca -> peca.ehDaCor(cor))
                .map(Peca::getTipo)
                .sorted()
                .toList();
    }

    /** As capturas possíveis agora, da mais valiosa à menos; no empate, a ordem do Lance. */
    public List<Lance> capturasPossiveis() {
        return partida.lancesValidos(lance -> partida.valorDaCaptura(lance) > 0).stream()
                .sorted(Comparator.comparingInt(partida::valorDaCaptura).reversed())
                .toList();
    }

    /** O FEN de seis campos, para colar em outro programa de xadrez. */
    public String fen() {
        return partida.paraFen() + " " + partida.semProgresso()
                + " " + partida.numeroDoLance();
    }
}
