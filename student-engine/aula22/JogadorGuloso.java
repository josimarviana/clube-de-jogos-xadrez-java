package aula22;

import java.util.Comparator;

/** O computador que captura sempre a peça mais valiosa. Sem captura, o primeiro lance na ordem natural. */
public class JogadorGuloso implements Jogador {

    @Override
    public Lance escolherLance(Partida copia) {
        return copia.lancesValidos().stream()
                .min(Comparator.comparingInt(copia::valorDaCaptura).reversed()
                        .thenComparing(Comparator.naturalOrder()))
                .orElseThrow(() -> new IllegalStateException("não há lance válido"));
    }
}
