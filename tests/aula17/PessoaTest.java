package aula17;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 17: quem errou? Cada erro tem a sua resposta, e o defeito do programa não é de quem digita. */
class PessoaTest {

    /** Uma partida com defeito: todo lance que vale tropeça num null ou num argumento ruim. */
    static class ComDefeito extends Partida {
        private final RuntimeException defeito;

        ComDefeito(RuntimeException defeito) {
            super(new Socio("Carla"), new Socio("Davi"));
            this.defeito = defeito;
        }

        @Override
        public void jogar(Lance lance) {
            throw defeito;
        }
    }

    static Pessoa pessoa(String digita) {
        return new Pessoa(new Socio("Carla"), new Scanner(digita));
    }

    /** O que a pessoa lê na tela até acertar o lance. */
    static String tela(String digita, Partida p) {
        PrintStream antes = System.out;
        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(saida, true, StandardCharsets.UTF_8));
            pessoa(digita).escolherLance(p);
        } finally {
            System.setOut(antes);
        }
        return saida.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    @Test
    void normal_digitacaoELanceIlegalTemRespostasDiferentes() {
        assertEquals("Carla, lance malformado: e2. Escreva como e2e4\n"
                + "Carla, lance ilegal e2e5: Peão de e2 não chega a e5. De e2 dá para ir a e4 e3\n",
                tela("e2 e2e5 e2e4", LanceIlegalTest.nova()));
    }

    @Test
    void limite_aPecaPresaEACasaDosOutros() {
        assertEquals("Carla, lance ilegal f1c4: há uma peça entre f1 e c4. De f1 ela não sai agora\n"
                + "Carla, lance ilegal e7e5: a vez é das brancas\n"
                + "Carla, lance ilegal e4e5: a casa e4 está vazia\n",
                tela("f1c4 e7e5 e4e5 e2e4", LanceIlegalTest.nova()));
    }

    @Test
    void invalido_oDefeitoDoProgramaPassaDireto() {
        NullPointerException defeito = new NullPointerException("alvo é null");
        assertSame(defeito, assertThrows(NullPointerException.class,
                () -> pessoa("e2e4 d2d4").escolherLance(new ComDefeito(defeito))));
    }

    @Test
    void invalido_oArgumentoRuimDoProgramaTambemPassa() {
        IllegalArgumentException defeito = new IllegalArgumentException("casa fora do tabuleiro: (8, 0)");
        assertSame(defeito, assertThrows(IllegalArgumentException.class,
                () -> pessoa("e2e4 d2d4").escolherLance(new ComDefeito(defeito))));
    }

    @Test
    void invalido_aMesaDizQuemErrouEPorQue() {
        Jogador teimoso = copia -> Lance.de("e2e5");
        Mesa mesa = new Mesa(teimoso, new JogadorGuloso() {
            @Override
            public String getNome() {
                return "Guloso";
            }
        });
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> mesa.jogar(10));
        assertInstanceOf(LanceIlegalException.class, e.getCause());
        assertFalse(mesa.estaEmAndamento(), "a placa apaga");
        Jogador distraido = copia -> null;
        assertThrows(IllegalStateException.class, () -> new Mesa(distraido, new JogadorGuloso()).jogar(1));
    }
}
