package aula17;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 17: gravar a partida, ler de volta e dizer onde a súmula está errada. */
class FicharioTest {

    static final String[] MATE = {"e2e4", "e7e5", "f1c4", "b8c6", "d1h5", "g8f6", "h5f7"};

    @TempDir
    Path pasta;

    private String arquivo(String nome) {
        return pasta.resolve(nome).toString();
    }

    @Test
    void normal_gravaUmParPorLinha() throws IOException {
        Fichario.gravar(LanceIlegalTest.depoisDe(MATE), arquivo("carla.txt"));
        assertEquals("e2e4 e7e5\nf1c4 b8c6\nd1h5 g8f6\nh5f7",
                Files.readString(pasta.resolve("carla.txt")).strip());
    }

    @Test
    void normal_oQueGravaELidoDeVolta() throws IOException, SumulaInvalidaException {
        Partida ida = LanceIlegalTest.depoisDe(MATE);
        Fichario.gravar(ida, arquivo("carla.txt"));
        Partida volta = LanceIlegalTest.nova();
        Fichario.reproduzir(volta, Fichario.ler(arquivo("carla.txt")));
        assertEquals(ida.historico(), volta.historico());
        assertEquals(ida.desenhar(), volta.desenhar());
    }

    @Test
    void limite_partidaSemLancesEArquivoSubstituido() throws IOException {
        Fichario.gravar(LanceIlegalTest.depoisDe(MATE), arquivo("mesa.txt"));
        Fichario.gravar(LanceIlegalTest.nova(), arquivo("mesa.txt"));
        assertEquals(List.of(), Fichario.ler(arquivo("mesa.txt")));
    }

    @Test
    void limite_partidaLongaInteira() throws IOException {
        Partida p = LanceIlegalTest.nova();
        for (int i = 0; i < 500; i++) {
            for (String lance : List.of("g1f3", "g8f6", "f3g1", "f6g8")) p.jogar(lance);
        }
        Fichario.gravar(p, arquivo("longa.txt"));
        assertEquals(2000, Fichario.ler(arquivo("longa.txt")).size());
    }

    @Test
    void invalido_fechaMesmoQuandoFalhaNoMeio() throws IOException {
        Partida defeituosa = new Partida(new Socio("Carla"), new Socio("Davi")) {
            @Override
            public List<Lance> historico() {
                return Arrays.asList(Lance.de("e2e4"), null);
            }
        };
        assertThrows(NullPointerException.class, () -> Fichario.gravar(defeituosa, arquivo("meia.txt")));
        assertEquals(List.of("e2e4"), Fichario.ler(arquivo("meia.txt")), "o que já foi escrito chega ao arquivo");
    }

    @Test
    void invalido_lanceIlegalNaSumula() {
        Partida p = LanceIlegalTest.nova();
        SumulaInvalidaException e = assertThrows(SumulaInvalidaException.class,
                () -> Fichario.reproduzir(p, List.of("e2e4", "e7e5", "f1c5", "b8c6")));
        assertEquals(3, e.getNumero());
        assertEquals("súmula, 3º lance: lance ilegal f1c5: Bispo de f1 não chega a c5", e.getMessage());
        assertInstanceOf(LanceIlegalException.class, e.getCause());
        assertEquals("1. e4 e5", p.notacao(), "para no primeiro erro");
    }

    @Test
    void invalido_textoQueNaoELance() {
        SumulaInvalidaException e = assertThrows(SumulaInvalidaException.class,
                () -> Fichario.reproduzir(LanceIlegalTest.nova(), List.of("e2e4", "e7")));
        assertEquals(2, e.getNumero());
        assertEquals("súmula, 2º lance: lance malformado: e7", e.getMessage());
        assertInstanceOf(IllegalArgumentException.class, e.getCause());
    }

    @Test
    void invalido_quemAbreASumulaPrecisaDecidir() {
        assertFalse(RuntimeException.class.isAssignableFrom(SumulaInvalidaException.class), "verificada");
        assertTrue(RuntimeException.class.isAssignableFrom(LanceIlegalException.class), "não verificada");
    }

    @Test
    void invalido_pastaQueNaoExiste() {
        String nome = pasta.resolve("sumiu").resolve("carla.txt").toString();
        assertThrows(NoSuchFileException.class, () -> Fichario.gravar(LanceIlegalTest.nova(), nome));
        assertThrows(NoSuchFileException.class, () -> Fichario.ler(nome));
    }
}
