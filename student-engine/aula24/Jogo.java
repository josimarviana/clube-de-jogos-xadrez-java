package aula24;

import java.util.List;
import java.util.Optional;

/**
 * O que um programa precisa para pensar alguns lances à frente: ver os lances, jogar,
 * voltar e dar uma nota à posição. A Partida cumpre este contrato, e um teste pode
 * cumprir com um jogo de mentira.
 */
public interface Jogo {

    /** Os lances de quem tem a vez, em ordem. Vazia se o jogo acabou. */
    List<Lance> lancesValidos();

    /** Joga um lance, e a vez passa. Lance recusado não muda nada. */
    void jogar(Lance lance);

    /** Volta exatamente um lance, e a vez volta com ele. Vazio se não havia lance. */
    Optional<Lance> desfazer();

    Cor getVez();

    Situacao getSituacao();

    /** O material que a cor ainda tem. */
    int material(Cor cor);
}
