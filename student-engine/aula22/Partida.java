package aula22;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Uma partida de xadrez entre dois sócios, que começa da abertura ou de uma posição dada.
 * Composição: o tabuleiro é só da partida. Quando a posição vem de fora, ela guarda uma cópia.
 * O histórico e a lista de capturadas também são dela. Agregação: os sócios vêm de fora.
 * Invariantes: a vez alterna a cada lance aceito; o histórico tem só os lances aceitos, em ordem;
 * as capturadas são as peças que saíram do tabuleiro, na ordem em que saíram;
 * o mapa das posições tem uma chave para cada posição que já apareceu, contando a de agora;
 * a pilha dos anteriores tem um tabuleiro para cada lance do histórico.
 */
public class Partida {
    private final Socio brancas;
    private final Socio pretas;
    private final Tabuleiro inicio;        // de onde a partida partiu; não muda
    private final Cor primeiraVez;
    private Tabuleiro tabuleiro;           // desfazer troca pelo anterior
    private final Pilha<Tabuleiro> anteriores = new Pilha<>();   // um para cada lance
    private final Pilha<Lance> desfeitos = new Pilha<>();        // à espera do refazer
    private final List<Lance> lances = new ArrayList<>();
    private final List<String> sumula = new ArrayList<>();   // a súmula
    private final List<Peca> capturadas = new ArrayList<>();
    private final Map<String, Integer> posicoes = new HashMap<>();   // o FEN e quantas vezes
    private Cor vez;
    private boolean empatePedido = false;

    /** Com três vezes, quem joga pode pedir empate; com cinco, a partida acaba (FIDE 9.2 e 9.6). */
    private static final int PARA_PEDIR = 3;
    private static final int PARA_ACABAR = 5;

    /** Uma partida desde a abertura. */
    public Partida(Socio brancas, Socio pretas) {
        this(brancas, pretas, Tabuleiro.posicaoInicial(), Cor.BRANCAS);
    }

    /** Uma partida a partir de uma posição, com a cor que joga agora. */
    public Partida(Socio brancas, Socio pretas, Tabuleiro posicao, Cor vez) {
        if (brancas == null || pretas == null) {
            throw new IllegalArgumentException("a partida precisa de dois sócios");
        }
        if (brancas.equals(pretas)) {
            throw new IllegalArgumentException(
                    "ninguém joga contra si mesmo: " + brancas);
        }
        if (posicao == null || vez == null) {
            throw new IllegalArgumentException("falta a posição ou a vez");
        }
        this.brancas = brancas;
        this.pretas = pretas;
        this.inicio = posicao.copiar();
        this.primeiraVez = vez;
        this.tabuleiro = posicao.copiar();     // quem montou a posição não mexe nesta
        this.vez = vez;
        contarPosicao();                       // a de saída também conta
    }

    public Socio getBrancas() {
        return brancas;
    }

    public Socio getPretas() {
        return pretas;
    }

    public Cor getVez() {
        return vez;
    }

    /** O sócio que joga agora. */
    public Socio daVez() {
        return switch (vez) {
            case BRANCAS -> brancas;
            case PRETAS -> pretas;
        };
    }

    /**
     * Joga o lance de quem tem a vez. Um lance recusado não muda nada: nem o tabuleiro,
     * nem a súmula, nem a vez.
     *
     * @throws LanceIlegalException se a partida já acabou, a casa de origem está vazia,
     *         a peça é do adversário ou o tabuleiro recusa; a mensagem diz qual foi o caso
     * @throws IllegalArgumentException se não há lance (null)
     */
    public void jogar(Lance lance) {
        if (lance == null) {
            throw new IllegalArgumentException("falta o lance");
        }
        if (acabou()) {
            throw new LanceIlegalException(lance, "a partida acabou em "
                    + (getSituacao() == Situacao.EMPATE ? "empate" : "xeque-mate"));
        }
        Peca peca = tabuleiro.pecaEm(lance.origem());
        if (peca == null) {
            throw new LanceIlegalException(lance, "a casa " + lance.origem() + " está vazia");
        }
        if (!peca.ehDaCor(vez)) {
            throw new LanceIlegalException(lance, "a vez é das " + vez);
        }
        registrar(lance);
        desfeitos.esvaziar();                        // a partida tomou outro rumo
    }

