package aula21;

// Igual à classe da aula 20. O que a aula 21 traz está em Pilha, Extremos, Partida, Pessoa e PorCaptura.

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * O tabuleiro da aula 7, com a constante TAMANHO no lugar dos 8 e 7 soltos,
 * a Cor e o TipoPeca no lugar das Strings, e o material de cada lado.
 * Invariantes: cada casa tem no máximo uma peça; a peça que está na casa (l, c)
 * tem a posição (l, c); o rei nunca sai do tabuleiro.
 */
public class Tabuleiro {

    /** Linhas e colunas do tabuleiro de xadrez. */
    public static final int TAMANHO = 8;

    /** As peças da primeira e da última fileira, da coluna a à coluna h. */
    private static final TipoPeca[] NOBRES = {
        TipoPeca.TORRE, TipoPeca.CAVALO, TipoPeca.BISPO, TipoPeca.DAMA,
        TipoPeca.REI, TipoPeca.BISPO, TipoPeca.CAVALO, TipoPeca.TORRE
    };

    /** A coluna em que o rei começa a partida: a coluna e. */
    private static final int COLUNA_DO_REI = 4;

    private final Peca[][] casas = new Peca[TAMANHO][TAMANHO];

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
        for (Peca peca : pecas()) {
            copia.colocar(peca.copiar());
        }
        return copia;
    }

    /** As peças do tabuleiro, da casa a8 à h1. */
    List<Peca> pecas() {
        List<Peca> todas = new ArrayList<>();
        for (Peca[] linha : casas) {
            for (Peca peca : linha) {
                if (peca != null) todas.add(peca);
            }
        }
        return todas;
    }

    /** O rei desta cor está atacado? Sem rei no tabuleiro, não há xeque. */
    public boolean estaEmXeque(Cor cor) {
        Posicao rei = casaDoRei(cor);
        return rei != null && casasAtacadas(cor.adversaria()).contains(rei);
    }

    /**
     * As casas em que alguma peça desta cor poderia capturar agora, cada uma uma vez só.
     * Entram as casas vazias e também as das próprias peças: uma peça protegida está
     * numa casa atacada, e o rei adversário não pode tomá-la.
     */
    public Set<Posicao> casasAtacadas(Cor cor) {
        Set<Posicao> atacadas = new HashSet<>();
        for (Peca peca : pecas()) {
            if (!peca.ehDaCor(cor)) continue;
            for (int l = 0; l < TAMANHO; l++) {
                for (int c = 0; c < TAMANHO; c++) {
                    Posicao casa = new Posicao(l, c);
                    if (peca.capturaEm(casa) && caminhoLivre(peca.getPosicao(), casa)) {
                        atacadas.add(casa);            // repetida, o conjunto ignora
                    }
                }
            }
        }
        return atacadas;
    }

    /** O lance deixaria atacado o rei de quem joga? Ensaia numa cópia, sem outras perguntas. */
    private boolean deixaOReiEmXeque(Peca peca, Posicao destino) {
        Tabuleiro ensaio = copiar();
        ensaio.levar(ensaio.pecaEm(peca.getPosicao()), destino);
        return ensaio.estaEmXeque(peca.getCor());
    }

    /** A casa do rei de uma cor, ou null se ele não está no tabuleiro. */
    private Posicao casaDoRei(Cor cor) {
        for (Peca peca : pecas()) {
            if (peca instanceof Rei && peca.ehDaCor(cor)) return peca.getPosicao();
        }
        return null;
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
     * qualquer casa: quando o lance é recusado, o tabuleiro fica como estava.
     *
     * @throws LanceIlegalException se a casa de origem está vazia ou algo impede o lance
     */
    public void mover(Lance lance) {
        Posicao origem = lance.origem();
        Posicao destino = lance.destino();
        Peca peca = pecaEm(origem);
        if (peca == null) {
            throw new LanceIlegalException(lance, "a casa " + origem + " está vazia");
        }
        String motivo = impedimento(peca, destino);
        if (!motivo.isEmpty()) {
            throw new LanceIlegalException(lance, motivo);
        }
        Peca alvo = pecaEm(destino);
        if (alvo != null) {
            alvo.serCapturada();
        }
        if (ehRoque(lance)) {                          // antes de o rei sair da casa
            Posicao aoLado = new Posicao(origem.linha(),
                    (origem.coluna() + destino.coluna()) / 2);
            levar(pecaEm(cantoDoRoque(origem, destino)), aoLado);
        }
        levar(peca, destino);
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
    private String impedimento(Peca peca, Posicao destino) {
        if (peca instanceof Rei rei && rei.pedeRoque(destino)) {
            return impedimentoDoRoque(rei, destino);
        }
        Posicao origem = peca.getPosicao();
        String quem = peca.getTipo().getNome() + " de " + origem;
        Peca alvo = pecaEm(destino);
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
        if (deixaOReiEmXeque(peca, destino)) {
            return "o rei das " + peca.getCor() + " ficaria em xeque";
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
        List<Posicao> destinos = new ArrayList<>();
        Peca peca = pecaEm(origem);
        if (peca == null) return destinos;
        for (int l = 0; l < TAMANHO; l++) {
            for (int c = 0; c < TAMANHO; c++) {
                Posicao destino = new Posicao(l, c);
                if (impedimento(peca, destino).isEmpty()) {
                    destinos.add(destino);
                }
            }
        }
        return destinos;
    }

    public List<Posicao> movimentosValidos(String casa) {
        return movimentosValidos(Posicao.de(casa));
    }

    public void mover(String lance) {
        mover(Lance.de(lance));
    }

    /** As casas das torres de uma cor que ainda não se mexeram: o roque pergunta isto. */
    public List<Posicao> torresSemMover(Cor cor) {
        List<Posicao> paradas = new ArrayList<>();
        for (Peca[] linha : casas) {
            for (Peca peca : linha) {
                if (peca instanceof Torre torre && torre.ehDaCor(cor)
                        && !torre.jaSeMoveu()) {
                    paradas.add(torre.getPosicao());
                }
            }
        }
        return paradas;
    }

    /** Quantas peças de uma cor estão no tabuleiro. */
    public int contarPecas(Cor cor) {
        int total = 0;
        for (Peca[] linha : casas) {
            for (Peca peca : linha) {
                if (peca != null && peca.ehDaCor(cor)) total++;
            }
        }
        return total;
    }

    /** A soma dos valores das peças de uma cor: 39 na posição inicial (o rei vale 0). */
    public int material(Cor cor) {
        int total = 0;
        for (Peca[] linha : casas) {
            for (Peca peca : linha) {
                if (peca != null && peca.ehDaCor(cor)) total += peca.getTipo().getValor();
            }
        }
        return total;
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
