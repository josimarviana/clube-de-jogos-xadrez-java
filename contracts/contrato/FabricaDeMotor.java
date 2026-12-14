package contrato;

/**
 * Como a interface JavaFX encontra o motor do aluno: pelo ServiceLoader.
 * O aluno escreve uma classe que implementa esta interface e uma linha no arquivo
 * src/main/resources/META-INF/services/contrato.FabricaDeMotor com o nome dela.
 */
public interface FabricaDeMotor {

    String getNome();                       // aparece no menu da tela, ex.: "Motor da turma B"
    Motor novaPartida();                    // posição inicial, brancas jogam
    Motor daPosicao(String fen);            // IllegalArgumentException se o FEN for inválido
}