    /** Move a peça e anota tudo o que muda na partida: súmula, capturadas, vez e posições. */
    private void registrar(Lance lance) {
        Peca peca = tabuleiro.pecaEm(lance.origem());
        Peca alvo = tabuleiro.pecaEm(lance.destino());
        String jogada = anotar(peca, lance, alvo != null);   // antes de mover
        Tabuleiro antes = tabuleiro.copiar();
        tabuleiro.mover(lance);                      // se ele recusar, nada abaixo roda
        anteriores.empilhar(antes);
        lances.add(lance);
        sumula.add(jogada);
        if (alvo != null) {
            capturadas.add(alvo);
        }
        vez = vez.adversaria();
        contarPosicao();                             // depois de a vez passar
    }

    /**
     * Volta um lance: tabuleiro, súmula, capturadas, vez e contagem das posições. Um empate
     * pedido também volta atrás. Devolve o lance desfeito, ou vazio se não havia nenhum.
     */
    public Optional<Lance> desfazer() {
        Optional<Tabuleiro> anterior = anteriores.desempilhar();
        if (anterior.isEmpty()) return Optional.empty();
        descontarPosicao();                          // antes de trocar o tabuleiro
        if (anterior.get().pecas().size() > tabuleiro.pecas().size()) {
            capturadas.removeLast();
        }
        tabuleiro = anterior.get();
        vez = vez.adversaria();
        empatePedido = false;
        sumula.removeLast();
        Lance lance = lances.removeLast();
        desfeitos.empilhar(lance);
        return Optional.of(lance);
    }

    /** Joga de novo o último lance desfeito. Vazio se não há o que refazer. */
    public Optional<Lance> refazer() {
        Optional<Lance> lance = desfeitos.desempilhar();
        lance.ifPresent(this::registrar);
        return lance;
    }

    /** Uma aparição a menos: a posição que o desfazer vai deixar para trás. */
    private void descontarPosicao() {
        int vezes = repeticoes() - 1;
        if (vezes == 0) {
            posicoes.remove(paraFen());
        } else {
            posicoes.put(paraFen(), vezes);
        }
    }

    /** Mais uma aparição da posição de agora. */
    private void contarPosicao() {
        String chave = Fen.escrever(tabuleiro, vez);
        posicoes.merge(chave, 1, Integer::sum);
    }

    /** Quantas vezes a posição de agora já apareceu nesta partida, contando esta. */
    public int repeticoes() {
        return posicoes.get(paraFen());
    }

    /** Quem tem a vez pode pedir empate? A mesma posição precisa ter aparecido três vezes. */
    public boolean podePedirEmpate() {
        return !acabou() && repeticoes() >= PARA_PEDIR;
    }

    /**
     * Encerra a partida em empate, a pedido de quem tem a vez.
     *
     * @throws IllegalStateException se a posição não se repetiu o bastante ou a partida acabou
     */
    public void pedirEmpate() {
        if (!podePedirEmpate()) {
            throw new IllegalStateException(acabou() ? "a partida já acabou"
                    : "a posição apareceu " + repeticoes() + "x; são precisas " + PARA_PEDIR);
        }
        empatePedido = true;
    }

    /** O roque mexe duas peças e tem escrita própria: O-O, o pequeno, e O-O-O, o grande. */
    private String anotar(Peca peca, Lance lance, boolean captura) {
        if (tabuleiro.ehRoque(lance)) {
            return lance.destino().coluna() > lance.origem().coluna() ? "O-O" : "O-O-O";
        }
        return peca.notacao(lance.destino(), captura);
    }

