package aula24;

import java.util.List;

/**
 * Ninguém tem com que dar mate: só os reis, ou os reis e um bispo, ou os reis e um cavalo.
 * É a parte mais comum da posição morta (FIDE 5.2.2); as outras não são vistas aqui.
 */
public class FaltaMaterial implements RegraDeEmpate {

    @Override
    public boolean vale(DadosDoEmpate partida) {
        List<TipoPeca> tipos = partida.pecas().stream()
                .map(Peca::getTipo)
                .filter(tipo -> tipo != TipoPeca.REI)
                .toList();
        return tipos.isEmpty()
                || tipos.equals(List.of(TipoPeca.BISPO))
                || tipos.equals(List.of(TipoPeca.CAVALO));
    }
}
