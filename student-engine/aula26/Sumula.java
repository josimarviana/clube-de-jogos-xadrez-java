package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * O que já foi jogado, em ordem, e o texto disso. Muda quando muda o jeito de anotar.
 * Não sabe se um lance vale: quem anota é a partida, depois que o tabuleiro aceitou.
 */
public class Sumula {
    /** Uma linha da súmula. Há progresso quando um peão anda ou uma peça é capturada. */
    private record Jogada(Lance lance, String texto, boolean progresso) {
    }

    private final Cor primeiraVez;
    private final List<Jogada> jogadas = new ArrayList<>();

    public Sumula(Cor primeiraVez) {
        this.primeiraVez = primeiraVez;
    }

    void anotar(Lance lance, String texto, boolean progresso) {
        jogadas.add(new Jogada(lance, texto, progresso));
    }

    /** Apaga a última linha e devolve o lance dela. */
    Lance apagarUltima() {
        return jogadas.removeLast().lance();
    }

    public int tamanho() {
        return jogadas.size();
    }

    /** Os lances em ordem, numa lista que não aceita mudanças. */
    public List<Lance> lances() {
        return jogadas.stream().map(Jogada::lance).toList();
    }

    /** O último lance; vazio se ninguém jogou. */
    public Optional<Lance> ultimo() {
        return jogadas.isEmpty() ? Optional.empty() : Optional.of(jogadas.getLast().lance());
    }

    /** Quantos lances seguidos, das duas cores, sem captura e sem peão andar. */
    public int semProgresso() {
        int total = 0;
        for (Jogada jogada : jogadas.reversed()) {
            if (jogada.progresso()) break;
            total++;
        }
        return total;
    }

    /** O número do lance que vem agora: cada um vale para as brancas e para as pretas. */
    public int numeroDoLance() {
        return (jogadas.size() + deslocamento()) / 2 + 1;
    }

    /** 1 se as pretas começaram: falta o lance das brancas no número 1. */
    private int deslocamento() {
        return primeiraVez == Cor.BRANCAS ? 0 : 1;
    }

    /**
     * Os lances numerados, dois por número, na notação algébrica: "1. e4 e5 2. Cf3".
     * Se as pretas começaram, "1... e5 2. Cf3".
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        int meio = deslocamento();
        for (Jogada jogada : jogadas) {
            if (!sb.isEmpty()) sb.append(' ');
            if (meio % 2 == 0) {
                sb.append(meio / 2 + 1).append(". ");
            } else if (sb.isEmpty()) {
                sb.append("1... ");
            }
            sb.append(jogada.texto());
            meio++;
        }
        return sb.toString();
    }
}
