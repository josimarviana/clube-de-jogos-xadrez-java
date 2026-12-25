package aula24;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 24: a regra recebe só o que pergunta, e o teste monta a resposta sem jogar nada. */
class RegraEnxutaTest {

    private record Dados(List<Peca> pecas, int repeticoes, int semProgresso)
            implements DadosDoEmpate {
    }

    private static Dados com(int repeticoes, int semProgresso) {
        return new Dados(List.of(), repeticoes, semProgresso);
    }

    @Test
    void limite_os150LancesSemJogarNenhum() {
        RegraDeEmpate regra = new SemProgresso();
        assertFalse(regra.vale(com(1, 149)));
        assertTrue(regra.vale(com(1, 150)));
    }

    @Test
    void limite_aQuintaVez() {
        RegraDeEmpate regra = new QuintaVez();
        assertFalse(regra.vale(com(4, 0)));
        assertTrue(regra.vale(com(5, 0)));
    }

    @Test
    void normal_faltaMaterialSoOlhaAsPecas() {
        List<Peca> reis = List.of(Peca.nova(TipoPeca.REI, Cor.BRANCAS, "e1"),
                Peca.nova(TipoPeca.REI, Cor.PRETAS, "e8"));
        assertTrue(new FaltaMaterial().vale(new Dados(reis, 1, 0)));
    }

    @Test
    void normal_aPartidaRespondeAsTresPerguntas() {
        Partida p = new Partida(new Socio("Carla"), new Socio("Davi"));
        for (String lance : "g1f3 g8f6 f3g1 f6g8".split(" ")) p.jogar(lance);
        DadosDoEmpate dados = p;
        assertEquals(32, dados.pecas().size());
        assertEquals(2, dados.repeticoes());
        assertEquals(4, dados.semProgresso());
    }

    @Test
    void normal_noTorneioAUltimaCapturaAindaEmpata() {
        Partida p = new Partida(new Socio("Carla"), new Socio("Davi"),
                Fen.tabuleiro("4k3/8/8/8/8/8/4r3/4K3 w - -"), Cor.BRANCAS, Regulamento.TORNEIO);
        p.jogar("e1e2");
        assertEquals(Situacao.EMPATE, p.getSituacao());
    }
}
