package aula20;

import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 20: a posição que se repete, o afogamento e a situação da partida. */
class EmpateTest {

    private static final String PERPETUO = "6k1/6p1/8/7Q/8/8/rr6/6K1 w - -";
    private static final String[] VOLTA = {"h5e8", "g8h7", "e8h5", "h7g8"};

    private static Partida de(String fen) {
        return new Partida(new Socio("Carla"), new Socio("Davi"),
                Fen.tabuleiro(fen), Fen.vez(fen));
    }

    private static Partida perpetuo(int voltas) {
        Partida p = de(PERPETUO);
        for (int i = 0; i < voltas; i++) jogar(p, VOLTA);
        return p;
    }

    private static void jogar(Partida p, String... lances) {
        for (String lance : lances) p.jogar(lance);
    }

    @Test
    void normal_aPosicaoDeSaidaJaConta() {
        assertEquals(1, new Partida(new Socio("Carla"), new Socio("Davi")).repeticoes());
    }

    @Test
    void normal_naTerceiraVezPodePedirEmpate() {
        Partida p = perpetuo(2);

        assertEquals(3, p.repeticoes());
        assertTrue(p.podePedirEmpate());
        assertEquals(Situacao.EM_ANDAMENTO, p.getSituacao(), "só acaba se alguém pedir");

        p.pedirEmpate();

        assertEquals(Situacao.EMPATE, p.getSituacao());
        assertEquals(List.of(), p.lancesValidos());
        assertEquals("Carla (brancas) x Davi (pretas), 8 lances, empate", p.toString());
        assertThrows(IllegalStateException.class, p::pedirEmpate, "já acabou");
    }

    @Test
    void invalido_comDuasVezesAindaNaoPodePedir() {
        Partida p = perpetuo(1);

        assertFalse(p.podePedirEmpate());
        assertThrows(IllegalStateException.class, p::pedirEmpate);
        assertEquals(Situacao.EM_ANDAMENTO, p.getSituacao());
    }

    @Test
    void limite_naQuintaVezAcabaSozinha() {
        Partida p = perpetuo(3);
        assertEquals(Situacao.EM_ANDAMENTO, p.getSituacao());

        jogar(p, VOLTA);

        assertEquals(5, p.repeticoes());
        assertEquals(Situacao.EMPATE, p.getSituacao());
        LanceIlegalException e =
                assertThrows(LanceIlegalException.class, () -> p.jogar("h5e8"));
        assertTrue(e.getMessage().endsWith("a partida acabou em empate"), e.getMessage());
    }

    @Test
    void limite_asVezesNaoPrecisamSerSeguidas() {
        Partida p = perpetuo(1);
        jogar(p, "h5d5", "g8h7", "d5h5", "h7g8");     // outro caminho, a mesma posição

        assertEquals(3, p.repeticoes());
    }

    @Test
    void limite_comOutroDireitoDeRoqueEOutraPosicao() {
        Partida p = de("4k3/8/8/8/8/8/8/R3K3 w Q -");
        jogar(p, "a1b1", "e8e7", "b1a1", "e7e8");     // tudo no lugar, mas a torre já andou

        assertEquals(1, p.repeticoes());

        jogar(p, "a1b1", "e8e7", "b1a1", "e7e8");
        assertEquals(2, p.repeticoes());
    }

    @Test
    void limite_comAVezDoOutroEOutraPosicao() {
        Partida p = de("4k3/8/8/8/8/8/8/4K3 w - -");
        jogar(p, "e1d1", "e8e7", "d1d2", "e7e8", "d2e1");

        assertEquals("4k3/8/8/8/8/8/8/4K3 b - -", p.paraFen());
        assertEquals(1, p.repeticoes());
    }

    @Test
    void limite_aCopiaLembraAsRepeticoesEOEmpate() {
        Partida p = perpetuo(2);
        assertEquals(3, p.copiar().repeticoes());

        p.pedirEmpate();
        assertEquals(Situacao.EMPATE, p.copiar().getSituacao());
    }

    @Test
    void normal_oAfogamentoEEmpate() {
        Partida p = de("7k/8/5QK1/8/8/8/8/8 w - -");
        p.jogar("f6f7");

        assertTrue(p.estaAfogado());
        assertFalse(p.estaEmXequeMate());
        assertEquals(Situacao.EMPATE, p.getSituacao());
    }

    @Test
    void normal_oMateDaAVitoriaAQuemJogou() {
        Partida brancas = de("6k1/5ppp/8/8/8/8/8/R5K1 w - -");
        brancas.jogar("a1a8");
        Partida pretas = de("r5k1/8/8/8/8/8/5PPP/6K1 b - -");
        pretas.jogar("a8a1");

        assertEquals(Situacao.VITORIA_BRANCAS, brancas.getSituacao());
        assertEquals(Situacao.VITORIA_PRETAS, pretas.getSituacao());
        assertFalse(brancas.estaAfogado());
    }

    @Test
    void normal_aMesaParaNaQuintaVez() {
        Mesa mesa = new Mesa(new VaiEVolta("Carla", "g1f3", "f3g1"),
                new VaiEVolta("Davi", "g8f6", "f6g8"));

        assertEquals(16, mesa.jogar(100));
        assertEquals(Situacao.EMPATE, mesa.partida().getSituacao());
    }

    /** Um dublê: repete os mesmos dois lances para sempre. */
    private static class VaiEVolta implements Jogador {
        private final String nome;
        private final List<String> lances;
        private Iterator<String> resto;

        VaiEVolta(String nome, String... lances) {
            this.nome = nome;
            this.lances = List.of(lances);
            this.resto = this.lances.iterator();
        }

        @Override
        public String getNome() {
            return nome;
        }

        @Override
        public Lance escolherLance(Partida copia) {
            if (!resto.hasNext()) resto = lances.iterator();
            return Lance.de(resto.next());
        }
    }
}
