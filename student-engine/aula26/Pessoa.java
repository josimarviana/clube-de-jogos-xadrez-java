package aula26;

// Igual à classe da aula 24. O que a aula 26 traz está no Lance, no Peao, no Tabuleiro, na Partida, no Fen, nas Repeticoes e na Algebrica.

import java.util.Optional;
import java.util.Scanner;

/**
 * Um sócio que digita os próprios lances. Texto que não é lance e lance que não vale recebem
 * respostas diferentes. Qualquer outra exceção é defeito do programa e passa direto.
 */
public class Pessoa implements Jogador {
    private final Socio socio;
    private final Scanner entrada;

    public Pessoa(Socio socio, Scanner entrada) {
        if (socio == null || entrada == null) {
            throw new IllegalArgumentException("a pessoa precisa de sócio e entrada");
        }
        this.socio = socio;
        this.entrada = entrada;
    }

    @Override
    public String getNome() {
        return socio.nome();
    }

    @Override
    public Lance escolherLance(Partida copia) {
        while (entrada.hasNext()) {
            Lance lance;
            try {
                lance = Lance.de(entrada.next());    // só o que pode falhar por digitação
            } catch (IllegalArgumentException e) {
                System.out.println(getNome() + ", " + e.getMessage() + ". Escreva como e2e4");
                continue;
            }
            try {
                copia.jogar(lance);                  // é só a cópia: ela diz se vale
                return lance;
            } catch (LanceIlegalException e) {
                System.out.println(getNome() + ", " + e.getMessage() + ajuda(copia, e.getLance()));
            }
        }
        throw new IllegalStateException(getNome() + " não digitou um lance");
    }

    /** Para onde a peça recusada pode ir, se for de quem joga: ". Pode ir a: e4 e3". */
    private String ajuda(Partida copia, Lance recusado) {
        Posicao origem = recusado.origem();
        Optional<Peca> peca = copia.pecaEm(origem.toString());
        if (peca.isEmpty() || !peca.get().ehDaCor(copia.getVez())) return "";
        StringBuilder casas = new StringBuilder();
        for (Posicao destino : copia.movimentosValidos(origem.toString())) {
            casas.append(' ').append(destino);
        }
        return casas.isEmpty() ? ". Não sai agora"
                : ". Pode ir a:" + casas;
    }
}
