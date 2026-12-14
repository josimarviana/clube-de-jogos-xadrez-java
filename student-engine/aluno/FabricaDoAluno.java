package aluno;

import contrato.FabricaDeMotor;
import contrato.Motor;

/** Como a tela e os testes acham o seu motor (veja META-INF/services/contrato.FabricaDeMotor). */
public class FabricaDoAluno implements FabricaDeMotor {

    @Override
    public String getNome() {
        return "Motor da turma";   // troque pelo nome que vai aparecer no menu da tela
    }

    @Override
    public Motor novaPartida() {
        return new MotorDoAluno();
    }

    @Override
    public Motor daPosicao(String fen) {
        // aula 19: escreva aqui (monte o motor a partir do FEN)
        throw new IllegalArgumentException("aula 19: daPosicao ainda não foi escrita");
    }
}
