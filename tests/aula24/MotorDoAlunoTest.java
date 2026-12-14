package aula24;

import contrato.FabricaDeMotor;

/** O contrato rodando no motor registrado em META-INF/services (o seu). */
class MotorDoAlunoTest extends MotorContratoTest {
    @Override
    protected FabricaDeMotor fabrica() {
        return apoio.Xadrez.fabrica();
    }
}
