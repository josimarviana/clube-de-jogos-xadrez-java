package aula22;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 22: a ordem das peças por um Comparator, e um Jogador escrito como lambda. */
class OrdemTest {

    private static Peca peca(TipoPeca tipo, String casa) {
        return Peca.nova(tipo, Cor.PRETAS, casa);
    }

    @Test
    void normal_daMaisValiosaAMenos() {
        List<Peca> pecas = new ArrayList<>(List.of(peca(TipoPeca.PEAO, "a7"),
                peca(TipoPeca.DAMA, "d8"), peca(TipoPeca.TORRE, "a8")));
        pecas.sort(Peca.POR_VALOR);
        assertEquals(List.of("d8", "a8", "a7"), casas(pecas));
    }

    @Test
    void limite_noEmpateDeValorOBispoVemAntesDoCavalo() {
        List<Peca> pecas = new ArrayList<>(List.of(peca(TipoPeca.CAVALO, "b8"),
                peca(TipoPeca.BISPO, "c8"), peca(TipoPeca.CAVALO, "g8"), peca(TipoPeca.BISPO, "f8")));
        pecas.sort(Peca.POR_VALOR);
        assertEquals(List.of("c8", "f8", "b8", "g8"), casas(pecas), "iguais ficam na ordem em que estavam");
    }

    @Test
    void limite_oReiValeZeroEFicaNoFim() {
        List<Peca> pecas = new ArrayList<>(List.of(peca(TipoPeca.REI, "e8"), peca(TipoPeca.PEAO, "a7")));
        pecas.sort(Peca.POR_VALOR);
        assertEquals(List.of("a7", "e8"), casas(pecas));
    }

    @Test
    void normal_aPecaDizOProprioValor() {
        assertEquals(9, peca(TipoPeca.DAMA, "d8").getValor());
        assertEquals(0, peca(TipoPeca.REI, "e8").getValor());
    }

    @Test
    void normal_umaLambdaEUmJogador() {
        Jogador ultimo = partida -> partida.lancesValidos().getLast();
        Partida p = new Partida(new Socio("Ana"), new Socio("Davi"));
        assertEquals(Lance.de("h2h4"), ultimo.escolherLance(p.copiar()));
    }

    @Test
    void normal_asMesmasPecasEmOutraOrdem() {
        List<Peca> pecas = new ArrayList<>(List.of(peca(TipoPeca.DAMA, "d8"), peca(TipoPeca.PEAO, "a7")));
        pecas.sort(Comparator.comparing(p -> p.getPosicao().toString()));
        assertEquals(List.of("a7", "d8"), casas(pecas));
    }

    private static List<String> casas(List<Peca> pecas) {
        return pecas.stream().map(p -> p.getPosicao().toString()).toList();
    }
}
