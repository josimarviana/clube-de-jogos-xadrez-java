package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

/**
 * O computador que olha alguns lances à frente (minimax). Supõe que o adversário também
 * joga o melhor que pode, e a nota no fim da conta é só o material. Com notas iguais,
 * fica o primeiro lance na ordem natural.
 */
public class JogadorQuePensa implements Jogador {
    private static final int MATE = 100_000;         // mais do que qualquer material
    private final int profundidade;

    /** @throws IllegalArgumentException se não olha nem um lance à frente */
    public JogadorQuePensa(int profundidade) {
        if (profundidade < 1) {
            throw new IllegalArgumentException(
                    "é preciso olhar ao menos 1 lance: " + profundidade);
        }
        this.profundidade = profundidade;
    }

    @Override
    public String getNome() {
        return "Pensa " + profundidade;
    }

    @Override
    public Lance escolherLance(Partida copia) {
        return melhorLance(copia);
    }

    /**
     * O melhor lance de quem tem a vez. Joga e volta no próprio jogo recebido, que termina
     * na mesma posição em que começou.
     *
     * @throws IllegalStateException se não há lance
     */
    Lance melhorLance(Jogo jogo) {
        Lance melhor = null;
        int melhorNota = 0;
        for (Lance lance : jogo.lancesValidos()) {
            int nota = notaDepoisDe(jogo, lance, profundidade);
            if (melhor == null || nota > melhorNota) {
                melhor = lance;
                melhorNota = nota;
            }
        }
        if (melhor == null) {
            throw new IllegalStateException("não há lance válido");
        }
        return melhor;
    }

    /** A nota do lance para quem o joga: o contrário da nota de quem responde. */
    private int notaDepoisDe(Jogo jogo, Lance lance, int restam) {
        jogo.jogar(lance);
        int nota = -nota(jogo, restam - 1);
        jogo.desfazer();
        return nota;
    }

    /** A nota da posição para quem tem a vez. */
    private int nota(Jogo jogo, int restam) {
        Situacao situacao = jogo.getSituacao();
        if (situacao == Situacao.EMPATE) return 0;
        if (situacao != Situacao.EM_ANDAMENTO) {
            return -(MATE + restam);                 // levou mate; quanto antes, pior
        }
        if (restam == 0) {
            Cor vez = jogo.getVez();
            return jogo.material(vez) - jogo.material(vez.adversaria());
        }
        int melhor = -Integer.MAX_VALUE;
        for (Lance lance : jogo.lancesValidos()) {
            melhor = Math.max(melhor, notaDepoisDe(jogo, lance, restam));
        }
        return melhor;
    }
}
