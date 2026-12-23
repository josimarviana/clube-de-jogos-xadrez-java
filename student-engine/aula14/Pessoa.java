package aula14;

import java.util.Scanner;

/** Um sócio que digita os próprios lances. Repete a pergunta até receber um lance válido. */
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
            String texto = entrada.next();
            for (Lance lance : copia.lancesValidos()) {
                if (lance.toString().equals(texto)) return lance;
            }
            System.out.println(texto + " não vale agora, " + getNome());
        }
        throw new IllegalStateException(getNome() + " não digitou um lance");
    }
}
