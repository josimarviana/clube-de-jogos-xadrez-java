package aula25;

import aula24.Partida;
import aula24.Situacao;
import aula24.Socio;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

/**
 * O torneio do clube: todos contra todos, uma vez. Conhece os inscritos e as rodadas,
 * recebe os resultados e passa as perguntas a quem sabe responder.
 */
public final class Torneio {
    private final List<Socio> inscritos;
    private final List<Rodada> rodadas;

    public Torneio(List<Socio> inscritos) {
        if (inscritos == null || inscritos.size() < 2) {
            throw new IllegalArgumentException("o torneio precisa de pelo menos dois sócios");
        }
        if (new HashSet<>(inscritos).size() < inscritos.size()) {
            throw new IllegalArgumentException("há um sócio inscrito duas vezes");
        }
        this.inscritos = List.copyOf(inscritos);
        this.rodadas = TodosContraTodos.rodadas(this.inscritos);
    }

    public List<Rodada> rodadas() {
        return rodadas;
    }

    /** A primeira rodada com algum confronto por terminar; vazio se o torneio acabou. */
    public Optional<Rodada> rodadaAtual() {
        return rodadas.stream().filter(rodada -> !rodada.terminou()).findFirst();
    }

    /** Recebe a partida que acabou de sair da mesa. */
    public void registrar(Partida partida) {
        registrar(partida.getBrancas(), partida.getPretas(), partida.getSituacao());
    }

    /**
     * Anota um resultado. Chamado de novo para o mesmo confronto, corrige o anterior.
     *
     * @throws IllegalArgumentException se o confronto não está na tabela com essas cores,
     *         ou se o resultado é de uma partida em andamento
     */
    public void registrar(Socio brancas, Socio pretas, Situacao resultado) {
        confronto(brancas, pretas).anotar(resultado);
    }

    private Confronto confronto(Socio brancas, Socio pretas) {
        return rodadas.stream()
                .flatMap(rodada -> rodada.confrontos().stream())
                .filter(c -> c.brancas().equals(brancas) && c.pretas().equals(pretas))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        brancas + " de brancas contra " + pretas + " não está na tabela"));
    }

    /** Do primeiro ao último lugar, com o que já terminou. */
    public List<Linha> classificacao() {
        return Classificacao.de(inscritos, rodadas);
    }
}
