package aula24;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static aula24.JogoDeMentira.lance;
import static org.junit.jupiter.api.Assertions.*;

/** Aula 24: o minimax, primeiro num jogo desenhado à mão, depois no xadrez. */
class JogadorQuePensaTest {

    private static Lance escolhe(int profundidade, Map<String, Object> fins) {
        return new JogadorQuePensa(profundidade).melhorLance(new JogoDeMentira(fins));
    }

    private static Lance noXadrez(int profundidade, String fen) {
        Partida p = new Partida(new Socio("Carla"), new Socio("Davi"),
                Fen.tabuleiro(fen), Fen.vez(fen));
        return new JogadorQuePensa(profundidade).escolherLance(p);
    }

    @Test
    void normal_oAdversarioEscolheOPiorParaMim() {
        // a: ele responde com 1; b: ele responde com 3
        Map<String, Object> fins = Map.of("aa", 9, "ab", 1, "ba", 3, "bb", 4);
        assertEquals(lance('b'), escolhe(2, fins));
    }

    @Test
    void normal_tresLancesEhEuEleEu() {
        // no fim, quem escolhe sou eu: a vale min(max(1, 8), max(2, 3)) = 3; b vale 5
        Map<String, Object> fins = Map.of("aaa", 1, "aab", 8, "aba", 2, "abb", 3,
                "baa", 5, "bab", 0, "bba", 6, "bbb", 4);
        assertEquals(lance('b'), escolhe(3, fins));
    }

    @Test
    void limite_profundidade1SoVeOProprioLance() {
        assertEquals(lance('b'), escolhe(1, Map.of("a", 2, "b", 5, "c", 4)));
    }

    @Test
    void limite_empateDeNotasFicaOPrimeiro() {
        assertEquals(lance('a'), escolhe(1, Map.of("a", 5, "b", 5)));
    }

    @Test
    void limite_umLanceSoMesmoPerdendo() {
        assertEquals(lance('a'), escolhe(2, Map.of("aa", Situacao.VITORIA_PRETAS)));
    }

    @Test
    void normal_entreDoisMatesOMaisCurto() {
        Map<String, Object> fins = Map.of("aaa", Situacao.VITORIA_BRANCAS, "b", Situacao.VITORIA_BRANCAS);
        assertEquals(lance('b'), escolhe(3, fins));
    }

    @Test
    void normal_perdendoPrefereOEmpate() {
        Map<String, Object> fins = Map.of("a", -5, "b", Situacao.EMPATE, "c", -1);
        assertEquals(lance('b'), escolhe(1, fins));
        assertEquals(lance('a'), escolhe(1, Map.of("a", 1, "b", Situacao.EMPATE)), "ganhando, não");
    }

    @Test
    void normal_visitaTodasAsPosicoes() {
        JogoDeMentira jogo = new JogoDeMentira(Map.of("aa", 9, "ab", 1, "ba", 3, "bb", 4));
        new JogadorQuePensa(2).melhorLance(jogo);
        assertEquals(6, jogo.visitas, "2 lances, e 2 respostas para cada um");
    }

    @Test
    void normal_deixaOJogoComoRecebeu() {
        Partida p = new Partida(new Socio("Carla"), new Socio("Davi"));
        p.jogar("e2e4");
        String antes = p.paraFen();
        new JogadorQuePensa(2).escolherLance(p);
        assertEquals(antes, p.paraFen());
        assertEquals("1. e4", p.notacao());
    }

    @Test
    void normal_noXadrezNaoCaiNaIsca() {
        String isca = "6k1/8/2p5/3p4/8/1Q6/6P1/6K1 w - -";
        assertEquals(Lance.de("b3d5"), noXadrez(1, isca), "vê o peão, não vê a resposta");
        assertNotEquals(Lance.de("b3d5"), noXadrez(2, isca));
    }

    @Test
    void normal_noXadrezAchaOMate() {
        assertEquals(Lance.de("a1a8"), noXadrez(1, "6k1/5ppp/8/8/8/8/8/R5K1 w - -"));
        assertEquals(Lance.de("a8a1"), noXadrez(2, "r5k1/8/8/8/8/8/5PPP/6K1 b - -"), "as pretas também");
    }

    @Test
    void invalido_semOlharNemUmLance() {
        assertThrows(IllegalArgumentException.class, () -> new JogadorQuePensa(0));
    }

    @Test
    void invalido_semLance() {
        assertThrows(IllegalStateException.class,
                () -> noXadrez(2, "R5k1/5ppp/8/8/8/8/8/6K1 b - -"), "já levou mate");
    }
}
