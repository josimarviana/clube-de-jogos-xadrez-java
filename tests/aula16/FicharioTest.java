package aula16;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 16: ler a súmula de um arquivo (exceção verificada) e reproduzi-la (não verificada). */
class FicharioTest {

    static final List<String> CERTA = List.of("e2e4", "e7e5", "f1c4", "b8c6", "d1h5", "g8f6", "h5f7");
    static final List<String> ERRADA = List.of("e2e4", "e7e5", "f1c5", "b8c6", "d1h5", "g8f6", "h5f7");

    @TempDir
    Path pasta;

    @Test
    void normal_leEReproduzASumulaInteira() throws IOException {
        Path arquivo = Files.writeString(pasta.resolve("carla.txt"), "e2e4 e7e5\nf1c4 b8c6\nd1h5 g8f6\nh5f7\n");
        List<String> lances = Fichario.ler(arquivo.toString());
        assertEquals(CERTA, lances);
        Partida p = LanceRecusadoTest.nova();
        Fichario.reproduzir(p, lances);
        assertEquals("1. e4 e5 2. Bc4 Cc6 3. Dh5 Cf6 4. Dxf7", p.notacao());
    }

    @Test
    void invalido_dizQualLanceEGuardaACausa() {
        Partida p = LanceRecusadoTest.nova();
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> Fichario.reproduzir(p, ERRADA));
        assertEquals("súmula, 3º lance: lance ilegal f1c5: Bispo de f1 não chega a c5", e.getMessage());
        assertNotNull(e.getCause(), "a recusa original vai junto, como causa");
        assertEquals("lance ilegal f1c5: Bispo de f1 não chega a c5", e.getCause().getMessage());
    }

    @Test
    void invalido_paraNoPrimeiroErro() {
        Partida p = LanceRecusadoTest.nova();
        assertThrows(IllegalArgumentException.class, () -> Fichario.reproduzir(p, ERRADA));
        assertEquals("1. e4 e5", p.notacao(), "nada depois do lance errado foi jogado");
    }

    @Test
    void invalido_arquivoQueNaoExiste() {
        String nome = pasta.resolve("sumiu.txt").toString();
        assertThrows(NoSuchFileException.class, () -> Fichario.ler(nome));
    }

    @Test
    void limite_arquivoVazio() throws IOException {
        Path arquivo = Files.writeString(pasta.resolve("vazio.txt"), "  \n");
        assertEquals(List.of(), Fichario.ler(arquivo.toString()));
    }
}
