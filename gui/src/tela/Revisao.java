package tela;

import contrato.Cor;
import contrato.FabricaDeMotor;
import contrato.Jogador;
import contrato.Lance;
import contrato.Motor;
import contrato.Posicao;
import contrato.Situacao;
import contrato.TipoPeca;
import contrato.VisaoDaPeca;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Callable;

/**
 * O que ainda falta no motor, com a aula de cada parte. São perguntas simples, para a tela
 * avisar logo. Quem confere o motor de verdade são os testes das aulas.
 */
public final class Revisao {
    private static final String MATE_DO_LOUCO = "rnb1kbnr/pppp1ppp/8/4p3/6Pq/5P2/PPPPP2P/RNBQKBNR w KQkq - 1 3";

    private final FabricaDeMotor fabrica;
    private final List<String> faltas = new ArrayList<>();

    private Revisao(FabricaDeMotor fabrica) {
        this.fabrica = fabrica;
    }

    /** Uma linha para cada parte que falta, na ordem das aulas. Vazia: está tudo aí. */
    public static List<String> conferir(FabricaDeMotor fabrica) {
        Revisao revisao = new Revisao(fabrica);
        revisao.perguntar();
        return List.copyOf(revisao.faltas);
    }

    private void perguntar() {
        Lance e2e4 = Lance.de("e2e4");
        falta("aula 9: pecaEm", () -> contarPecas(fabrica.novaPartida()) == 32);
        falta("aula 10: getHistorico", () -> depoisDe(e2e4).getHistorico().equals(List.of(e2e4)));
        falta("aula 12: lancesLegais", () -> fabrica.novaPartida().lancesLegais().size() == 20);
        falta("aula 12: ehLegal", () -> fabrica.novaPartida().ehLegal(e2e4));
        falta("aula 16: jogar", () -> {
            Motor motor = depoisDe(e2e4);
            return motor.pecaEm(Posicao.de("e4")).equals(Optional.of(new VisaoDaPeca(TipoPeca.PEAO, Cor.BRANCAS)))
                    && motor.pecaEm(Posicao.de("e2")).isEmpty() && motor.getVez() == Cor.PRETAS;
        });
        falta("aula 19: daPosicao", () -> contarPecas(fabrica.daPosicao(MATE_DO_LOUCO)) == 32);
        falta("aula 19: estaEmXeque", () -> fabrica.daPosicao(MATE_DO_LOUCO).estaEmXeque());
        falta("aula 19: paraFen", () -> !fabrica.novaPartida().paraFen().isBlank());
        falta("aula 20: getSituacao", () -> fabrica.daPosicao(MATE_DO_LOUCO).getSituacao() == Situacao.VITORIA_PRETAS);
        falta("aula 20: combinarEmpate", () -> {
            Motor motor = fabrica.novaPartida();
            motor.combinarEmpate();
            return motor.getSituacao() == Situacao.EMPATE;
        });
        falta("aula 21: desfazer", () -> {
            Motor motor = depoisDe(e2e4);
            motor.desfazer();
            return motor.getVez() == Cor.BRANCAS && motor.pecaEm(Posicao.de("e2")).isPresent();
        });
        falta("aula 23: copiar", () -> {
            Motor motor = fabrica.novaPartida();
            motor.copiar().jogar(e2e4);
            return motor.getVez() == Cor.BRANCAS && depoisDe(e2e4).copiar().getVez() == Cor.PRETAS;
        });
        falta("aula 23: notacao", () -> fabrica.novaPartida().notacao(Lance.de("g1f3")).equals("Cf3"));
        falta("jogadores", () -> {
            for (Map.Entry<String, Jogador> jogador : fabrica.jogadores().entrySet()) {
                falta("jogador \"" + jogador.getKey() + "\"", () -> {
                    Motor motor = fabrica.novaPartida();
                    return motor.ehLegal(jogador.getValue().escolherLance(motor.copiar()));
                });
            }
            return true;
        });
    }

    /** Uma exceção também é resposta: a parte falta. */
    private void falta(String parte, Callable<Boolean> pergunta) {
        boolean pronta;
        try {
            pronta = pergunta.call();
        } catch (Exception e) {
            pronta = false;
        }
        if (!pronta) {
            faltas.add(parte);
        }
    }

    private Motor depoisDe(Lance lance) {
        Motor motor = fabrica.novaPartida();
        motor.jogar(lance);
        return motor;
    }

    private static int contarPecas(Motor motor) {
        int pecas = 0;
        for (int linha = 0; linha < 8; linha++) {
            for (int coluna = 0; coluna < 8; coluna++) {
                if (motor.pecaEm(new Posicao(linha, coluna)).isPresent()) {
                    pecas++;
                }
            }
        }
        return pecas;
    }
}
