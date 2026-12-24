package aula18;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Uma partida de xadrez entre dois sócios, agora com listas.
 * Composição: a partida cria o próprio tabuleiro, o próprio histórico e a própria lista de
 * peças capturadas, e não entrega nenhum dos três para fora. Agregação: os sócios vêm de fora.
 * Invariantes: a vez alterna a cada lance aceito; o histórico tem só os lances aceitos, em ordem;
 * as capturadas são as peças que saíram do tabuleiro, na ordem em que saíram.
 */
public class Partida {
    private final Socio brancas;
    private final Socio pretas;
    private final Tabuleiro tabuleiro;
    private final List<Lance> lances = new ArrayList<>();
    private final List<String> sumula = new ArrayList<>();   // a súmula
    private final List<Peca> capturadas = new ArrayList<>();
    private Cor vez = Cor.BRANCAS;

    public Partida(Socio brancas, Socio pretas) {
        if (brancas == null || pretas == null) {
            throw new IllegalArgumentException("a partida precisa de dois sócios");
        }
        if (brancas.equals(pretas)) {
            throw new IllegalArgumentException(
                    "ninguém joga contra si mesmo: " + brancas);
        }
        this.brancas = brancas;
        this.pretas = pretas;
        this.tabuleiro = Tabuleiro.posicaoInicial();   // a partida cria o seu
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
     * @throws LanceIlegalException se a casa de origem está vazia, a peça é do adversário
     *         ou o tabuleiro recusa; a mensagem diz qual foi o caso
     * @throws IllegalArgumentException se não há lance (null)
     */
    public void jogar(Lance lance) {
        if (lance == null) {
            throw new IllegalArgumentException("falta o lance");
        }
        Peca peca = tabuleiro.pecaEm(lance.origem());
        if (peca == null) {
            throw new LanceIlegalException(lance, "a casa " + lance.origem() + " está vazia");
        }
        if (!peca.ehDaCor(vez)) {
            throw new LanceIlegalException(lance, "a vez é das " + vez);
        }
        Peca alvo = tabuleiro.pecaEm(lance.destino());
        String jogada = anotar(peca, lance, alvo != null);   // antes de mover
        tabuleiro.mover(lance);                      // se ele recusar, nada abaixo roda
        lances.add(lance);
        sumula.add(jogada);
        if (alvo != null) {
            capturadas.add(alvo);
        }
        vez = vez.adversaria();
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

    /** Pergunta ao tabuleiro, sem entregá-lo: a partida repassa o pedido (delegação). */
    public Peca pecaEm(String casa) {
        return tabuleiro.pecaEm(casa);
    }

    /** As casas para onde a peça da casa pode ir agora (delegação). */
    public List<Posicao> movimentosValidos(String casa) {
        return tabuleiro.movimentosValidos(casa);
    }

    /** Todos os lances que quem tem a vez pode jogar, na ordem natural do Lance. */
    public List<Lance> lancesValidos() {
        List<Lance> validos = new ArrayList<>();
        for (int l = 0; l < Tabuleiro.TAMANHO; l++) {
            for (int c = 0; c < Tabuleiro.TAMANHO; c++) {
                Posicao origem = new Posicao(l, c);
                Peca peca = tabuleiro.pecaEm(origem);
                if (peca == null || !peca.ehDaCor(vez)) continue;
                for (Posicao destino : tabuleiro.movimentosValidos(origem)) {
                    validos.add(new Lance(origem, destino));
                }
            }
        }
        Collections.sort(validos);                 // usa o compareTo do Lance
        return validos;
    }

    /** Outra partida na mesma posição: refaz os lances, e nada é compartilhado. */
    public Partida copiar() {
        Partida copia = new Partida(brancas, pretas);
        for (Lance lance : lances) {
            copia.jogar(lance);
        }
        return copia;
    }

    public int numeroDeLances() {
        return lances.size();
    }

    /** Os lances jogados, em ordem, numa lista que não aceita mudanças. */
    public List<Lance> historico() {
        return List.copyOf(lances);
    }

    /** O último lance jogado, ou null numa partida sem lances. */
    public Lance ultimoLance() {
        return lances.isEmpty() ? null : lances.getLast();
    }

    /** As peças capturadas, na ordem em que saíram, numa lista que não aceita mudanças. */
    public List<Peca> capturadas() {
        return List.copyOf(capturadas);
    }

    /** Os tipos das peças que a cor perdeu, da mais forte à mais fraca (a ordem do enum). */
    public List<TipoPeca> perdidas(Cor cor) {
        List<TipoPeca> tipos = new ArrayList<>();
        for (Peca peca : capturadas) {
            if (peca.ehDaCor(cor)) {
                tipos.add(peca.getTipo());
            }
        }
        Collections.sort(tipos);
        return tipos;
    }

    /** A súmula: os lances numerados, dois por número, na notação algébrica: "1. e4 e5 2. Cf3". */
    public String notacao() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sumula.size(); i++) {
            if (i % 2 == 0) {
                if (i > 0) sb.append(' ');
                sb.append(i / 2 + 1).append(". ");
            } else {
                sb.append(' ');
            }
            sb.append(sumula.get(i));
        }
        return sb.toString();
    }

    /** O material que a cor ainda tem no tabuleiro. */
    public int material(Cor cor) {
        return tabuleiro.material(cor);
    }

    /** O desenho do tabuleiro desta partida. */
    public String desenhar() {
        return tabuleiro.toString();
    }

    /** "Ana (brancas) x Davi (pretas), 3 lances, vez das pretas". */
    @Override
    public String toString() {
        int total = lances.size();
        return brancas + " (brancas) x " + pretas + " (pretas), " + total
                + (total == 1 ? " lance" : " lances") + ", vez das " + vez;
    }
}
