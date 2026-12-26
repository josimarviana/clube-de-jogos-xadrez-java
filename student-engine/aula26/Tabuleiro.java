package aula26;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * O tabuleiro da aula 7, com a constante TAMANHO no lugar dos 8 e 7 soltos,
 * a Cor e o TipoPeca no lugar das Strings, e o material de cada lado.
 * Invariantes: cada casa tem no máximo uma peça; a peça que está na casa (l, c)
 * tem a posição (l, c); o rei nunca sai do tabuleiro.
 */
public class Tabuleiro {

    /** Linhas e colunas do tabuleiro de xadrez. */
    public static final int TAMANHO = 8;

    /** As 64 casas, da a8 à h1, numa lista que não aceita mudanças. */
    public static final List<Posicao> CASAS = IntStream.range(0, TAMANHO * TAMANHO)
            .mapToObj(i -> new Posicao(i / TAMANHO, i % TAMANHO))
            .toList();

    /** As peças da primeira e da última fileira, da coluna a à coluna h. */
    private static final TipoPeca[] NOBRES = {
        TipoPeca.TORRE, TipoPeca.CAVALO, TipoPeca.BISPO, TipoPeca.DAMA,
        TipoPeca.REI, TipoPeca.BISPO, TipoPeca.CAVALO, TipoPeca.TORRE
    };

    /** A coluna em que o rei começa a partida: a coluna e. */
    private static final int COLUNA_DO_REI = 4;

    /** O que um peão pode virar, da mais valiosa à menos. */
    private static final List<TipoPeca> PROMOCOES =
            List.of(TipoPeca.DAMA, TipoPeca.TORRE, TipoPeca.BISPO, TipoPeca.CAVALO);

    private final Peca[][] casas = new Peca[TAMANHO][TAMANHO];

    /** A casa que um peão pulou no último lance, ou null. Vale por um lance só. */
    private Posicao passagem;

    /** As 32 peças na casa de início da partida. */
    public static Tabuleiro posicaoInicial() {
        Tabuleiro t = new Tabuleiro();
        int ultima = TAMANHO - 1;
        for (int c = 0; c < TAMANHO; c++) {
            t.colocar(Peca.nova(NOBRES[c], Cor.PRETAS, new Posicao(0, c)));
            t.colocar(Peca.nova(TipoPeca.PEAO, Cor.PRETAS, new Posicao(1, c)));
            t.colocar(Peca.nova(TipoPeca.PEAO, Cor.BRANCAS, new Posicao(ultima - 1, c)));
            t.colocar(Peca.nova(NOBRES[c], Cor.BRANCAS, new Posicao(ultima, c)));
        }
        return t;
    }

    /** Outro tabuleiro com peças iguais: mexer em um não muda o outro. */
    public Tabuleiro copiar() {
        Tabuleiro copia = new Tabuleiro();
        pecas().stream().map(Peca::copiar).forEach(copia::colocar);
        copia.passagem = passagem;
        return copia;
    }

    /** As peças do tabuleiro, da casa a8 à h1. */
    List<Peca> pecas() {
        return Arrays.stream(casas)                    // oito linhas
                .flatMap(Arrays::stream)               // 64 casas
                .filter(Objects::nonNull)
                .toList();
    }

    /** As peças de uma cor, na mesma ordem. */
    List<Peca> pecas(Cor cor) {
        return pecas().stream().filter(peca -> peca.ehDaCor(cor)).toList();
    }

    /** O rei desta cor está atacado? Sem rei no tabuleiro, não há xeque. */
    public boolean estaEmXeque(Cor cor) {
        Set<Posicao> atacadas = casasAtacadas(cor.adversaria());
        return casaDoRei(cor).filter(atacadas::contains).isPresent();
    }

    /**
     * As casas em que alguma peça desta cor poderia capturar agora, cada uma uma vez só.
     * Entram as casas vazias e também as das próprias peças: uma peça protegida está
     * numa casa atacada, e o rei adversário não pode tomá-la.
     */
    public Set<Posicao> casasAtacadas(Cor cor) {
        return pecas(cor).stream()
                .flatMap(peca -> CASAS.stream().filter(casa -> ataca(peca, casa)))
                .collect(Collectors.toSet());          // repetida, o conjunto ignora
    }

