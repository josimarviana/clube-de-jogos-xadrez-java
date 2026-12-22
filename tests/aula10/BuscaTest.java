package aula10;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 10: buscar numa lista usa o equals de quem está nela. */
class BuscaTest {

    @Test
    void oLanceEhAchadoPeloConteudo() {
        Partida p = PartidaTest.jogada(new Socio("Ana"), new Socio("Davi"), PartidaTest.OPERA);
        List<Lance> historico = p.historico();
        assertTrue(historico.contains(Lance.de("c3b5")), "o record Lance compara pelo conteúdo");
        assertEquals(18, historico.indexOf(Lance.de("c3b5")));
        assertEquals(-1, historico.indexOf(Lance.de("e1g1")), "o roque não foi jogado");
    }

    @Test
    void aPecaEhAchadaPelaIdentidade() {
        Partida p = new Partida(new Socio("Ana"), new Socio("Davi"));
        p.jogar("e2e4");
        p.jogar("d7d5");
        Peca peaoPreto = p.pecaEm("d5");
        p.jogar("e4d5");
        assertTrue(p.capturadas().contains(peaoPreto), "é o mesmo objeto");
        Peca outro = new Peca(TipoPeca.PEAO, Cor.PRETAS, "d5");
        assertFalse(p.capturadas().contains(outro), "duas peças iguais são duas peças (aula 7)");
    }
}
