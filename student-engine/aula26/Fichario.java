package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** As súmulas do clube, em arquivos de texto: os lances em coordenadas, um par por linha. */
public final class Fichario {

    private Fichario() {
    }

    /**
     * Grava os lances da partida, o das brancas e o das pretas na mesma linha. Se o arquivo
     * já existe, é substituído.
     *
     * @throws IOException se não dá para criar ou escrever o arquivo
     */
    public static void gravar(Partida partida, String nome) throws IOException {
        try (BufferedWriter saida = Files.newBufferedWriter(Path.of(nome))) {
            int i = 0;
            for (Lance lance : partida.historico()) {
                saida.write(lance.toString());
                saida.write(i % 2 == 0 ? " " : "\n");
                i++;
            }
        }                                            // fecha aqui, com erro ou sem erro
    }

    /**
     * Os lances escritos no arquivo, em ordem, ainda como texto.
     *
     * @throws IOException se o arquivo não existe ou não pode ser lido
     */
    public static List<String> ler(String nome) throws IOException {
        String texto = Files.readString(Path.of(nome)).strip();
        return texto.isEmpty() ? List.of() : List.of(texto.split("\\s+"));
    }

    /**
     * Joga os lances da súmula na partida. Para no primeiro que não vale: a partida fica
     * com os lances de antes dele.
     *
     * @throws SumulaInvalidaException com o número do lance; a causa é a recusa original
     */
    public static void reproduzir(Partida partida, List<String> lances)
            throws SumulaInvalidaException {
        for (int i = 0; i < lances.size(); i++) {
            try {
                partida.jogar(lances.get(i));
            } catch (IllegalArgumentException | LanceIlegalException e) {
                throw new SumulaInvalidaException(i + 1, e);
            }
        }
    }
}
