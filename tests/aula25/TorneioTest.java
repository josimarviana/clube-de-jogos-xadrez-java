package aula25;

import aula24.Cor;
import aula24.Fen;
import aula24.Partida;
import aula24.Situacao;
import aula24.Socio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static aula24.Situacao.*;
import static org.junit.jupiter.api.Assertions.*;

/** Aula 25: os cenários que a turma ensaiou com os cartões. */
class TorneioTest {
    private static final Socio ANA = new Socio("Ana");
    private static final Socio BRUNO = new Socio("Bruno");
    private static final Socio DAVI = new Socio("Davi");
    private static final Socio ELISA = new Socio("Elisa");

    private Torneio torneio;

    @BeforeEach
    void quatroSocios() {
        torneio = new Torneio(List.of(ANA, BRUNO, DAVI, ELISA));
    }

    private Linha linha(Socio socio) {
        return torneio.classificacao().stream()
                .filter(l -> l.socio().equals(socio)).findFirst().orElseThrow();
    }

    private List<Socio> ordem() {
        return torneio.classificacao().stream().map(Linha::socio).toList();
    }

    @Test
    void normal_primeiraMetadeContraASegunda() {
        assertEquals("[Ana x Davi, Bruno x Elisa]",
                torneio.rodadas().getFirst().confrontos().toString());
    }

    @Test
    void normal_vitoriaEmpateEDerrota() {
        torneio.registrar(ANA, DAVI, VITORIA_BRANCAS);
        torneio.registrar(BRUNO, ELISA, EMPATE);
        assertEquals(new Linha(ANA, 1.0, 1, 1), linha(ANA));
        assertEquals(new Linha(DAVI, 0.0, 0, 1), linha(DAVI));
        assertEquals(new Linha(BRUNO, 0.5, 0, 1), linha(BRUNO));
        assertEquals(new Linha(ELISA, 0.5, 0, 1), linha(ELISA));
        assertEquals(List.of(ANA, BRUNO, ELISA, DAVI), ordem());
    }

    @Test
    void normal_vitoriaDasPretas() {
        torneio.registrar(ANA, DAVI, VITORIA_PRETAS);
        assertEquals(List.of(DAVI, ANA, BRUNO, ELISA), ordem());
    }

    @Test
    void limite_antesDoPrimeiroResultadoOrdemAlfabetica() {
        Torneio outro = new Torneio(List.of(ELISA, ANA, DAVI));
        assertEquals(List.of(new Linha(ANA, 0, 0, 0), new Linha(DAVI, 0, 0, 0),
                new Linha(ELISA, 0, 0, 0)), outro.classificacao());
    }

    @Test
    void normal_resultadoCorrigidoNaoDeixaRestos() {
        torneio.registrar(ANA, DAVI, VITORIA_BRANCAS);
        torneio.registrar(ANA, DAVI, VITORIA_PRETAS);
        assertEquals(new Linha(ANA, 0, 0, 1), linha(ANA));
        assertEquals(new Linha(DAVI, 1, 1, 1), linha(DAVI));
    }

    @Test
    void normal_doisTorneiosComOsMesmosSocios() {
        torneio.registrar(ANA, DAVI, VITORIA_BRANCAS);
        assertEquals(0, new Torneio(List.of(ANA, DAVI)).classificacao().getFirst().pontos());
    }

