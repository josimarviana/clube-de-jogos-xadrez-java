package tela;

import contrato.Cor;
import contrato.FabricaDeMotor;
import contrato.Jogador;
import contrato.Lance;
import contrato.Motor;
import contrato.Posicao;
import contrato.Situacao;
import contrato.TipoPeca;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** O que a mesa faz com cada clique. Nenhum destes testes abre janela. */
class MesaTest {
    private static final Jogador PRIMEIRO = copia -> copia.lancesLegais().get(0);

    private MotorDeMentira.Fabrica fabrica;
    private MotorDeMentira motor;
    private Mesa mesa;

    @BeforeEach
    void abrir() {
        fabrica = new MotorDeMentira.Fabrica();
        mesa = new Mesa(fabrica);
        motor = fabrica.ultimo;
    }

    private void tocar(String... casas) {
        for (String casa : casas) mesa.tocar(Posicao.de(casa));
    }

    private Optional<Posicao> casa(String nome) {
        return Optional.of(Posicao.de(nome));
    }

    @Test @DisplayName("o primeiro clique escolhe a peça e mostra os lances dela")
    void escolhe() {
        tocar("e1");
        assertEquals(casa("e1"), mesa.getEscolhida());
        assertEquals(List.of(Lance.de("e1e2")), mesa.lancesDaEscolhida());
        assertTrue(motor.getHistorico().isEmpty());
    }

    @Test @DisplayName("o segundo clique joga, e a escolha acaba")
    void joga() {
        tocar("e1", "e2");
        assertEquals(List.of(Lance.de("e1e2")), motor.getHistorico());
        assertEquals(Optional.empty(), mesa.getEscolhida());
        assertEquals(Optional.of(Lance.de("e1e2")), mesa.ultimoLance());
        assertEquals("", mesa.getRecado());
    }

    @Test @DisplayName("clicar de novo na mesma casa desiste da escolha")
    void desiste() {
        tocar("e1", "e1");
        assertEquals(Optional.empty(), mesa.getEscolhida());
        assertEquals("", mesa.getRecado());
    }

    @Test @DisplayName("clicar noutra peça da mesma cor troca a escolha")
    void troca() {
        tocar("e1", "g7");
        assertEquals(casa("g7"), mesa.getEscolhida());
        assertEquals("", mesa.getRecado());
    }

    @Test @DisplayName("um destino que não vale não joga, e a mesa explica")
    void destinoErrado() {
        tocar("e1", "e5");
        assertTrue(motor.getHistorico().isEmpty());
        assertEquals("e1 não vai para e5", mesa.getRecado());
        assertEquals(Optional.empty(), mesa.getEscolhida());
    }

    @Test @DisplayName("a peça do adversário e a casa vazia não são escolhidas")
    void naoEscolhe() {
        tocar("e8");
        assertEquals(Optional.empty(), mesa.getEscolhida());
        tocar("d4");
        assertEquals(Optional.empty(), mesa.getEscolhida());
    }

    @Test @DisplayName("promoção: a mesa espera a peça, e só então joga")
    void promocao() {
        tocar("g7", "g8");
        assertTrue(motor.getHistorico().isEmpty());
        assertEquals(List.of(TipoPeca.DAMA, TipoPeca.CAVALO), mesa.getPromocoes());
        mesa.promoverA(TipoPeca.CAVALO);
        assertEquals(TipoPeca.CAVALO, mesa.pecaEm(Posicao.de("g8")).orElseThrow().tipo());
        assertTrue(mesa.getPromocoes().isEmpty());
    }

    @Test @DisplayName("mudar de peça cancela a promoção que esperava")
    void cancelaPromocao() {
        tocar("g7", "g8", "e1");
        assertTrue(mesa.getPromocoes().isEmpty());
        mesa.promoverA(TipoPeca.DAMA);
        assertTrue(motor.getHistorico().isEmpty());
    }

    @Test @DisplayName("se o motor muda, a mesa mostra a mudança: ela não guarda as peças")
    void naoGuarda() {
        motor.jogar(Lance.de("e1e2"));
        assertTrue(mesa.pecaEm(Posicao.de("e2")).isPresent());
        assertEquals(Cor.PRETAS, mesa.getVez());
        motor.desfazer();
        assertTrue(mesa.pecaEm(Posicao.de("e2")).isEmpty());
        assertEquals(Cor.BRANCAS, mesa.getVez());
    }

    @Test @DisplayName("partida terminada não aceita clique")
    void terminou() {
        mesa.combinarEmpate();
        assertEquals(Situacao.EMPATE, mesa.getSituacao());
        tocar("e1");
        assertEquals(Optional.empty(), mesa.getEscolhida());
        assertEquals("a partida terminou", mesa.getRecado());
    }

    @Test @DisplayName("desfazer sem lance: o recado é o do motor")
    void desfazerSemLance() {
        mesa.desfazer();
        assertEquals("não há lance para desfazer", mesa.getRecado());
    }

