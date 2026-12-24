package aula16;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** As súmulas do clube, em arquivos de texto: os lances em coordenadas, separados por espaço ou linha. */
public final class Fichario {

    private Fichario() {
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
     * @throws IllegalArgumentException com o número do lance; a causa é a recusa original
     */
    public static void reproduzir(Partida partida, List<String> lances) {
        for (int i = 0; i < lances.size(); i++) {
            try {
                partida.jogar(lances.get(i));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "súmula, " + (i + 1) + "º lance: " + e.getMessage(), e);
            }
        }
    }
}