    @Test
    void normal_noEmpateDePontosMaisVitorias() {
        // Elisa: uma vitória, 1 ponto. Bruno: dois empates, 1 ponto.
        Torneio cinco = new Torneio(List.of(ANA, BRUNO, new Socio("Carla"), DAVI, ELISA));
        List<Confronto> todos = cinco.rodadas().stream()
                .flatMap(r -> r.confrontos().stream()).toList();
        int empates = 0;
        for (Confronto c : todos) {
            if (c.tem(BRUNO) && !c.tem(ELISA) && empates < 2) {
                cinco.registrar(c.brancas(), c.pretas(), EMPATE);
                empates++;
            } else if (c.tem(ELISA) && c.tem(ANA)) {
                cinco.registrar(c.brancas(), c.pretas(),
                        c.brancas().equals(ELISA) ? VITORIA_BRANCAS : VITORIA_PRETAS);
            }
        }
        List<Linha> tabela = cinco.classificacao();
        assertEquals(new Linha(ELISA, 1.0, 1, 1), tabela.get(0));
        assertEquals(new Linha(BRUNO, 1.0, 0, 2), tabela.get(1));
    }

    @Test
    void normal_aRodadaAtualAvancaQuandoTodosTerminam() {
        assertEquals(1, torneio.rodadaAtual().orElseThrow().numero());
        torneio.registrar(ANA, DAVI, EMPATE);
        assertEquals(1, torneio.rodadaAtual().orElseThrow().numero());
        torneio.registrar(BRUNO, ELISA, EMPATE);
        assertEquals(2, torneio.rodadaAtual().orElseThrow().numero());
    }

    @Test
    void limite_depoisDoUltimoResultadoNaoHaRodadaAtual() {
        for (Rodada rodada : torneio.rodadas()) {
            for (Confronto c : rodada.confrontos()) {
                torneio.registrar(c.brancas(), c.pretas(), EMPATE);
            }
        }
        assertTrue(torneio.rodadaAtual().isEmpty());
        for (Linha linha : torneio.classificacao()) assertEquals(1.5, linha.pontos());
    }

    @Test
    void invalido_foraDaTabelaOuComAsCoresTrocadas() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> torneio.registrar(DAVI, ANA, VITORIA_BRANCAS));
        assertEquals("Davi de brancas contra Ana não está na tabela", e.getMessage());
        assertThrows(IllegalArgumentException.class,
                () -> torneio.registrar(ANA, new Socio("Fernanda"), VITORIA_BRANCAS));
    }

    @Test
    void invalido_partidaEmAndamento() {
        torneio.registrar(ANA, DAVI, VITORIA_BRANCAS);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> torneio.registrar(new Partida(ANA, DAVI)));
        assertEquals("Ana x Davi: a partida não terminou", e.getMessage());
        assertEquals(1.0, linha(ANA).pontos());
    }

    @Test
    void normal_aPartidaDaMesaEntregaOResultado() {
        String fen = "6k1/5ppp/8/8/8/8/8/R5K1 w - -";
        Partida partida = new Partida(ANA, DAVI, Fen.tabuleiro(fen), Cor.BRANCAS);
        partida.jogar("a1a8");
        assertEquals(VITORIA_BRANCAS, partida.getSituacao());
        torneio.registrar(partida);
        assertEquals(new Linha(ANA, 1.0, 1, 1), linha(ANA));
    }

    @Test
    void invalido_confrontoPrecisaDeDois() {
        assertThrows(IllegalArgumentException.class, () -> new Confronto(ANA, ANA));
        assertThrows(IllegalArgumentException.class, () -> new Confronto(ANA, null));
    }

    @Test
    void normal_aSomaDosPontosEONumeroDePartidas() {
        List<Socio> oito = RodadasTest.socios(8);
        Torneio t = new Torneio(oito);
        Situacao[] finais = {VITORIA_BRANCAS, EMPATE, VITORIA_PRETAS};
        List<Confronto> todos = new ArrayList<>();
        t.rodadas().forEach(r -> todos.addAll(r.confrontos()));
        for (int i = 0; i < todos.size(); i++) {
            t.registrar(todos.get(i).brancas(), todos.get(i).pretas(), finais[i % 3]);
        }
        assertEquals(28.0, t.classificacao().stream().mapToDouble(Linha::pontos).sum());
        for (Linha linha : t.classificacao()) assertEquals(7, linha.jogos());
    }
}