    private boolean ataca(Peca peca, Posicao casa) {
        return peca.capturaEm(casa) && caminhoLivre(peca.getPosicao(), casa);
    }

    /** O lance deixaria atacado o rei de quem joga? Ensaia numa cópia, sem outras perguntas. */
    private boolean deixaOReiEmXeque(Peca peca, Lance lance) {
        Tabuleiro ensaio = copiar();
        ensaio.aplicar(lance);                         // o lance inteiro, como o mover
        return ensaio.estaEmXeque(peca.getCor());
    }

    /** A casa do rei de uma cor; vazio se ele não está no tabuleiro. */
    private Optional<Posicao> casaDoRei(Cor cor) {
        return pecas(cor).stream()
                .filter(peca -> peca.getTipo() == TipoPeca.REI)
                .map(Peca::getPosicao)
                .findFirst();
    }

    /** Põe uma peça na casa que ela diz ter. Recusa peça nula, capturada ou casa ocupada. */
    public void colocar(Peca peca) {
        if (peca == null || !peca.estaEmJogo()) {
            throw new IllegalArgumentException("só uma peça em jogo entra no tabuleiro");
        }
        Posicao p = peca.getPosicao();
        if (casas[p.linha()][p.coluna()] != null) {
            throw new IllegalArgumentException("a casa " + p + " já está ocupada");
        }
        casas[p.linha()][p.coluna()] = peca;
    }

    /** A peça da casa, ou null se a casa está vazia. */
    public Peca pecaEm(Posicao p) {
        return casas[p.linha()][p.coluna()];
    }

    public Peca pecaEm(String casa) {
        return pecaEm(Posicao.de(casa));
    }

    public boolean estaVazia(String casa) {
        return pecaEm(casa) == null;
    }

    /**
     * Faz o lance. Peça adversária no destino é capturada. Confere tudo antes de mexer em
     * qualquer casa: quando o lance é recusado, o tabuleiro fica como estava. Devolve a peça
     * capturada, se houve uma.
     *
     * @throws LanceIlegalException se a casa de origem está vazia ou algo impede o lance
     */
    public Optional<Peca> mover(Lance lance) {
        Posicao origem = lance.origem();
        Peca peca = pecaEm(origem);
        if (peca == null) {
            throw new LanceIlegalException(lance, "a casa " + origem + " está vazia");
        }
        String motivo = impedimento(peca, lance);
        if (!motivo.isEmpty()) {
            throw new LanceIlegalException(lance, motivo);
        }
        Optional<Peca> vitima = aplicar(lance);
        vitima.ifPresent(Peca::serCapturada);
        return vitima;
    }

    /** Tudo o que o lance faz no tabuleiro, sem perguntar se vale. Devolve quem saiu. */
    private Optional<Peca> aplicar(Lance lance) {
        Posicao origem = lance.origem();
        Posicao destino = lance.destino();
        Peca peca = pecaEm(origem);
        Optional<Peca> vitima = vitima(lance);
        vitima.map(Peca::getPosicao).ifPresent(this::esvaziar);
        if (ehRoque(lance)) {                          // antes de o rei sair da casa
            Posicao aoLado = new Posicao(origem.linha(),
                    (origem.coluna() + destino.coluna()) / 2);
            levar(pecaEm(cantoDoRoque(origem, destino)), aoLado);
        }
        boolean duas = peca instanceof Peao peao && peao.andaDuas(destino);
        levar(peca, destino);
        passagem = duas ? new Posicao((origem.linha() + destino.linha()) / 2, origem.coluna()) : null;
        if (lance.promocao() != null) {
            esvaziar(destino);                         // sai o peão, entra a peça escolhida
            Peca nova = Peca.nova(lance.promocao(), peca.getCor(), destino);
            nova.darPorMovida();
            colocar(nova);
        }
        return vitima;
    }

    /**
     * A peça que o lance captura; vazio se nenhuma. Quase sempre é a que está no destino. No en
     * passant, é o peão ao lado: na linha de onde se sai, na coluna para onde se vai.
     */
    public Optional<Peca> vitima(Lance lance) {
        Posicao destino = lance.destino();
        if (destino.equals(passagem) && pecaEm(lance.origem()) instanceof Peao peao
                && peao.capturaEm(destino)) {
            return Optional.ofNullable(
                    pecaEm(new Posicao(lance.origem().linha(), destino.coluna())));
        }
        return Optional.ofNullable(pecaEm(destino));
    }

