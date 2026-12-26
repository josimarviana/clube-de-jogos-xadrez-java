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
import java.util.Optional;
import java.util.function.Supplier;

/**
 * O que acontece entre o clique e o motor. Aqui não há janela, e por isso dá para testar.
 * A mesa guarda o motor, a casa escolhida e o recado. Onde estão as peças, quem joga e o que
 * vale, ela pergunta ao motor, toda vez.
 */
public final class Mesa {

    /** Um lance pedido ao computador. A cópia é dele: a partida continua com a mesa. */
    public record Pedido(int numero, Jogador jogador, Motor copia) {
    }

    private final FabricaDeMotor fabrica;
    private Motor motor;
    private String inicio;                       // o FEN de onde a partida começou; null é a posição inicial
    private Posicao escolhida;                   // a casa do primeiro clique, ou null
    private List<Lance> promocoes = List.of();   // esperando a escolha da peça
    private Jogador computador;                  // joga de pretas; null: duas pessoas
    private int numeroDoPedido;                  // muda a cada mudança da partida
    private boolean pensando;
    private String recado = "";
    private final List<String> linhas = new ArrayList<>();   // a súmula já escrita
    private Motor escriba;                       // o motor à parte que serve à súmula

    public Mesa(FabricaDeMotor fabrica) {
        this.fabrica = fabrica;
        novaPartida();
    }

    // ---------- começar ----------

    public void novaPartida() {
        comecar(fabrica.novaPartida(), null);
    }

    /** Começa de uma posição escrita em FEN. Se o motor recusar, a partida de agora continua. */
    public void abrir(String fen) {
        String texto = fen == null ? "" : fen.trim();
        try {
            comecar(fabrica.daPosicao(texto), texto);
        } catch (RuntimeException e) {
            recado = explicar(e);
        }
    }

    private void comecar(Motor novo, String fen) {
        motor = novo;
        inicio = fen;
        escriba = null;
        recado = "";
        mudou();
    }

    /** Quem joga de pretas: um jogador do computador, ou null para duas pessoas. */
    public void setComputador(Jogador jogador) {
        computador = jogador;
        mudou();
    }

    // ---------- perguntas: a resposta é sempre a do motor ----------

    public Optional<VisaoDaPeca> pecaEm(Posicao casa) {
        return perguntar(() -> motor.pecaEm(casa), Optional.empty());
    }

    public Situacao getSituacao() {
        return perguntar(motor::getSituacao, Situacao.EM_ANDAMENTO);
    }

    public Cor getVez() {
        return perguntar(motor::getVez, Cor.BRANCAS);
    }

    public boolean estaEmXeque() {
        return perguntar(motor::estaEmXeque, false);
    }

    public String getFen() {
        return perguntar(motor::paraFen, "");
    }

    public Optional<Lance> ultimoLance() {
        List<Lance> historico = perguntar(motor::getHistorico, List.of());
        return historico.isEmpty() ? Optional.empty() : Optional.of(historico.get(historico.size() - 1));
    }

    /** Os lances legais que saem da casa escolhida. */
    public List<Lance> lancesDaEscolhida() {
        if (escolhida == null) {
            return List.of();
        }
        return perguntar(motor::lancesLegais, List.<Lance>of()).stream()
                .filter(lance -> lance.origem().equals(escolhida)).toList();
    }

    /**
     * A partida em notação. A notação depende da posição de antes do lance, e por isso a mesa
     * refaz a partida num motor à parte. Continua de onde parou; se o histórico voltou atrás, recomeça.
     */
    public List<String> sumula() {
        try {
            List<Lance> historico = motor.getHistorico();
            if (escriba == null || !comecaCom(historico, escriba.getHistorico())) {
                escriba = inicio == null ? fabrica.novaPartida() : fabrica.daPosicao(inicio);
                linhas.clear();
            }
            for (Lance lance : historico.subList(linhas.size(), historico.size())) {
                String texto = perguntar(() -> escriba.notacao(lance), "");
                escriba.jogar(lance);
                linhas.add(texto.isBlank() ? lance.toString() : texto);
            }
        } catch (RuntimeException e) {
            escriba = null;
            recado = explicar(e);
        }
        return List.copyOf(linhas);
    }

    private static boolean comecaCom(List<Lance> historico, List<Lance> escritos) {
        return escritos.size() <= historico.size() && historico.subList(0, escritos.size()).equals(escritos);
    }

    public Optional<Posicao> getEscolhida() {
        return Optional.ofNullable(escolhida);
    }

