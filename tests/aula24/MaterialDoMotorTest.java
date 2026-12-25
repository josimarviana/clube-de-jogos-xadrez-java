package aula24;

import aluno.Material;
import contrato.Cor;
import contrato.Motor;
import org.junit.jupiter.api.Test;

import static apoio.Xadrez.*;
import static org.junit.jupiter.api.Assertions.*;

/** O material do motor, com streams (escrito na aula 22). Precisa do Motor, que você completa na aula 24. */
class MaterialDoMotorTest {

    @Test
    void normal_materialInicial39x39() {
        Motor m = inicial();
        assertEquals(39, Material.de(m, Cor.BRANCAS));
        assertEquals(39, Material.de(m, Cor.PRETAS));
    }

    @Test
    void limite_soOsReis() {
        Motor m = fen("4k3/8/8/8/8/8/8/4K3 w - -");
        assertEquals(0, Material.de(m, Cor.BRANCAS));
        assertEquals(0, Material.de(m, Cor.PRETAS));
    }

    @Test
    void normal_depoisDeUmaCaptura() {
        Motor m = inicial();
        jogar(m, "e2e4", "d7d5", "e4d5");
        assertEquals(38, Material.de(m, Cor.PRETAS));
        assertEquals(39, Material.de(m, Cor.BRANCAS));
    }
}