    /** A casa em que um peão pode ser tomado de passagem agora. */
    public Optional<Posicao> passagem() {
        return Optional.ofNullable(passagem);
    }

    /** Para quem monta uma posição: o último lance foi um avanço duplo por esta casa. */
    void deixarPassagem(Posicao casa) {
        passagem = casa;
    }

    /** Alguma peça desta cor pode mesmo tomar de passagem, sem deixar o rei em xeque? */
    boolean podeTomarDePassagem(Cor cor) {
        return passagem != null && pecas(cor).stream()
                .filter(peca -> peca.getTipo() == TipoPeca.PEAO && peca.capturaEm(passagem))
                .anyMatch(peca -> movimentosValidos(peca.getPosicao()).contains(passagem));
    }

    private void esvaziar(Posicao casa) {
        casas[casa.linha()][casa.coluna()] = null;
    }

    /** Tira a peça da casa em que está e a põe no destino. As regras já foram conferidas. */
    private void levar(Peca peca, Posicao destino) {
        Posicao origem = peca.getPosicao();
        casas[origem.linha()][origem.coluna()] = null;
        casas[destino.linha()][destino.coluna()] = peca;
        peca.irPara(destino);
    }

    /** O lance é um pedido de roque? Se o roque vale, é outra pergunta. */
    public boolean ehRoque(Lance lance) {
        return pecaEm(lance.origem()) instanceof Rei rei && rei.pedeRoque(lance.destino());
    }

    /** O canto da torre que roca: o da direita se o rei vai para a direita. */
    private static Posicao cantoDoRoque(Posicao origem, Posicao destino) {
        int coluna = destino.coluna() > origem.coluna() ? TAMANHO - 1 : 0;
        return new Posicao(origem.linha(), coluna);
    }

    /**
     * O que impede o roque, ou "" se nada impede. O rei não roca em xeque, nem passa por
     * casa atacada, nem para numa.
     */
    private String impedimentoDoRoque(Rei rei, Posicao destino) {
        Posicao origem = rei.getPosicao();
        int fileiraInicial = rei.ehDaCor(Cor.BRANCAS) ? TAMANHO - 1 : 0;
        if (rei.jaSeMoveu() || !origem.equals(new Posicao(fileiraInicial, COLUNA_DO_REI))) {
            return "o rei já saiu do lugar";
        }
        Posicao canto = cantoDoRoque(origem, destino);
        if (!torresSemMover(rei.getCor()).contains(canto)) {
            return "não há em " + canto + " uma torre que nunca se mexeu";
        }
        if (!caminhoLivre(origem, canto)) {
            return "há uma peça entre " + origem + " e " + canto;
        }
        Set<Posicao> atacadas = casasAtacadas(rei.getCor().adversaria());
        if (atacadas.contains(origem)) return "o rei não roca em xeque";
        Posicao aoLado = new Posicao(origem.linha(), (origem.coluna() + destino.coluna()) / 2);
        for (Posicao casa : List.of(aoLado, destino)) {
            if (atacadas.contains(casa)) return "o rei não roca pela casa atacada " + casa;
        }
        return "";
    }

    /**
     * As regras que valem para qualquer peça ficam aqui; o jeito de andar e de capturar,
     * quem responde é a própria peça. Devolve o que impede o lance, ou "" se nada impede.
     */
    private String impedimento(Peca peca, Lance lance) {
        Posicao destino = lance.destino();
        String escolha = impedimentoDaEscolha(peca, lance);
        if (!escolha.isEmpty()) return escolha;
        if (peca instanceof Rei rei && rei.pedeRoque(destino)) {
            return impedimentoDoRoque(rei, destino);
        }
        Posicao origem = peca.getPosicao();
        String quem = peca.getTipo().getNome() + " de " + origem;
        Peca alvo = vitima(lance).orElse(null);
        if (alvo == null) {
            if (!peca.alcanca(destino)) return quem + " não chega a " + destino;
        } else {
            if (alvo.ehDaCor(peca.getCor())) {
                return destino + " já tem uma peça das " + alvo.getCor();
            }
            if (alvo.getTipo() == TipoPeca.REI) return "o rei não pode ser capturado";
            if (!peca.capturaEm(destino)) return quem + " não captura em " + destino;
        }
        if (!caminhoLivre(origem, destino)) {
            return "há uma peça entre " + origem + " e " + destino;
        }
        if (deixaOReiEmXeque(peca, lance)) {
            return "o rei das " + peca.getCor() + " ficaria em xeque";
        }
        return "";
    }