    public List<TipoPeca> getPromocoes() {
        return promocoes.stream().map(Lance::promocao).toList();
    }

    public String getRecado() {
        return recado;
    }

    public boolean estaPensando() {
        return pensando;
    }

    // ---------- jogar ----------

    /** Um clique numa casa: escolhe a peça, troca a escolha ou joga. */
    public void tocar(Posicao casa) {
        if (pensando) {
            return;
        }
        recado = "";
        if (getSituacao() != Situacao.EM_ANDAMENTO) {
            recado = "a partida terminou";
            return;
        }
        List<Lance> lances = lancesDaEscolhida().stream()
                .filter(lance -> lance.destino().equals(casa)).toList();
        if (lances.size() == 1) {
            jogar(lances.get(0));
        } else if (lances.size() > 1) {
            promocoes = lances;                  // a mesma casa, com peças diferentes: falta escolher
        } else {
            escolher(casa);
        }
    }

    private void escolher(Posicao casa) {
        promocoes = List.of();
        Cor vez = getVez();
        boolean minha = pecaEm(casa).filter(peca -> peca.cor() == vez).isPresent();
        if (escolhida != null && !minha && recado.isEmpty()) {
            recado = escolhida + " não vai para " + casa;
        }
        escolhida = minha && !casa.equals(escolhida) ? casa : null;
        if (escolhida != null && lancesDaEscolhida().isEmpty() && recado.isEmpty()) {
            recado = "a peça de " + casa + " não tem lance";
        }
    }

    public void promoverA(TipoPeca tipo) {
        promocoes.stream().filter(lance -> lance.promocao() == tipo).findFirst().ifPresent(this::jogar);
    }

    private void jogar(Lance lance) {
        try {
            motor.jogar(lance);
            recado = "";
        } catch (RuntimeException e) {
            recado = explicar(e);
        }
        mudou();
    }

    /** Volta um lance; contra o computador, volta até a vez da pessoa. */
    public void desfazer() {
        recado = "";
        try {
            motor.desfazer();
            if (computador != null && motor.getVez() == Cor.PRETAS && !motor.getHistorico().isEmpty()) {
                motor.desfazer();
            }
        } catch (RuntimeException e) {
            recado = explicar(e);
        }
        mudou();
    }

    public void combinarEmpate() {
        recado = "";
        try {
            motor.combinarEmpate();
        } catch (RuntimeException e) {
            recado = explicar(e);
        }
        mudou();
    }

    // ---------- o computador ----------

    /** Se é a vez do computador, o pedido que ele precisa responder. Só sai uma vez por lance. */
    public Optional<Pedido> pedirLance() {
        if (computador == null || pensando || getVez() != Cor.PRETAS || getSituacao() != Situacao.EM_ANDAMENTO) {
            return Optional.empty();
        }
        try {
            Pedido pedido = new Pedido(numeroDoPedido, computador, motor.copiar());
            pensando = true;
            return Optional.of(pedido);
        } catch (RuntimeException e) {
            desistir(e);
            return Optional.empty();
        }
    }

    /** A resposta chegou. Se a partida mudou enquanto ele pensava, a resposta já não serve. */
    public void responder(Pedido pedido, Lance lance) {
        if (pedido.numero() != numeroDoPedido) {
            return;
        }
        pensando = false;
        try {
            motor.jogar(lance);
            mudou();
        } catch (RuntimeException e) {
            desistir(e);
        }
    }

    public void falhou(Pedido pedido, Throwable erro) {
        if (pedido.numero() == numeroDoPedido) {
            desistir(erro);
        }
    }

    private void desistir(Throwable erro) {
        computador = null;                       // senão ele tentaria de novo, para sempre
        mudou();
        recado = "o computador parou: " + explicar(erro);
    }

    public Jogador getComputador() {
        return computador;
    }

    // ---------- por dentro ----------

    private void mudou() {
        escolhida = null;
        promocoes = List.of();
        pensando = false;
        numeroDoPedido++;
    }

    /** Um motor incompleto lança exceção. A tela anota o motivo e segue com a resposta padrão. */
    private <T> T perguntar(Supplier<T> pergunta, T padrao) {
        try {
            T resposta = pergunta.get();
            return resposta == null ? padrao : resposta;
        } catch (RuntimeException e) {
            recado = explicar(e);
            return padrao;
        }
    }

    private static String explicar(Throwable erro) {
        return erro.getMessage() == null ? erro.getClass().getSimpleName() : erro.getMessage();
    }
}