    /**
     * Joga o lance escrito em coordenadas, como "e2e4".
     *
     * @throws IllegalArgumentException se o texto não é um lance
     * @throws LanceIlegalException se é um lance, mas não vale agora
     */
    public void jogar(String lance) {
        jogar(Lance.de(lance));
    }

    /** O lance vale agora? Pergunta sem jogar: quem não sabe se vale pergunta antes. */
    public boolean ehLegal(Lance lance) {
        return lancesValidos().contains(lance);
    }

    /** A peça da casa; vazio se não há peça nela. */
    public Optional<Peca> pecaEm(String casa) {
        return Optional.ofNullable(tabuleiro.pecaEm(casa));
    }

    /** As casas para onde a peça da casa pode ir agora (delegação). */
    public List<Posicao> movimentosValidos(String casa) {
        return tabuleiro.movimentosValidos(casa);
    }

    /** O rei de quem joga agora está atacado? */
    public boolean estaEmXeque() {
        return tabuleiro.estaEmXeque(vez);
    }

    /** Xeque, e nenhum lance tira o rei dele. */
    public boolean estaEmXequeMate() {
        return estaEmXeque() && lancesDasPecas().isEmpty();
    }

    /** Sem xeque e sem nenhum lance: empate. */
    public boolean estaAfogado() {
        return !estaEmXeque() && lancesDasPecas().isEmpty();
    }

    /** Como a partida está agora. */
    public Situacao getSituacao() {
        if (lancesDasPecas().isEmpty()) {
            if (!estaEmXeque()) return Situacao.EMPATE;         // afogamento
            return vez == Cor.PRETAS ? Situacao.VITORIA_BRANCAS : Situacao.VITORIA_PRETAS;
        }
        boolean empate = empatePedido || repeticoes() >= PARA_ACABAR;
        return empate ? Situacao.EMPATE : Situacao.EM_ANDAMENTO;
    }

    public boolean acabou() {
        return getSituacao() != Situacao.EM_ANDAMENTO;
    }

    /** Todos os lances que quem tem a vez pode jogar, em ordem. Partida acabada, nenhum. */
    public List<Lance> lancesValidos() {
        return acabou() ? List.of() : lancesDasPecas();
    }

    /** Só os lances válidos que passam no critério: lancesValidos(lance -> partida.valorDaCaptura(lance) >= 5). */
    public List<Lance> lancesValidos(Predicate<Lance> criterio) {
        return lancesValidos().stream().filter(criterio).toList();
    }

    /** O valor da peça que está no destino do lance, ou 0. */
    public int valorDaCaptura(Lance lance) {
        return Optional.ofNullable(tabuleiro.pecaEm(lance.destino()))
                .map(Peca::getValor)
                .orElse(0);
    }

    /** As capturas possíveis agora, da mais valiosa à menos; no empate, a ordem do Lance. */
    public List<Lance> capturasPossiveis() {
        return lancesValidos().stream()
                .filter(lance -> valorDaCaptura(lance) > 0)
                .sorted(Comparator.comparingInt(this::valorDaCaptura).reversed())
                .toList();
    }

    /** O que cada peça de quem tem a vez pode fazer. O tabuleiro já recusa o que deixa o rei em xeque. */
    private List<Lance> lancesDasPecas() {
        return tabuleiro.pecas(vez).stream()
                .map(Peca::getPosicao)
                .flatMap(origem -> tabuleiro.movimentosValidos(origem).stream()
                        .map(destino -> new Lance(origem, destino)))
                .sorted()                            // usa o compareTo do Lance
                .toList();
    }

