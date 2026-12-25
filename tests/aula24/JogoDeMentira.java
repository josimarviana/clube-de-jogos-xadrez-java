package aula24;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Um jogo pequeno, desenhado à mão, para testar quem pensa sem precisar de xadrez. Cada
 * posição tem um nome: "" no começo, "a" depois do lance a, "ab" depois da resposta b.
 * Cada fim vale um número, o material das brancas, ou uma Situacao.
 */
class JogoDeMentira implements Jogo {
    private final Map<String, Object> fins;
    private final Deque<Lance> jogados = new ArrayDeque<>();
    private String agora = "";
    int visitas = 0;

    JogoDeMentira(Map<String, Object> fins) {
        this.fins = new TreeMap<>(fins);
    }

    /** O lance "a" é a1a2; o "b", b1b2. */
    static Lance lance(char nome) {
        return Lance.de(nome + "1" + nome + "2");
    }

    @Override
    public List<Lance> lancesValidos() {
        return fins.keySet().stream()
                .filter(fim -> fim.startsWith(agora) && fim.length() > agora.length())
                .map(fim -> lance(fim.charAt(agora.length())))
                .distinct()
                .toList();
    }

    @Override
    public void jogar(Lance lance) {
        if (!lancesValidos().contains(lance)) {
            throw new LanceIlegalException(lance, "não está no desenho");
        }
        visitas++;
        jogados.push(lance);
        agora += lance.origem().toString().charAt(0);
    }

    @Override
    public Optional<Lance> desfazer() {
        if (jogados.isEmpty()) return Optional.empty();
        agora = agora.substring(0, agora.length() - 1);
        return Optional.of(jogados.pop());
    }

    @Override
    public Cor getVez() {
        return agora.length() % 2 == 0 ? Cor.BRANCAS : Cor.PRETAS;
    }

    @Override
    public Situacao getSituacao() {
        return fins.get(agora) instanceof Situacao fim ? fim : Situacao.EM_ANDAMENTO;
    }

    @Override
    public int material(Cor cor) {
        return cor == Cor.BRANCAS && fins.get(agora) instanceof Integer nota ? nota : 0;
    }
}
