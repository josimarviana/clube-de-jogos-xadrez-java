package aula25;

import aula24.Socio;

/** Uma linha da classificação: quanto o sócio fez até agora. */
public record Linha(Socio socio, double pontos, int vitorias, int jogos) {
}
