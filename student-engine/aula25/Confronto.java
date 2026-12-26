package aula25;

import aula24.Situacao;
import aula24.Socio;

import java.util.Optional;

/**
 * Quem enfrenta quem, com que cor, e como terminou. Existe antes de alguém sentar à mesa:
 * a partida, com o tabuleiro e os lances, é outra coisa e fica no pacote do xadrez.
 */
public final class Confronto {
    private final Socio brancas;
    private final Socio pretas;
    private Situacao resultado = Situacao.EM_ANDAMENTO;

    public Confronto(Socio brancas, Socio pretas) {
        if (brancas == null || pretas == null || brancas.equals(pretas)) {
            throw new IllegalArgumentException("um confronto precisa de dois sócios diferentes");
        }
        this.brancas = brancas;
        this.pretas = pretas;
    }

    public Socio brancas() {
        return brancas;
    }

    public Socio pretas() {
        return pretas;
    }

    /** Anota o resultado. Chamado outra vez, corrige. Só o torneio anota. */
    void anotar(Situacao resultado) {
        if (resultado == null || resultado == Situacao.EM_ANDAMENTO) {
            throw new IllegalArgumentException(this + ": a partida não terminou");
        }
        this.resultado = resultado;
    }

    public boolean terminou() {
        return resultado != Situacao.EM_ANDAMENTO;
    }

    /** Quem ganhou; vazio se empatou ou ainda não terminou. */
    public Optional<Socio> vencedor() {
        return switch (resultado) {
            case VITORIA_BRANCAS -> Optional.of(brancas);
            case VITORIA_PRETAS -> Optional.of(pretas);
            case EMPATE, EM_ANDAMENTO -> Optional.empty();
        };
    }

    public boolean tem(Socio socio) {
        return brancas.equals(socio) || pretas.equals(socio);
    }

    @Override
    public String toString() {
        return brancas + " x " + pretas;
    }
}
