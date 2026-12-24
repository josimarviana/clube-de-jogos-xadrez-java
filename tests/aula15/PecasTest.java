package aula15;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 15: as peças trocaram as contas por um Movimento e continuam andando como antes. */
class PecasTest {

    static final Posicao D4 = Posicao.de("d4");

    @Test
    void normal_asSeisPecasNoCentro() {
        int[] esperado = {8, 27, 14, 13, 8, 1};   // a ordem do enum: rei, dama, torre, bispo, cavalo, peão
        for (TipoPeca tipo : TipoPeca.values()) {
            Peca peca = Peca.nova(tipo, Cor.BRANCAS, D4);
            assertEquals(esperado[tipo.ordinal()], peca.casasAlcancadas().size(), peca.toString());
        }
    }

    @Test
    void normal_nadaMudouDesdeAAula14() {
        // as seis peças, as duas cores, todas as origens e todos os destinos
        for (TipoPeca tipo : TipoPeca.values()) {
            for (Cor cor : Cor.values()) {
                for (int casa = 0; casa < 64; casa++) {
                    Peca nova = Peca.nova(tipo, cor, new Posicao(casa / 8, casa % 8));
                    aula14.Peca velha = aula14.Peca.nova(aula14.TipoPeca.valueOf(tipo.name()),
                            aula14.Cor.valueOf(cor.name()), new aula14.Posicao(casa / 8, casa % 8));
                    assertEquals(velha.casasAlcancadas().toString(), nova.casasAlcancadas().toString(), nova.toString());
                }
            }
        }
    }

    @Test
    void normal_asCapturasTambemNaoMudaram() {
        String[] lances = {"e2e4", "d7d5", "e4d5", "d8d5", "b1c3", "d5a5", "d1h5", "g7g6", "h5a5"};
        Tabuleiro novo = Tabuleiro.posicaoInicial();
        aula14.Tabuleiro velho = aula14.Tabuleiro.posicaoInicial();
        for (String lance : lances) {
            assertEquals(velho.mover(lance), novo.mover(lance), lance);
            assertEquals(velho.toString(), novo.toString(), lance);
        }
    }

    @Test
    void limite_oPeaoSaiComUmaOuDuas() {
        assertEquals("[e4, e3]", new Peao(Cor.BRANCAS, "e2").casasAlcancadas().toString());
        assertEquals("[e6, e5]", new Peao(Cor.PRETAS, "e7").casasAlcancadas().toString());
        assertEquals("[e4]", new Peao(Cor.BRANCAS, "e3").casasAlcancadas().toString());
        assertEquals("[]", new Peao(Cor.BRANCAS, "e8").casasAlcancadas().toString());
    }

    @Test
    void limite_umaPecaNovaSoPrecisaDoMovimento() {
        class DamaAntiga extends Peca {
            DamaAntiga(Cor cor, Posicao posicao) {
                super(TipoPeca.DAMA, cor, posicao, Movimento.DIAGONAIS.umPasso());
            }
        }
        assertEquals("[c5, e5, c3, e3]", new DamaAntiga(Cor.BRANCAS, D4).casasAlcancadas().toString());
    }

    @Test
    void invalido_pecaSemMovimento() {
        class Parada extends Peca {
            Parada() {
                super(TipoPeca.DAMA, Cor.BRANCAS, D4, null);
            }
        }
        assertThrows(IllegalArgumentException.class, Parada::new);
        assertThrows(IllegalArgumentException.class, () -> new Peao(null, D4));
        assertEquals(List.of(), Tabuleiro.posicaoInicial().movimentosValidos("d1"), "a dama não pula ninguém");
    }
}
