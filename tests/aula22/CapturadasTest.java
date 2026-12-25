package aula22;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 22: ver as capturadas em outra ordem, contar por tipo, e não mexer na lista da partida. */
class CapturadasTest {

    private Partida partida;

    @BeforeEach
    void asBrancasTomamADama() {
        partida = new Partida(new Socio("Carla"), new Socio("Davi"));
        for (String lance : "e2e4 d7d5 e4d5 d8d5 b1c3 d5d2 c1d2".split(" ")) partida.jogar(lance);
    }

    @Test
    void normal_asDasPretasDaMaisValiosaAMenos() {
        assertEquals(List.of("Dama das pretas em d2 (capturada)", "Peão das pretas em d5 (capturada)"),
                textos(partida.capturadasPorValor(Cor.PRETAS)));
    }

    @Test
    void normal_asDasBrancas() {
        assertEquals(List.of("Peão das brancas em d5 (capturada)", "Peão das brancas em d2 (capturada)"),
                textos(partida.capturadasPorValor(Cor.BRANCAS)), "valor igual: a ordem em que saíram");
    }

    @Test
    void limite_verEmOrdemNaoMudaAListaDaPartida() {
        List<Peca> antes = partida.capturadas();
        partida.capturadasPorValor(Cor.PRETAS);
        partida.contarPerdidas(Cor.PRETAS);
        partida.perdidas(Cor.PRETAS);
        assertEquals(antes, partida.capturadas());
    }

    @Test
    void limite_verEDepoisDesfazerDevolveADama() {
        partida.capturadasPorValor(Cor.PRETAS);
        partida.desfazer();
        assertEquals(List.of(TipoPeca.PEAO), partida.perdidas(Cor.PRETAS));
        partida.jogar("d1d2");
        assertEquals(List.of(TipoPeca.DAMA, TipoPeca.PEAO), partida.perdidas(Cor.PRETAS), "uma dama só");
    }

    @Test
    void invalido_aListaDevolvidaNaoAceitaMudanca() {
        List<Peca> lista = partida.capturadasPorValor(Cor.PRETAS);
        assertThrows(UnsupportedOperationException.class, () -> lista.remove(0));
    }

    @Test
    void normal_contarPorTipo() {
        assertEquals(Map.of(TipoPeca.PEAO, 2L), partida.contarPerdidas(Cor.BRANCAS));
        assertEquals("{DAMA=1, PEAO=1}", partida.contarPerdidas(Cor.PRETAS).toString(), "na ordem do enum");
    }

    @Test
    void limite_semCapturasTudoVemVazio() {
        Partida nova = new Partida(new Socio("Ana"), new Socio("Davi"));
        assertEquals(List.of(), nova.capturadasPorValor(Cor.BRANCAS));
        assertEquals(Map.of(), nova.contarPerdidas(Cor.PRETAS));
        assertEquals(List.of(), nova.perdidas(Cor.PRETAS));
    }

    private static List<String> textos(List<Peca> pecas) {
        return pecas.stream().map(Peca::toString).toList();
    }
}
