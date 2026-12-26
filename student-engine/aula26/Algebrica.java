package aula26;

import java.util.ArrayList;
import java.util.List;

/**
 * A notação algébrica completa, a das planilhas de torneio: "Cbd2", "exd6", "a8=D+", "Dxf7#".
 * Escreve e lê. Só pergunta à Partida: nenhuma classe do jogo precisou saber que ela existe.
 */
public final class Algebrica {

    private Algebrica() {
        // só métodos static
    }

    /**
     * O texto de um lance que vale agora.
     *
     * @throws LanceIlegalException se o lance não vale
     */
    public static String escrever(Partida partida, Lance lance) {
        List<Lance> validos = partida.lancesValidos();
        if (!validos.contains(lance)) {
            throw new LanceIlegalException(lance, "não está entre os lances válidos");
        }
        return escrever(partida.tabuleiro(), lance, validos);
    }

    /**
     * O lance que tem este texto. O x, o + e o # podem faltar; o zero vale como a letra O.
     *
     * @throws IllegalArgumentException se nenhum lance se escreve assim agora
     */
    public static Lance ler(Partida partida, String texto) {
        List<Lance> validos = partida.lancesValidos();
        Tabuleiro tabuleiro = partida.tabuleiro();
        String procurado = enxugar(texto);
        return validos.stream()
                .filter(lance -> enxugar(escrever(tabuleiro, lance, validos)).equals(procurado))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("nenhum lance válido é " + texto));
    }

    /** Os textos dos lances de uma partida, do começo até agora. Ela não muda. */
    public static List<String> lances(Partida partida) {
        Partida outra = partida.doComeco();
        List<String> textos = new ArrayList<>();
        for (Lance lance : partida.historico()) {
            textos.add(escrever(outra, lance));
            outra.jogar(lance);
        }
        return textos;
    }

    private static String enxugar(String texto) {
        return texto == null ? "" : texto.strip().replace('0', 'O').replaceAll("[x+#!?]", "");
    }

    private static String escrever(Tabuleiro tabuleiro, Lance lance, List<Lance> validos) {
        return corpo(tabuleiro, lance, validos) + fim(tabuleiro, lance);
    }

    private static String corpo(Tabuleiro tabuleiro, Lance lance, List<Lance> validos) {
        Peca peca = tabuleiro.pecaEm(lance.origem());
        if (tabuleiro.ehRoque(lance)) {
            return lance.destino().coluna() > lance.origem().coluna() ? "O-O" : "O-O-O";
        }
        String texto = peca.notacao(lance.destino(), tabuleiro.vitima(lance).isPresent());
        if (peca.getTipo() == TipoPeca.PEAO) {
            return texto + (lance.promocao() == null ? "" : "=" + lance.promocao().getLetra());
        }
        return texto.charAt(0) + duvida(tabuleiro, lance, validos) + texto.substring(1);
    }

    /** O que separa duas peças iguais que vão à mesma casa: a coluna, a fileira ou as duas. */
    private static String duvida(Tabuleiro tabuleiro, Lance lance, List<Lance> validos) {
        Posicao origem = lance.origem();
        TipoPeca tipo = tabuleiro.pecaEm(origem).getTipo();
        List<Posicao> outras = validos.stream()
                .filter(outro -> outro.destino().equals(lance.destino()))
                .map(Lance::origem)
                .filter(casa -> !casa.equals(origem) && tabuleiro.pecaEm(casa).getTipo() == tipo)
                .toList();
        if (outras.isEmpty()) return "";
        String casa = origem.toString();
        if (outras.stream().noneMatch(outra -> outra.coluna() == origem.coluna())) {
            return casa.substring(0, 1);
        }
        if (outras.stream().noneMatch(outra -> outra.linha() == origem.linha())) {
            return casa.substring(1);
        }
        return casa;
    }

    /** "+" no xeque, "#" no mate, nada no resto. Joga numa cópia para ver. */
    private static String fim(Tabuleiro tabuleiro, Lance lance) {
        Tabuleiro depois = tabuleiro.copiar();
        Cor adversaria = tabuleiro.pecaEm(lance.origem()).getCor().adversaria();
        depois.mover(lance);
        if (!depois.estaEmXeque(adversaria)) return "";
        boolean temSaida = depois.pecas(adversaria).stream()
                .anyMatch(peca -> !depois.lancesDe(peca.getPosicao()).isEmpty());
        return temSaida ? "+" : "#";
    }
}
