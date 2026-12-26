package contrato;

import java.util.Map;

/**
 * Como a tela em JavaFX encontra o motor do aluno: pelo ServiceLoader.
 * O aluno escreve uma classe que implementa esta interface e põe o nome dela no arquivo
 * student-engine/META-INF/services/contrato.FabricaDeMotor.
 */
public interface FabricaDeMotor {

    String getNome();                       // aparece no alto da tela, ex.: "Motor da turma B"
    Motor novaPartida();                    // posição inicial, brancas jogam
    Motor daPosicao(String fen);            // IllegalArgumentException se o FEN for inválido

    /** Os jogadores do computador, pelo nome que aparece na tela. Quem não tem nenhum não precisa escrever nada. */
    default Map<String, Jogador> jogadores() {
        return Map.of();
    }
}
