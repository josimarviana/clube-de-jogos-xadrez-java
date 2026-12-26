package tela;

import contrato.Cor;
import contrato.FabricaDeMotor;
import contrato.Jogador;
import contrato.Lance;
import contrato.Posicao;
import contrato.TipoPeca;
import contrato.VisaoDaPeca;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * O tabuleiro na tela. A janela só desenha o que a Mesa responde e avisa a Mesa do que foi clicado.
 * Nenhuma regra de xadrez mora aqui, e nenhuma lembrança de onde estão as peças.
 */
public class Janela extends Application {
    private static final int LADO = 68;          // o lado de uma casa, em pontos
    private static final String DUAS_PESSOAS = "Duas pessoas";

    private final StackPane[][] casas = new StackPane[8][8];
    private final GridPane tabuleiro = new GridPane();
    private final Label vez = new Label();
    private final Label recado = new Label();
    private final HBox promocao = new HBox(6);
    private final TextArea sumula = new TextArea();
    private final TextField fen = new TextField();
    private final Label faltas = new Label();
    private final ChoiceBox<String> adversario = new ChoiceBox<>();

    private Map<String, Jogador> jogadores = Map.of();
    private Mesa mesa;
    private boolean pretasEmbaixo;

    @Override
    public void start(Stage janela) {
        FabricaDeMotor fabrica = ServiceLoader.load(FabricaDeMotor.class).findFirst()
                .orElseThrow(() -> new IllegalStateException("nenhuma FabricaDeMotor em META-INF/services"));
        mesa = new Mesa(fabrica);
        jogadores = fabrica.jogadores();
        BorderPane tudo = new BorderPane(palco(), faixa(fabrica.getNome()), painel(), null, null);
        Scene cena = new Scene(tudo);
        cena.getStylesheets().add(Janela.class.getResource("tela.css").toExternalForm());
        janela.setTitle("Clube de Jogos do Córrego Rico · Xadrez");
        janela.setScene(cena);
        janela.setResizable(false);
        redesenhar();
        janela.show();
        revisar(fabrica, janela);
    }

    // ---------- desenhar: tudo de novo, a partir do que a mesa responde ----------

    void redesenhar() {
        Set<Posicao> destinos = mesa.lancesDaEscolhida().stream()
                .map(Lance::destino).collect(Collectors.toSet());
        for (int linha = 0; linha < 8; linha++) {
            for (int coluna = 0; coluna < 8; coluna++) {
                desenharCasa(new Posicao(linha, coluna), destinos);
            }
        }
        fen.setText(mesa.getFen());
        escreverSumula(mesa.sumula());
        mostrarPromocoes(mesa.getPromocoes());
        vez.setText(textoDaVez());
        recado.setText(mesa.getRecado());
        if (mesa.getComputador() == null) {
            adversario.setValue(DUAS_PESSOAS);
        }
        mesa.pedirLance().ifPresent(this::pensar);
    }

    private void desenharCasa(Posicao posicao, Set<Posicao> destinos) {
        StackPane casa = casas[posicao.linha()][posicao.coluna()];
        casa.getStyleClass().setAll("casa", (posicao.linha() + posicao.coluna()) % 2 == 0 ? "clara" : "escura");
        mesa.ultimoLance().filter(lance -> lance.origem().equals(posicao) || lance.destino().equals(posicao))
                .ifPresent(lance -> casa.getStyleClass().add("ultima"));
        mesa.getEscolhida().filter(posicao::equals).ifPresent(p -> casa.getStyleClass().add("escolhida"));
        if (destinos.contains(posicao)) {
            casa.getStyleClass().add("destino");
        }
        casa.getChildren().clear();
        String descricao = posicao + ", vazia";
        if (mesa.pecaEm(posicao).isPresent()) {
            VisaoDaPeca peca = mesa.pecaEm(posicao).get();
            casa.getChildren().add(Desenho.de(peca, LADO));
            descricao = posicao + ", " + nome(peca);
            if (peca.tipo() == TipoPeca.REI && peca.cor() == mesa.getVez() && mesa.estaEmXeque()) {
                casa.getStyleClass().add("xeque");
            }
        }
        casa.setAccessibleText(destinos.contains(posicao) ? descricao + ", pode ir" : descricao);
    }