    @Test @DisplayName("um FEN recusado não estraga a partida de agora")
    void fenRecusado() {
        tocar("e1", "e2");
        mesa.abrir("qualquer coisa");
        assertEquals("FEN inválido: qualquer coisa", mesa.getRecado());
        assertEquals(1, motor.getHistorico().size());
        assertTrue(mesa.pecaEm(Posicao.de("e2")).isPresent());
    }

    @Test @DisplayName("a súmula traz a notação do motor e não mexe na partida")
    void sumula() {
        tocar("e1", "e2", "a7", "a6");
        assertEquals(List.of("n:e1e2", "n:a7a6"), mesa.sumula());
        assertEquals(2, motor.getHistorico().size());
    }

    @Test @DisplayName("a súmula acompanha o histórico: cresce, volta atrás e recomeça")
    void sumulaAcompanha() {
        tocar("e1", "e2", "a7", "a6");
        mesa.sumula();
        mesa.desfazer();
        assertEquals(List.of("n:e1e2"), mesa.sumula());
        tocar("e8", "d8");
        assertEquals(List.of("n:e1e2", "n:e8d8"), mesa.sumula());
        mesa.novaPartida();
        assertEquals(List.of(), mesa.sumula());
    }

    @Test @DisplayName("o computador recebe uma cópia, e só na vez dele")
    void pedido() {
        mesa.setComputador(PRIMEIRO);
        assertTrue(mesa.pedirLance().isEmpty());
        tocar("e1", "e2");
        Mesa.Pedido pedido = mesa.pedirLance().orElseThrow();
        pedido.copia().jogar(Lance.de("a7a6"));
        assertEquals(1, motor.getHistorico().size());
        assertTrue(mesa.pedirLance().isEmpty(), "um pedido por lance");
    }

    @Test @DisplayName("enquanto o computador pensa, o clique não faz nada; depois da resposta, volta a valer")
    void pensando() {
        mesa.setComputador(PRIMEIRO);
        tocar("e1", "e2");
        Mesa.Pedido pedido = mesa.pedirLance().orElseThrow();
        assertTrue(mesa.estaPensando());
        tocar("e8");
        assertEquals(Optional.empty(), mesa.getEscolhida());
        mesa.responder(pedido, Lance.de("e8d8"));
        assertFalse(mesa.estaPensando());
        assertEquals(2, motor.getHistorico().size());
        tocar("e2");
        assertEquals(casa("e2"), mesa.getEscolhida());
    }

    @Test @DisplayName("resposta atrasada, de uma partida que já mudou, é jogada fora")
    void atrasada() {
        mesa.setComputador(PRIMEIRO);
        tocar("e1", "e2");
        Mesa.Pedido velho = mesa.pedirLance().orElseThrow();
        mesa.novaPartida();
        tocar("e1", "e2");
        mesa.responder(velho, Lance.de("e8d8"));
        assertEquals(1, fabrica.ultimo.getHistorico().size());
        mesa.falhou(velho, new IllegalStateException("tarde"));
        assertEquals(PRIMEIRO, mesa.getComputador());
    }

    @Test @DisplayName("contra o computador, desfazer volta até a vez da pessoa")
    void desfazerDois() {
        mesa.setComputador(PRIMEIRO);
        tocar("e1", "e2");
        mesa.responder(mesa.pedirLance().orElseThrow(), Lance.de("e8d8"));
        mesa.desfazer();
        assertTrue(motor.getHistorico().isEmpty());
        assertEquals(Cor.BRANCAS, mesa.getVez());
    }

    @Test @DisplayName("computador que falha ou joga lance ilegal sai da mesa, com o motivo")
    void falha() {
        mesa.setComputador(PRIMEIRO);
        tocar("e1", "e2");
        mesa.responder(mesa.pedirLance().orElseThrow(), Lance.de("e8a1"));
        assertEquals("o computador parou: lance ilegal: e8a1", mesa.getRecado());
        assertEquals(null, mesa.getComputador());
        assertEquals(1, motor.getHistorico().size());
        tocar("e8");
        assertEquals(casa("e8"), mesa.getEscolhida());
    }

    @Test @DisplayName("com um motor que não tem nada escrito, a mesa abre e diz o que falta")
    void motorVazio() {
        Motor vazio = (Motor) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{Motor.class},
                (proxy, metodo, argumentos) -> {
                    throw new UnsupportedOperationException(metodo.getName() + " ainda não foi escrito");
                });
        FabricaDeMotor oca = new FabricaDeMotor() {
            @Override public String getNome() { return "vazio"; }
            @Override public Motor novaPartida() { return vazio; }
            @Override public Motor daPosicao(String fen) { return vazio; }
        };
        Mesa outra = new Mesa(oca);
        assertTrue(outra.pecaEm(Posicao.de("e1")).isEmpty());
        outra.tocar(Posicao.de("e1"));
        assertTrue(outra.getRecado().endsWith("ainda não foi escrito"));
        assertTrue(outra.sumula().isEmpty());
        List<String> faltas = Revisao.conferir(oca);
        assertEquals(13, faltas.size());
        assertEquals("aula 9: pecaEm", faltas.get(0));
    }
}