    /** O peão que chega ao fim precisa dizer o que vira; ninguém mais pode dizer. */
    private String impedimentoDaEscolha(Peca peca, Lance lance) {
        boolean promove = peca instanceof Peao peao && peao.chegaAoFim(lance.destino());
        if (promove && lance.promocao() == null) {
            return "falta dizer o que o peão vira, como em " + lance + "=D";
        }
        if (!promove && lance.promocao() != null) {
            return "só um peão que chega ao fim é promovido";
        }
        return "";
    }

    /** Em linha reta ou na diagonal, as casas do meio têm de estar vazias. O L do cavalo não tem meio. */
    private boolean caminhoLivre(Posicao origem, Posicao destino) {
        int dl = destino.linha() - origem.linha();
        int dc = destino.coluna() - origem.coluna();
        if (dl != 0 && dc != 0 && Math.abs(dl) != Math.abs(dc)) return true;
        int passoL = Integer.signum(dl);
        int passoC = Integer.signum(dc);
        int l = origem.linha() + passoL;
        int c = origem.coluna() + passoC;
        while (l != destino.linha() || c != destino.coluna()) {
            if (casas[l][c] != null) return false;
            l += passoL;
            c += passoC;
        }
        return true;
    }

    /** As casas para onde a peça da casa pode ir agora, da fileira 8 para a 1. Vazia se não há peça. */
    public List<Posicao> movimentosValidos(Posicao origem) {
        return lancesDe(origem).stream().map(Lance::destino).distinct().toList();
    }

    /** Os lances da peça da casa. O peão que chega ao fim tem quatro para cada destino. */
    List<Lance> lancesDe(Posicao origem) {
        Peca peca = pecaEm(origem);
        if (peca == null) return List.of();
        return CASAS.stream()
                .filter(casa -> !casa.equals(origem))
                .flatMap(casa -> escolhas(peca, casa).stream())
                .filter(lance -> impedimento(peca, lance).isEmpty())
                .toList();
    }

    private static List<Lance> escolhas(Peca peca, Posicao destino) {
        Posicao origem = peca.getPosicao();
        if (peca instanceof Peao peao && peao.chegaAoFim(destino)) {
            return PROMOCOES.stream().map(tipo -> new Lance(origem, destino, tipo)).toList();
        }
        return List.of(new Lance(origem, destino));
    }

    public List<Posicao> movimentosValidos(String casa) {
        return movimentosValidos(Posicao.de(casa));
    }

    public void mover(String lance) {
        mover(Lance.de(lance));
    }

    /** As casas das torres de uma cor que ainda não se mexeram: o roque pergunta isto. */
    public List<Posicao> torresSemMover(Cor cor) {
        return pecas(cor).stream()
                .filter(peca -> peca.getTipo() == TipoPeca.TORRE)
                .filter(Predicate.not(Peca::jaSeMoveu))
                .map(Peca::getPosicao)
                .toList();
    }

    /** Quantas peças de uma cor estão no tabuleiro. */
    public int contarPecas(Cor cor) {
        return pecas(cor).size();
    }

    /** A soma dos valores das peças de uma cor: 39 na posição inicial (o rei vale 0). */
    public int material(Cor cor) {
        return pecas(cor).stream().mapToInt(Peca::getValor).sum();
    }

    /** Fileiras 8 a 1, colunas a a h, '.' na casa vazia. */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int l = 0; l < TAMANHO; l++) {
            sb.append(TAMANHO - l).append(' ');
            for (int c = 0; c < TAMANHO; c++) {
                Peca peca = casas[l][c];
                sb.append(peca == null ? '.' : peca.simbolo());
                if (c < TAMANHO - 1) sb.append(' ');
            }
            sb.append('\n');
        }
        sb.append(' ');
        for (int c = 0; c < TAMANHO; c++) {
            sb.append(' ').append((char) (Notacao.PRIMEIRA_COLUNA + c));
        }
        return sb.toString();
    }
}