    private void escreverSumula(List<String> lances) {
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i < lances.size(); i++) {
            texto.append(i % 2 == 0 ? (i / 2 + 1) + ". " : " ").append(lances.get(i)).append(i % 2 == 0 ? "" : "\n");
        }
        sumula.setText(texto.toString());
        sumula.setScrollTop(Double.MAX_VALUE);
    }

    private void mostrarPromocoes(List<TipoPeca> tipos) {
        promocao.getChildren().clear();
        for (TipoPeca tipo : tipos) {
            Button botao = botao(nome(tipo), () -> mesa.promoverA(tipo));
            promocao.getChildren().add(botao);
        }
        promocao.setManaged(!tipos.isEmpty());
    }

    private String textoDaVez() {
        return switch (mesa.getSituacao()) {
            case VITORIA_BRANCAS -> "Vitória das brancas";
            case VITORIA_PRETAS -> "Vitória das pretas";
            case EMPATE -> "Empate";
            case EM_ANDAMENTO -> (mesa.getVez() == Cor.BRANCAS ? "Brancas jogam" : "Pretas jogam")
                    + (mesa.estaEmXeque() ? ": xeque!" : "");
        };
    }

    // ---------- o computador pensa em outra linha de execução, e a janela continua viva ----------

    private void pensar(Mesa.Pedido pedido) {
        vez.setText("O computador pensa...");
        emOutraLinha(() -> pedido.jogador().escolherLance(pedido.copia()),
                lance -> mesa.responder(pedido, lance), erro -> mesa.falhou(pedido, erro));
    }

    private void revisar(FabricaDeMotor fabrica, Stage janela) {
        faltas.setText("conferindo o motor...");
        emOutraLinha(() -> Revisao.conferir(fabrica),
                lista -> {
                    faltas.setText(resumir(lista));
                    janela.sizeToScene();
                },
                erro -> faltas.setText("não consegui conferir: " + erro));
    }

    /** As primeiras faltas na janela; a lista inteira vai para o terminal. */
    private static String resumir(List<String> lista) {
        if (lista.isEmpty()) {
            return "nada: o motor está completo";
        }
        System.out.println("Falta no motor:\n  " + String.join("\n  ", lista));
        String primeiras = String.join("\n", lista.subList(0, Math.min(5, lista.size())));
        return lista.size() <= 5 ? primeiras : primeiras + "\ne mais " + (lista.size() - 5) + ", listadas no terminal";
    }

    /** O trabalho roda fora da linha da tela. O que fazer com a resposta volta para ela. */
    private <T> void emOutraLinha(Callable<T> trabalho, Consumer<T> chegou, Consumer<Throwable> falhou) {
        Task<T> tarefa = new Task<>() {
            @Override
            protected T call() throws Exception {
                return trabalho.call();
            }
        };
        tarefa.setOnSucceeded(evento -> {
            chegou.accept(tarefa.getValue());
            redesenhar();
        });
        tarefa.setOnFailed(evento -> {
            falhou.accept(tarefa.getException());
            redesenhar();
        });
        Thread linha = new Thread(tarefa);
        linha.setDaemon(true);                   // fechar a janela não espera por ela
        linha.start();
    }

    // ---------- montar a janela, uma vez só ----------

    private Node palco() {
        for (int linha = 0; linha < 8; linha++) {
            for (int coluna = 0; coluna < 8; coluna++) {
                Posicao posicao = new Posicao(linha, coluna);
                StackPane casa = new StackPane();
                casa.setId(posicao.toString());
                casa.setPrefSize(LADO, LADO);
                casa.setMinSize(LADO, LADO);
                casa.setMaxSize(LADO, LADO);
                casa.setFocusTraversable(true);
                casa.setOnMouseClicked(evento -> tocar(posicao));
                casa.setOnKeyPressed(evento -> {
                    if (evento.getCode() == KeyCode.ENTER || evento.getCode() == KeyCode.SPACE) {
                        tocar(posicao);
                        evento.consume();
                    }
                });
                casas[linha][coluna] = casa;
            }
        }
        tabuleiro.getStyleClass().add("tabuleiro");
        numerar();
        return tabuleiro;
    }

    private void tocar(Posicao posicao) {
        mesa.tocar(posicao);
        redesenhar();
    }

    /** Põe as casas e as coordenadas no lugar, com as brancas ou as pretas embaixo. */
    private void numerar() {
        tabuleiro.getChildren().clear();
        for (int i = 0; i < 8; i++) {
            int linha = pretasEmbaixo ? 7 - i : i;
            tabuleiro.add(coordenada("" + (8 - linha)), 0, i);
            tabuleiro.add(coordenada("" + (char) ('a' + (pretasEmbaixo ? 7 - i : i))), i + 1, 8);
            for (int j = 0; j < 8; j++) {
                tabuleiro.add(casas[linha][pretasEmbaixo ? 7 - j : j], j + 1, i);
            }
        }
    }

    private static Label coordenada(String texto) {
        Label rotulo = new Label(texto);
        rotulo.getStyleClass().add("coordenada");
        GridPane.setHalignment(rotulo, HPos.CENTER);
        return rotulo;
    }

    private static Node faixa(String nomeDoMotor) {
        Label titulo = new Label("Xadrez do Clube de Jogos");
        titulo.getStyleClass().add("titulo");
        Label motor = new Label(nomeDoMotor);
        HBox faixa = new HBox(16, titulo, motor);
        faixa.setAlignment(Pos.BASELINE_LEFT);
        faixa.getStyleClass().add("faixa");
        return faixa;
    }

    private Node painel() {
        adversario.getItems().add(DUAS_PESSOAS);
        adversario.getItems().addAll(jogadores.keySet());
        adversario.setValue(DUAS_PESSOAS);
        adversario.setMaxWidth(Double.MAX_VALUE);
        adversario.setOnAction(evento -> {
            if (mesa.getComputador() != jogadores.get(adversario.getValue())) {
                mesa.setComputador(jogadores.get(adversario.getValue()));
                redesenhar();
            }
        });
        vez.getStyleClass().add("vez");
        recado.getStyleClass().add("recado");
        recado.setWrapText(true);
        recado.setMinHeight(38);
        sumula.setEditable(false);
        sumula.setMinHeight(140);
        fen.setOnAction(evento -> {
            mesa.abrir(fen.getText());
            redesenhar();
        });
        faltas.setWrapText(true);
        faltas.setMinHeight(Label.USE_PREF_SIZE);
        HBox partida = new HBox(6, botao("Nova partida", mesa::novaPartida), botao("Desfazer", mesa::desfazer));
        HBox outros = new HBox(6, botao("Empate", mesa::combinarEmpate),
                botao("Virar", () -> {
                    pretasEmbaixo = !pretasEmbaixo;
                    numerar();
                }));
        VBox painel = new VBox(8, vez, recado, promocao, partida, outros,
                cabecalho("Pretas"), adversario, cabecalho("Súmula"), sumula,
                cabecalho("Posição em FEN (Enter abre)"), fen, cabecalho("Falta no motor"), faltas);
        VBox.setVgrow(sumula, Priority.ALWAYS);
        painel.getStyleClass().add("painel");
        return painel;
    }

    private Button botao(String texto, Runnable acao) {
        Button botao = new Button(texto);
        botao.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(botao, Priority.ALWAYS);
        botao.setOnAction(evento -> {
            acao.run();
            redesenhar();
        });
        return botao;
    }

    private static Label cabecalho(String texto) {
        Label rotulo = new Label(texto);
        rotulo.getStyleClass().add("cabecalho");
        return rotulo;
    }

    private static String nome(VisaoDaPeca peca) {
        boolean feminina = peca.tipo() == TipoPeca.DAMA || peca.tipo() == TipoPeca.TORRE;
        String cor = peca.cor() == Cor.BRANCAS ? "branc" : "pret";
        return nome(peca.tipo()).toLowerCase() + " " + cor + (feminina ? "a" : "o");
    }

    private static String nome(TipoPeca tipo) {
        return switch (tipo) {
            case REI -> "Rei";
            case DAMA -> "Dama";
            case TORRE -> "Torre";
            case BISPO -> "Bispo";
            case CAVALO -> "Cavalo";
            case PEAO -> "Peão";
        };
    }

    public static void main(String[] args) {
        launch(args);
    }
}
