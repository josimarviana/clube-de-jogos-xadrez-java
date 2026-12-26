package aula26;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Uma partida de xadrez entre dois sócios, que começa da abertura ou de uma posição dada.
 * Composição: o tabuleiro é só da partida. Quando a posição vem de fora, ela guarda uma cópia.
 * A súmula, a contagem das posições e a lista de capturadas também são dela. Agregação: os
 * sócios e as regras de empate vêm de fora.
 * Muda quando muda o andamento de uma partida: de quem é a vez, o que é jogar, voltar e acabar.
 * Invariantes: a vez alterna a cada lance aceito; a súmula tem só os lances aceitos, em ordem;
 * as capturadas são as peças que saíram do tabuleiro, na ordem em que saíram;
 * a pilha dos anteriores tem um tabuleiro para cada lance da súmula.
 */
public final class Partida implements Jogo, DadosDoEmpate {
    private final Socio brancas;
    private final Socio pretas;
    private final Tabuleiro inicio;        // de onde a partida partiu; não muda
    private final Cor primeiraVez;
    private Tabuleiro tabuleiro;           // desfazer troca pelo anterior
    private final Pilha<Tabuleiro> anteriores = new Pilha<>();   // um para cada lance
    private final Pilha<Lance> desfeitos = new Pilha<>();        // à espera do refazer
    private final List<Peca> capturadas = new ArrayList<>();
    private final Sumula sumula;
    private final Repeticoes repeticoes = new Repeticoes();
    private final List<RegraDeEmpate> regras;
    private Cor vez;
    private boolean empatePedido = false;

    /** Com três vezes, quem joga pode pedir empate (FIDE 9.2). */
    private static final int PARA_PEDIR = 3;

    /** Uma partida desde a abertura. */
    public Partida(Socio brancas, Socio pretas) {
        this(brancas, pretas, Tabuleiro.posicaoInicial(), Cor.BRANCAS);
    }

    /** Uma partida de treino a partir de uma posição, com a cor que joga agora. */
    public Partida(Socio brancas, Socio pretas, Tabuleiro posicao, Cor vez) {
        this(brancas, pretas, posicao, vez, Regulamento.TREINO);
    }

    /** Uma partida que empata sozinha pelas regras dadas. */
    public Partida(Socio brancas, Socio pretas, Tabuleiro posicao, Cor vez,
                   List<RegraDeEmpate> regras) {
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
        if (regras == null) {
            throw new IllegalArgumentException("faltam as regras de empate");
        }
        this.brancas = brancas;
        this.pretas = pretas;
        this.inicio = posicao.copiar();
        this.primeiraVez = vez;
        this.tabuleiro = posicao.copiar();     // quem montou a posição não mexe nesta
        this.vez = vez;
        this.sumula = new Sumula(vez);
        this.regras = List.copyOf(regras);
        repeticoes.contar(tabuleiro, vez);     // a de saída também conta
    }

    public Socio getBrancas() {
        return brancas;
    }

    public Socio getPretas() {
        return pretas;
    }

