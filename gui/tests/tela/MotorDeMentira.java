package tela;

import contrato.Cor;
import contrato.FabricaDeMotor;
import contrato.Lance;
import contrato.Motor;
import contrato.Posicao;
import contrato.Situacao;
import contrato.TipoPeca;
import contrato.VisaoDaPeca;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Um motor de mentira, para testar a mesa sem depender do seu. Não sabe xadrez: tem quatro peças
 * e uma lista fixa de lances. Só interessa o que a mesa pergunta e o que ela faz com a resposta.
 */
class MotorDeMentira implements Motor {
    private static final List<Lance> LANCES = List.of(
            Lance.de("e1e2"), Lance.de("e2e1"), Lance.de("e8d8"), Lance.de("d8e8"), Lance.de("a7a6"),
            new Lance(Posicao.de("g7"), Posicao.de("g8"), TipoPeca.DAMA),
            new Lance(Posicao.de("g7"), Posicao.de("g8"), TipoPeca.CAVALO));

    private final List<Map<Posicao, VisaoDaPeca>> tabuleiros = new ArrayList<>();
    private final List<Lance> historico = new ArrayList<>();
    Situacao situacao = Situacao.EM_ANDAMENTO;

    MotorDeMentira() {
        tabuleiros.add(Map.of(
                Posicao.de("e1"), new VisaoDaPeca(TipoPeca.REI, Cor.BRANCAS),
                Posicao.de("g7"), new VisaoDaPeca(TipoPeca.PEAO, Cor.BRANCAS),
                Posicao.de("e8"), new VisaoDaPeca(TipoPeca.REI, Cor.PRETAS),
                Posicao.de("a7"), new VisaoDaPeca(TipoPeca.PEAO, Cor.PRETAS)));
    }

    private Map<Posicao, VisaoDaPeca> agora() {
        return tabuleiros.get(tabuleiros.size() - 1);
    }

    @Override public int getTamanho() { return 8; }
    @Override public Optional<VisaoDaPeca> pecaEm(Posicao casa) { return Optional.ofNullable(agora().get(casa)); }
    @Override public Cor getVez() { return historico.size() % 2 == 0 ? Cor.BRANCAS : Cor.PRETAS; }
    @Override public boolean estaEmXeque() { return false; }

    @Override public List<Lance> lancesLegais() {
        return LANCES.stream().filter(lance -> pecaEm(lance.origem())
                .filter(peca -> peca.cor() == getVez()).isPresent()).toList();
    }

    @Override public boolean ehLegal(Lance lance) { return lancesLegais().contains(lance); }

    @Override public void jogar(Lance lance) {
        if (!ehLegal(lance)) {
            throw new IllegalArgumentException("lance ilegal: " + lance);
        }
        Map<Posicao, VisaoDaPeca> novo = new HashMap<>(agora());
        VisaoDaPeca peca = novo.remove(lance.origem());
        novo.put(lance.destino(), lance.promocao() == null ? peca : new VisaoDaPeca(lance.promocao(), peca.cor()));
        tabuleiros.add(novo);
        historico.add(lance);
    }

    @Override public Motor copiar() {
        MotorDeMentira copia = new MotorDeMentira();
        historico.forEach(copia::jogar);
        return copia;
    }

    @Override public void desfazer() {
        if (historico.isEmpty()) {
            throw new IllegalStateException("não há lance para desfazer");
        }
        historico.remove(historico.size() - 1);
        tabuleiros.remove(tabuleiros.size() - 1);
    }

    @Override public List<Lance> getHistorico() { return List.copyOf(historico); }
    @Override public Situacao getSituacao() { return situacao; }
    @Override public void combinarEmpate() { situacao = Situacao.EMPATE; }
    @Override public Lance lanceDaNotacao(String texto) { return Lance.de(texto); }
    @Override public String notacao(Lance lance) { return "n:" + lance; }
    @Override public String paraFen() { return "mentira"; }

    /** Entrega sempre motores de mentira, e guarda o último para o teste mexer nele. */
    static class Fabrica implements FabricaDeMotor {
        MotorDeMentira ultimo;

        @Override public String getNome() { return "de mentira"; }

        @Override public Motor novaPartida() { return ultimo = new MotorDeMentira(); }

        @Override public Motor daPosicao(String fen) {
            if (!fen.equals("mentira")) {
                throw new IllegalArgumentException("FEN inválido: " + fen);
            }
            return novaPartida();
        }
    }
}