    /** Outra partida na mesma posição, com os mesmos lances. Os desfeitos não vão junto. */
    public Partida copiar() {
        Partida copia = new Partida(brancas, pretas, inicio, primeiraVez);
        for (Lance lance : lances) {
            copia.registrar(lance);                  // já foi aceito uma vez
        }
        copia.empatePedido = empatePedido;
        return copia;
    }

    public int numeroDeLances() {
        return lances.size();
    }

    /** Os lances jogados, em ordem, numa lista que não aceita mudanças. */
    public List<Lance> historico() {
        return List.copyOf(lances);
    }

    /** O último lance jogado; vazio numa partida sem lances. */
    public Optional<Lance> ultimoLance() {
        return lances.isEmpty() ? Optional.empty() : Optional.of(lances.getLast());
    }

    /** As peças capturadas, na ordem em que saíram, numa lista que não aceita mudanças. */
    public List<Peca> capturadas() {
        return List.copyOf(capturadas);
    }

    /** As peças que a cor perdeu, da mais valiosa à menos. A lista da partida não muda. */
    public List<Peca> capturadasPorValor(Cor cor) {
        return capturadas.stream()
                .filter(peca -> peca.ehDaCor(cor))
                .sorted(Peca.POR_VALOR)
                .toList();
    }

    /** Quantas peças de cada tipo a cor perdeu, na ordem do enum. Só os tipos que saíram. */
    public Map<TipoPeca, Long> contarPerdidas(Cor cor) {
        return capturadas.stream()
                .filter(peca -> peca.ehDaCor(cor))
                .collect(Collectors.groupingBy(Peca::getTipo,
                        () -> new EnumMap<>(TipoPeca.class), Collectors.counting()));
    }

    /** Os tipos das peças que a cor perdeu, da mais forte à mais fraca (a ordem do enum). */
    public List<TipoPeca> perdidas(Cor cor) {
        return capturadas.stream()
                .filter(peca -> peca.ehDaCor(cor))
                .map(Peca::getTipo)
                .sorted()
                .toList();
    }

    /**
     * A súmula: os lances numerados, dois por número, na notação algébrica: "1. e4 e5 2. Cf3".
     * Se as pretas começaram, "1... e5 2. Cf3".
     */
    public String notacao() {
        StringBuilder sb = new StringBuilder();
        int meio = primeiraVez == Cor.BRANCAS ? 0 : 1;   // 1 se falta o lance das brancas
        for (String jogada : sumula) {
            if (!sb.isEmpty()) sb.append(' ');
            if (meio % 2 == 0) {
                sb.append(meio / 2 + 1).append(". ");
            } else if (sb.isEmpty()) {
                sb.append("1... ");
            }
            sb.append(jogada);
            meio++;
        }
        return sb.toString();
    }

    /** O material que a cor ainda tem no tabuleiro. */
    public int material(Cor cor) {
        return tabuleiro.material(cor);
    }

    /** O placar de material: "brancas 39 x 30 pretas (+9)". O sinal é da conta das brancas. */
    public String placar() {
        int b = material(Cor.BRANCAS);
        int p = material(Cor.PRETAS);
        return "brancas %d x %d pretas (%+d)".formatted(b, p, b - p);
    }

    /** A posição de agora em FEN: cole o texto num teste e ela volta. */
    public String paraFen() {
        return Fen.escrever(tabuleiro, vez);
    }

    /** O desenho do tabuleiro desta partida. */
    public String desenhar() {
        return tabuleiro.toString();
    }

    /** "Ana (brancas) x Davi (pretas), 3 lances, vez das pretas", "..., empate" ou "..., xeque-mate das brancas". */
    @Override
    public String toString() {
        int total = lances.size();
        return brancas + " (brancas) x " + pretas + " (pretas), " + total
                + (total == 1 ? " lance" : " lances")
                + switch (getSituacao()) {
                    case EMPATE -> ", empate";
                    case EM_ANDAMENTO -> ", vez das " + vez;
                    default -> ", xeque-mate das " + vez.adversaria();
                };
    }
}