    @Override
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
    @Override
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
        String jogada = anotar(peca, lance);         // antes de mover
        Tabuleiro antes = tabuleiro.copiar();
        Optional<Peca> vitima = tabuleiro.mover(lance);   // se ele recusar, nada abaixo roda
        anteriores.empilhar(antes);
        sumula.anotar(lance, jogada, vitima.isPresent() || peca.getTipo() == TipoPeca.PEAO);
        vitima.ifPresent(capturadas::add);
        vez = vez.adversaria();
        repeticoes.contar(tabuleiro, vez);           // depois de a vez passar
    }

    /**
     * Volta um lance: tabuleiro, súmula, capturadas, vez e contagem das posições. Um empate
     * pedido também volta atrás. Devolve o lance desfeito, ou vazio se não havia nenhum.
     */
    @Override
    public Optional<Lance> desfazer() {
        Optional<Tabuleiro> anterior = anteriores.desempilhar();
        if (anterior.isEmpty()) return Optional.empty();
        repeticoes.descontar(tabuleiro, vez);        // antes de trocar o tabuleiro
        if (anterior.get().pecas().size() > tabuleiro.pecas().size()) {
            capturadas.removeLast();
        }
        tabuleiro = anterior.get();
        vez = vez.adversaria();
        empatePedido = false;
        Lance lance = sumula.apagarUltima();
        desfeitos.empilhar(lance);
        return Optional.of(lance);
    }

    /** Joga de novo o último lance desfeito. Vazio se não há o que refazer. */
    public Optional<Lance> refazer() {
        Optional<Lance> lance = desfeitos.desempilhar();
        lance.ifPresent(this::registrar);
        return lance;
    }

    /** Quantas vezes a posição de agora já apareceu nesta partida, contando esta. */
    @Override
    public int repeticoes() {
        return repeticoes.vezes(tabuleiro, vez);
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
    private String anotar(Peca peca, Lance lance) {
        if (tabuleiro.ehRoque(lance)) {
            return lance.destino().coluna() > lance.origem().coluna() ? "O-O" : "O-O-O";
        }
        return peca.notacao(lance.destino(), tabuleiro.vitima(lance).isPresent())
                + (lance.promocao() == null ? "" : "=" + lance.promocao().getLetra());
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
    @Override
    public Situacao getSituacao() {
        if (lancesDasPecas().isEmpty()) {
            if (!estaEmXeque()) return Situacao.EMPATE;         // afogamento
            return vez == Cor.PRETAS ? Situacao.VITORIA_BRANCAS : Situacao.VITORIA_PRETAS;
        }
        boolean empate = empatePedido
                || regras.stream().anyMatch(regra -> regra.vale(this));
        return empate ? Situacao.EMPATE : Situacao.EM_ANDAMENTO;
    }

    public boolean acabou() {
        return getSituacao() != Situacao.EM_ANDAMENTO;
    }

    /** Todos os lances que quem tem a vez pode jogar, em ordem. Partida acabada, nenhum. */
    @Override
    public List<Lance> lancesValidos() {
        return acabou() ? List.of() : lancesDasPecas();
    }

    /** Só os lances válidos que passam no critério: lancesValidos(lance -> partida.valorDaCaptura(lance) >= 5). */
    public List<Lance> lancesValidos(Predicate<Lance> criterio) {
        return lancesValidos().stream().filter(criterio).toList();
    }

    /** O valor da peça que o lance captura, ou 0. */
    public int valorDaCaptura(Lance lance) {
        return tabuleiro.vitima(lance)
                .map(Peca::getValor)
                .orElse(0);
    }

    /** O que cada peça de quem tem a vez pode fazer. O tabuleiro já recusa o que deixa o rei em xeque. */
    private List<Lance> lancesDasPecas() {
        return tabuleiro.pecas(vez).stream()
                .map(Peca::getPosicao)
                .flatMap(origem -> tabuleiro.lancesDe(origem).stream())
                .sorted()                            // usa o compareTo do Lance
                .toList();
    }

    /** Outra partida na mesma posição, com os mesmos lances. Os desfeitos não vão junto. */
    public Partida copiar() {
        Partida copia = new Partida(brancas, pretas, inicio, primeiraVez, regras);
        for (Lance lance : sumula.lances()) {
            copia.registrar(lance);                  // já foi aceito uma vez
        }
        copia.empatePedido = empatePedido;
        return copia;
    }

    public int numeroDeLances() {
        return sumula.tamanho();
    }

    /** Os lances jogados, em ordem, numa lista que não aceita mudanças. */
    public List<Lance> historico() {
        return sumula.lances();
    }

    /** O último lance jogado; vazio numa partida sem lances. */
    public Optional<Lance> ultimoLance() {
        return sumula.ultimo();
    }

    /** As peças capturadas, na ordem em que saíram, numa lista que não aceita mudanças. */
    public List<Peca> capturadas() {
        return List.copyOf(capturadas);
    }

    /** A súmula em texto: "1. e4 e5 2. Cf3". */
    public String notacao() {
        return sumula.toString();
    }

    /** Quantos lances seguidos, das duas cores, sem captura e sem peão andar. */
    @Override
    public int semProgresso() {
        return sumula.semProgresso();
    }

    /** O número do lance que vem agora. */
    public int numeroDoLance() {
        return sumula.numeroDoLance();
    }

    /** As peças que estão no tabuleiro, da casa a8 à h1. */
    @Override
    public List<Peca> pecas() {
        return tabuleiro.pecas();
    }

    /** O material que a cor ainda tem no tabuleiro. */
    @Override
    public int material(Cor cor) {
        return tabuleiro.material(cor);
    }

    /** A posição de agora em FEN: cole o texto num teste e ela volta. */
    public String paraFen() {
        return Fen.escrever(tabuleiro, vez);
    }

    /** Outra partida, com os mesmos sócios, na posição em que esta começou. */
    Partida doComeco() {
        return new Partida(brancas, pretas, inicio, primeiraVez, List.of());
    }

    /** Uma cópia do tabuleiro de agora, para quem quer olhar sem mexer na partida. */
    Tabuleiro tabuleiro() {
        return tabuleiro.copiar();
    }

    /** O desenho do tabuleiro desta partida. */
    public String desenhar() {
        return tabuleiro.toString();
    }

    /** "Ana (brancas) x Davi (pretas), 3 lances, vez das pretas", "..., empate" ou "..., xeque-mate das brancas". */
    @Override
    public String toString() {
        int total = sumula.tamanho();
        return brancas + " (brancas) x " + pretas + " (pretas), " + total
                + (total == 1 ? " lance" : " lances")
                + switch (getSituacao()) {
                    case EMPATE -> ", empate";
                    case EM_ANDAMENTO -> ", vez das " + vez;
                    default -> ", xeque-mate das " + vez.adversaria();
                };
    }
}
