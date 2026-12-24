package aula15;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Aula 15: o movimento é um objeto. Aqui não há peça nenhuma. */
class MovimentoTest {

    /** Todas as casas que o movimento alcança, da fileira 8 para a 1. */
    static List<String> casas(Movimento movimento, String origem) {
        List<String> nomes = new ArrayList<>();
        for (int l = 0; l < Tabuleiro.TAMANHO; l++) {
            for (int c = 0; c < Tabuleiro.TAMANHO; c++) {
                Posicao destino = new Posicao(l, c);
                if (movimento.alcanca(Posicao.de(origem), destino)) nomes.add(destino.toString());
            }
        }
        return nomes;
    }

    @Test
    void normal_osTresMovimentosNoCentro() {
        assertEquals(14, casas(Movimento.RETAS, "d4").size());
        assertEquals(13, casas(Movimento.DIAGONAIS, "d4").size());
        assertEquals(8, casas(Movimento.EM_L, "d4").size());
    }

    @Test
    void normal_aSomaTemAsCasasDosDois() {
        List<String> soma = casas(Movimento.RETAS.mais(Movimento.DIAGONAIS), "d4");
        assertEquals(27, soma.size());
        assertTrue(soma.containsAll(casas(Movimento.RETAS, "d4")));
        assertTrue(soma.containsAll(casas(Movimento.DIAGONAIS, "d4")));
        // deslizar e saltar no mesmo movimento
        assertEquals(21, casas(Movimento.DIAGONAIS.mais(Movimento.EM_L), "d4").size(), "bispo com cavalo");
    }

    @Test
    void normal_umPassoEncurtaCadaDirecao() {
        assertEquals(List.of("e5", "g5", "e3", "g3"), casas(Movimento.DIAGONAIS.umPasso(), "f4"));
    }

    @Test
    void limite_oCanto() {
        assertEquals(14, casas(Movimento.RETAS, "a1").size());
        assertEquals(7, casas(Movimento.DIAGONAIS, "a1").size());
        assertEquals(List.of("b3", "c2"), casas(Movimento.EM_L, "a1"));
    }

    @Test
    void limite_somarNaoMudaOsDoisDeAntes() {
        Movimento.RETAS.mais(Movimento.DIAGONAIS);
        Movimento.RETAS.umPasso();
        assertEquals(14, casas(Movimento.RETAS, "d4").size(), "RETAS continua reta");
        assertEquals(13, casas(Movimento.DIAGONAIS, "d4").size());
        List<Direcao> minhas = new ArrayList<>(List.of(new Direcao(-1, 0, true)));
        Movimento sobe = new Movimento(minhas);
        minhas.add(new Direcao(1, 0, true));
        assertEquals(4, casas(sobe, "d4").size(), "a lista de fora mudou, o movimento não");
    }

    @Test
    void invalido_movimentoSemDirecaoEDirecaoParada() {
        assertThrows(IllegalArgumentException.class, () -> new Movimento(null));
        assertThrows(IllegalArgumentException.class, () -> new Movimento(List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Direcao(0, 0, true));
        assertFalse(Movimento.RETAS.alcanca(Posicao.de("d4"), Posicao.de("d4")), "ficar parado não é andar");
    }
}
